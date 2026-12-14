package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.chess.ChessBoard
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
import java.util.UUID

class MultiplayerRoomsRepository(context: Context) {
    private val appContext = context.applicationContext
    private val firestore: FirebaseFirestore? by lazy {
        runCatching {
            FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
        }.getOrNull()
    }

    private fun requireDb(): FirebaseFirestore =
        firestore ?: throw IllegalStateException("خدمة الغرف السحابية غير مهيأة في هذه النسخة.")

    private fun requireUserId(): String =
        runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
            ?: throw IllegalStateException("المستخدم غير مسجل الدخول")

    suspend fun createRoom(
        titleArabic: String,
        hostName: String,
        roomType: String, // "REALTIME" or "CORRESPONDENCE"
        timeControlHours: Int,
        hostColor: String = "WHITE"
    ): Result<ChessRoomModel> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val roomId = UUID.randomUUID().toString().replace("-", "").take(12)
        val roomCode = "RM-" + roomId.take(6).uppercase()
        val path = "rooms/$roomId"
        return try {
            val safeTitle = titleArabic.trim().ifBlank { "مباراة مع صديق" }.take(100)
            val safeHostName = hostName.trim().ifBlank { "المضيف" }.take(80)
            val safeType = if (roomType == "CORRESPONDENCE") "CORRESPONDENCE" else "REALTIME"
            val safeHours = if (safeType == "CORRESPONDENCE") timeControlHours.coerceIn(1, 168) else 0
            val safeColor = if (hostColor == "BLACK") "BLACK" else "WHITE"
            val fen = ChessBoard.STARTING_FEN

            val payload = mapOf(
                "roomCode" to roomCode,
                "titleArabic" to safeTitle,
                "roomType" to safeType,
                "timeControlHours" to safeHours,
                "hostUid" to uid,
                "hostName" to safeHostName,
                "guestUid" to "",
                "guestName" to "",
                "hostColor" to safeColor,
                "memberUids" to listOf(uid),
                "fen" to fen,
                "movesUci" to emptyList<String>(),
                "turnColor" to "WHITE",
                "status" to "WAITING",
                "winnerUid" to "",
                "resultReasonArabic" to "",
                "lastMoveByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
                "lastMoveAt" to FieldValue.serverTimestamp()
            )
            requireDb().collection("rooms").document(roomId).set(payload).await()
            Result.success(
                ChessRoomModel(
                    id = roomId,
                    roomCode = roomCode,
                    titleArabic = safeTitle,
                    roomType = safeType,
                    timeControlHours = safeHours,
                    hostUid = uid,
                    hostName = safeHostName,
                    hostColor = safeColor,
                    memberUids = listOf(uid),
                    fen = fen,
                    turnColor = "WHITE",
                    status = "WAITING",
                    lastMoveByUid = uid
                )
            )
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinRoomByIdOrCode(roomIdOrCode: String, guestName: String): Result<ChessRoomModel> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val cleanInput = roomIdOrCode.trim()
            .removePrefix("https://chess-school.app/room/")
            .removePrefix("chessschool://room/")
            .trim()
        if (cleanInput.isBlank()) {
            return Result.failure(IllegalArgumentException("أدخل رمز الغرفة أو رابط الدعوة."))
        }
        return try {
            val db = requireDb()
            val directRef = db.collection("rooms").document(cleanInput)
            val directSnap = directRef.get().await()
            val targetSnap = if (directSnap.exists()) {
                directSnap
            } else {
                val querySnap = db.collection("rooms")
                    .whereEqualTo("status", "WAITING")
                    .limit(30)
                    .get()
                    .await()
                querySnap.documents.firstOrNull {
                    it.id.equals(cleanInput, ignoreCase = true) ||
                        it.getString("roomCode")?.equals(cleanInput, ignoreCase = true) == true
                } ?: return Result.failure(IllegalStateException("لم يتم العثور على غرفة متاحة بهذا الرمز."))
            }

            val room = targetSnap.toObject(ChessRoomModel::class.java)
                ?: return Result.failure(IllegalStateException("بيانات الغرفة غير صالحة."))

            if (uid in room.memberUids) {
                return Result.success(room)
            }
            if (room.status != "WAITING" || room.guestUid.isNotBlank()) {
                return Result.failure(IllegalStateException("هذه الغرفة مكتملة بالفعل أو انتهت."))
            }

            val safeGuestName = guestName.trim().ifBlank { "الضيف" }.take(80)
            targetSnap.reference.update(
                mapOf(
                    "guestUid" to uid,
                    "guestName" to safeGuestName,
                    "memberUids" to listOf(room.hostUid, uid),
                    "status" to "ACTIVE",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(
                room.copy(
                    guestUid = uid,
                    guestName = safeGuestName,
                    memberUids = listOf(room.hostUid, uid),
                    status = "ACTIVE"
                )
            )
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$cleanInput")
            Result.failure(e)
        }
    }

    suspend fun submitMove(
        room: ChessRoomModel,
        newFen: String,
        newMoveUci: String,
        nextTurnColor: String,
        finishedStatus: String? = null,
        winnerUid: String = "",
        resultReasonArabic: String = ""
    ): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "rooms/${room.id}"
        return try {
            val status = finishedStatus ?: "ACTIVE"
            val updatedMoves = (room.movesUci + newMoveUci).takeLast(400)
            requireDb().collection("rooms").document(room.id).update(
                mapOf(
                    "fen" to newFen,
                    "movesUci" to updatedMoves,
                    "turnColor" to nextTurnColor,
                    "status" to status,
                    "winnerUid" to winnerUid.take(128),
                    "resultReasonArabic" to resultReasonArabic.take(120),
                    "lastMoveByUid" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "lastMoveAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun resignRoom(room: ChessRoomModel): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val opponentUid = room.memberUids.firstOrNull { it != uid } ?: ""
        return submitMove(
            room = room,
            newFen = room.fen,
            newMoveUci = "",
            nextTurnColor = room.turnColor,
            finishedStatus = "FINISHED",
            winnerUid = opponentUid,
            resultReasonArabic = "انسحاب أحد اللاعبين"
        )
    }

    fun observeMyRooms(uid: String): Flow<UiState<List<ChessRoomModel>>> {
        val db = firestore ?: return flowOf(UiState.Success(emptyList()))
        return db.collection("rooms")
            .whereArrayContains("memberUids", uid)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(25)
            .snapshots()
            .map<_, UiState<List<ChessRoomModel>>> { snap ->
                val list = snap.documents.mapNotNull { doc ->
                    val created = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    val updated = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    val lastMove = doc.getTimestamp("lastMoveAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    doc.toObject(ChessRoomModel::class.java)?.copy(
                        createdAt = created,
                        updatedAt = updated,
                        lastMoveAt = lastMove
                    )
                }
                UiState.Success(list)
            }
            .catch { emit(UiState.Error(it.toFirestoreArabicMessageOrRethrow())) }
    }

    fun observeOpenWaitingRooms(): Flow<UiState<List<ChessRoomModel>>> {
        val db = firestore ?: return flowOf(UiState.Success(emptyList()))
        return db.collection("rooms")
            .whereEqualTo("status", "WAITING")
            .limit(15)
            .snapshots()
            .map<_, UiState<List<ChessRoomModel>>> { snap ->
                val list = snap.documents.mapNotNull { doc ->
                    doc.toObject(ChessRoomModel::class.java)
                }
                UiState.Success(list)
            }
            .catch { emit(UiState.Error(it.toFirestoreArabicMessageOrRethrow())) }
    }

    fun observeRoom(roomId: String): Flow<UiState<ChessRoomModel?>> {
        val db = firestore ?: return flowOf(UiState.Success(null))
        return db.collection("rooms").document(roomId)
            .snapshots()
            .map<_, UiState<ChessRoomModel?>> { doc ->
                if (!doc.exists()) {
                    UiState.Success(null)
                } else {
                    val created = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    val updated = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    val lastMove = doc.getTimestamp("lastMoveAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    UiState.Success(
                        doc.toObject(ChessRoomModel::class.java)?.copy(
                            createdAt = created,
                            updatedAt = updated,
                            lastMoveAt = lastMove
                        )
                    )
                }
            }
            .catch { emit(UiState.Error(it.toFirestoreArabicMessageOrRethrow())) }
    }

    companion object {
        fun buildRoomShareUrl(roomId: String): String = "https://chess-school.app/room/$roomId"
        fun buildRoomDeepLink(roomId: String): String = "chessschool://room/$roomId"
    }
}
