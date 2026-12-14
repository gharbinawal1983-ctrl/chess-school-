package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.local.RepertoireEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONObject

class FirebaseSyncRepository(context: Context) {
    private val appContext = context.applicationContext
    private val firestore: FirebaseFirestore? by lazy {
        runCatching {
            FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
        }.getOrNull()
    }

    private fun requireDb(): FirebaseFirestore =
        firestore ?: throw IllegalStateException("المزامنة السحابية غير مهيأة في هذه النسخة.")

    private fun requireUserId(): String =
        runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
            ?: throw IllegalStateException("المستخدم غير مسجل الدخول")

    suspend fun syncUserProfileAndProgress(
        displayName: String,
        email: String?,
        puzzleRushBest: Int,
        dailyStreak: Int,
        syncedGamesCount: Int,
        avgAccuracy: Int,
        summaryJson: String
    ): Result<CloudUserProfile> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid"
        return try {
            val docRef = requireDb().collection("users").document(uid)
            val existing = docRef.get().await()
            val safeName = displayName.trim().ifBlank { "لاعب شطرنج" }.take(80)
            val safeEmail = email?.trim()?.take(120)
            val safeSummary = summaryJson.take(49000)

            if (!existing.exists()) {
                val createMap = mutableMapOf<String, Any?>(
                    "uid" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "puzzleRushBest" to puzzleRushBest.coerceIn(0, 500),
                    "dailyStreak" to dailyStreak.coerceIn(0, 36500),
                    "syncedGamesCount" to syncedGamesCount.coerceIn(0, 10000),
                    "avgAccuracy" to avgAccuracy.coerceIn(0, 100),
                    "syncedSummaryJson" to safeSummary,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            } else {
                val prevBest = (existing.get("puzzleRushBest") as? Number)?.toInt() ?: 0
                val prevStreak = (existing.get("dailyStreak") as? Number)?.toInt() ?: 0
                val updateMap = mutableMapOf<String, Any?>(
                    "uid" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "puzzleRushBest" to maxOf(prevBest, puzzleRushBest).coerceIn(0, 500),
                    "dailyStreak" to maxOf(prevStreak, dailyStreak).coerceIn(0, 36500),
                    "syncedGamesCount" to syncedGamesCount.coerceIn(0, 10000),
                    "avgAccuracy" to avgAccuracy.coerceIn(0, 100),
                    "syncedSummaryJson" to safeSummary,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updateMap).await()
            }
            val refreshed = docRef.get().await()
            val profile = refreshed.toObject(CloudUserProfile::class.java) ?: CloudUserProfile(
                id = uid,
                uid = uid,
                displayName = safeName,
                puzzleRushBest = puzzleRushBest,
                dailyStreak = dailyStreak,
                syncedGamesCount = syncedGamesCount,
                avgAccuracy = avgAccuracy,
                syncedSummaryJson = safeSummary
            )
            Result.success(profile)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchUserProfile(uid: String): Result<CloudUserProfile?> {
        val path = "users/$uid"
        return try {
            val snap = requireDb().collection("users").document(uid).get().await()
            Result.success(
                if (snap.exists()) snap.toObject(CloudUserProfile::class.java) else null
            )
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun syncRepertoireToCloud(
        repertoires: List<RepertoireEntity>,
        srsMetadataByName: Map<String, Triple<Int, Int, Long>> = emptyMap()
    ): Result<Int> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val basePath = "users/$uid/repertoire"
        return try {
            var synced = 0
            val col = requireDb().collection("users").document(uid).collection("repertoire")
            for (rep in repertoires) {
                val docId = "rep_${rep.id}"
                val docRef = col.document(docId)
                val existing = docRef.get().await()
                val srs = srsMetadataByName[rep.nameArabic]
                val reps = srs?.first ?: 0
                val intervalDays = (srs?.second ?: 1).coerceAtLeast(1)
                val nextReview = (srs?.third ?: System.currentTimeMillis()).coerceAtLeast(0L)
                val side = if (rep.sideWhite) "WHITE" else "BLACK"
                val safeName = rep.nameArabic.trim().ifBlank { "خط افتتاحي" }.take(120)
                val safeLines = rep.linesJson.take(29000)

                if (!existing.exists()) {
                    docRef.set(
                        mapOf(
                            "userId" to uid,
                            "nameArabic" to safeName,
                            "sideColor" to side,
                            "linesJson" to safeLines,
                            "version" to rep.version.coerceAtLeast(1),
                            "repetitions" to reps.coerceAtLeast(0),
                            "intervalDays" to intervalDays,
                            "easeFactor" to 2.5,
                            "nextReviewEpochMs" to nextReview,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.update(
                        mapOf(
                            "nameArabic" to safeName,
                            "sideColor" to side,
                            "linesJson" to safeLines,
                            "version" to rep.version.coerceAtLeast(1),
                            "repetitions" to reps.coerceAtLeast(0),
                            "intervalDays" to intervalDays,
                            "nextReviewEpochMs" to nextReview,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                synced++
            }
            Result.success(synced)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, basePath)
            Result.failure(e)
        }
    }

    suspend fun saveStudyPlanToCloud(
        planId: String,
        summaryArabic: String,
        focusAreaArabic: String,
        planJson: String
    ): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val safeId = planId.replace("/", "_").take(100).ifBlank { "weekly_plan" }
        val path = "users/$uid/study_plans/$safeId"
        return try {
            val ref = requireDb().collection("users").document(uid).collection("study_plans").document(safeId)
            val existing = ref.get().await()
            val safeSummary = summaryArabic.trim().ifBlank { "خطة دراسية مخصصة" }.take(1900)
            val safeFocus = focusAreaArabic.trim().ifBlank { "توازن المراحل" }.take(190)
            val safePlanJson = planJson.take(29000)
            if (!existing.exists()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "summaryArabic" to safeSummary,
                        "focusAreaArabic" to safeFocus,
                        "planJson" to safePlanJson,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "summaryArabic" to safeSummary,
                        "focusAreaArabic" to safeFocus,
                        "planJson" to safePlanJson,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitPuzzleRushScore(
        displayName: String,
        score: Int,
        streak: Int
    ): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "rush_scores/$uid"
        return try {
            val ref = requireDb().collection("rush_scores").document(uid)
            val existing = ref.get().await()
            val safeName = displayName.trim().ifBlank { "متسابق الشطرنج" }.take(80)
            val boundedScore = score.coerceIn(0, 500)
            val boundedStreak = streak.coerceIn(0, 500)
            if (!existing.exists()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "bestScore" to boundedScore,
                        "bestStreak" to boundedStreak,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val prevBest = (existing.get("bestScore") as? Number)?.toInt() ?: 0
                val prevStreak = (existing.get("bestStreak") as? Number)?.toInt() ?: 0
                ref.update(
                    mapOf(
                        "displayName" to safeName,
                        "bestScore" to maxOf(prevBest, boundedScore),
                        "bestStreak" to maxOf(prevStreak, boundedStreak),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeRushLeaderboard(): Flow<UiState<List<CloudRushScore>>> {
        val db = firestore ?: return flowOf(UiState.Success(emptyList()))
        return db.collection("rush_scores")
            .orderBy("bestScore", Query.Direction.DESCENDING)
            .limit(20)
            .snapshots()
            .map<_, UiState<List<CloudRushScore>>> { snap ->
                val list = snap.documents.mapNotNull { doc ->
                    doc.toObject(CloudRushScore::class.java)
                }
                UiState.Success(list)
            }
            .catch { emit(UiState.Error(it.toFirestoreArabicMessageOrRethrow())) }
    }

    fun observeStudyPlans(uid: String): Flow<UiState<List<CloudStudyPlan>>> {
        val db = firestore ?: return flowOf(UiState.Success(emptyList()))
        return db.collection("users").document(uid).collection("study_plans")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(5)
            .snapshots()
            .map<_, UiState<List<CloudStudyPlan>>> { snap ->
                UiState.Success(
                    snap.documents.mapNotNull { doc ->
                        val created = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        val updated = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        doc.toObject(CloudStudyPlan::class.java)?.copy(createdAt = created, updatedAt = updated)
                    }
                )
            }
            .catch { emit(UiState.Error(it.toFirestoreArabicMessageOrRethrow())) }
    }

    companion object {
        fun buildSyncSummaryJson(
            savedGamesCount: Int,
            totalPuzzlesSolved: Int,
            completedLessonsCount: Int,
            repertoiresCount: Int,
            avgAccuracy: Int
        ): String = JSONObject().apply {
            put("savedGamesCount", savedGamesCount)
            put("totalPuzzlesSolved", totalPuzzlesSolved)
            put("completedLessonsCount", completedLessonsCount)
            put("repertoiresCount", repertoiresCount)
            put("avgAccuracy", avgAccuracy)
            put("syncedAtMs", System.currentTimeMillis())
        }.toString()
    }
}
