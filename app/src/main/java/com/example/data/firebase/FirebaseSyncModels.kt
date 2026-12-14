package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val puzzleRushBest: Int = 0,
    val dailyStreak: Int = 0,
    val syncedGamesCount: Int = 0,
    val avgAccuracy: Int = 0,
    val syncedSummaryJson: String = "{}",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudRepertoireCard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nameArabic: String = "",
    val sideColor: String = "WHITE",
    val linesJson: String = "[]",
    val version: Int = 1,
    val repetitions: Int = 0,
    val intervalDays: Int = 1,
    val easeFactor: Double = 2.5,
    val nextReviewEpochMs: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudStudyPlan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val summaryArabic: String = "",
    val focusAreaArabic: String = "",
    val planJson: String = "[]",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudRushScore(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val bestScore: Int = 0,
    val bestStreak: Int = 0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChessRoomModel(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val titleArabic: String = "",
    val roomType: String = "REALTIME",
    val timeControlHours: Int = 0,
    val hostUid: String = "",
    val hostName: String = "",
    val guestUid: String = "",
    val guestName: String = "",
    val hostColor: String = "WHITE",
    val memberUids: List<String> = emptyList(),
    val fen: String = "",
    val movesUci: List<String> = emptyList(),
    val turnColor: String = "WHITE",
    val status: String = "WAITING",
    val winnerUid: String = "",
    val resultReasonArabic: String = "",
    val lastMoveByUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
    val lastMoveAt: Timestamp? = null
)
