package com.example.ui.screens.competitive

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chess.ChessBoard
import com.example.chess.GameTermination
import com.example.chess.PieceColor
import com.example.data.firebase.ChessRoomModel
import com.example.data.firebase.CloudRushScore
import com.example.data.firebase.FirebaseSyncRepository
import com.example.data.firebase.GoogleSignInButton
import com.example.data.firebase.MultiplayerRoomsRepository
import com.example.data.firebase.UiState
import com.example.data.local.BoardPalette
import com.example.data.local.PieceStyle
import com.example.data.repository.ChessRepository
import com.example.ui.components.ChessBoardView
import kotlinx.coroutines.launch

enum class RoomsHubTab(val arabicTitle: String) {
    FRIEND_REALTIME("لعب ضد صديق"),
    CORRESPONDENCE("بالمراسلة"),
    PUZZLE_RUSH("Puzzle Rush")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiplayerRoomsScreen(
    currentUid: String?,
    currentUserDisplayName: String?,
    initialDeepLinkRoomId: String? = null,
    onConsumeRoomDeepLink: () -> Unit = {},
    localPuzzleRushBest: Int,
    repository: ChessRepository,
    roomsRepo: MultiplayerRoomsRepository,
    syncRepo: FirebaseSyncRepository,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    isOffline: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(RoomsHubTab.FRIEND_REALTIME) }
    var selectedRoomId by remember { mutableStateOf<String?>(null) }
    var roomTitleInput by remember { mutableStateOf("مباراة ودية") }
    var hostColor by remember { mutableStateOf("WHITE") }
    var correspondenceHours by remember { mutableIntStateOf(24) }
    var joinCodeInput by remember { mutableStateOf("") }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedRoomId != null) {
        selectedRoomId = null
    }

    val leaderboardState: UiState<List<CloudRushScore>>? = if (currentUid != null) {
        remember(currentUid) { syncRepo.observeRushLeaderboard() }
            .collectAsStateWithLifecycle(initialValue = UiState.Loading).value
    } else null

    val myRoomsState: UiState<List<ChessRoomModel>>? = if (currentUid != null) {
        remember(currentUid) { roomsRepo.observeMyRooms(currentUid) }
            .collectAsStateWithLifecycle(initialValue = UiState.Loading).value
    } else null

    val waitingRoomsState: UiState<List<ChessRoomModel>>? = if (currentUid != null) {
        remember(currentUid) { roomsRepo.observeOpenWaitingRooms() }
            .collectAsStateWithLifecycle(initialValue = UiState.Loading).value
    } else null

    val activeRoomState: UiState<ChessRoomModel?>? = if (currentUid != null && selectedRoomId != null) {
        remember(currentUid, selectedRoomId) { roomsRepo.observeRoom(selectedRoomId!!) }
            .collectAsStateWithLifecycle(initialValue = UiState.Loading).value
    } else null

    LaunchedEffect(initialDeepLinkRoomId, currentUid) {
        if (!initialDeepLinkRoomId.isNullOrBlank()) {
            if (currentUid != null) {
                busy = true
                val res = roomsRepo.joinRoomByIdOrCode(
                    initialDeepLinkRoomId,
                    currentUserDisplayName ?: "الضيف"
                )
                busy = false
                res.onSuccess { rm ->
                    selectedRoomId = rm.id
                    activeTab = if (rm.roomType == "CORRESPONDENCE") RoomsHubTab.CORRESPONDENCE else RoomsHubTab.FRIEND_REALTIME
                    statusBanner = "تم فتح الغرفة ${rm.roomCode} بنجاح!"
                }.onFailure { err ->
                    statusBanner = err.message ?: "تعذر الانضمام للغرفة من الرابط."
                }
                onConsumeRoomDeepLink()
            } else {
                joinCodeInput = initialDeepLinkRoomId
                statusBanner = "سجّل الدخول عبر Google للانضمام مباشرة إلى الغرفة ($initialDeepLinkRoomId)."
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("الغرف واللعب الجماعي", style = MaterialTheme.typography.headlineSmall)
            }
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RoomsHubTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.arabicTitle) },
                        modifier = Modifier.testTag("rooms_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        statusBanner?.let { msg ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Text(msg, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        if (activeTab == RoomsHubTab.PUZZLE_RUSH) {
            item {
                PuzzleRushSection(
                    localBestScore = localPuzzleRushBest,
                    userDisplayName = currentUserDisplayName,
                    isSignedIn = currentUid != null,
                    syncRepo = if (currentUid != null) syncRepo else null,
                    leaderboardState = leaderboardState,
                    repository = repository,
                    boardPalette = boardPalette,
                    pieceStyle = pieceStyle,
                    showCoordinates = showCoordinates
                )
            }
        } else if (currentUid == null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("سجّل الدخول للعب مع الأصدقاء والمراسلة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "لإنشاء غرف لعب حقيقية في الوقت الفعلي أو غرف مراسلة متعددة الأيام ومشاركتها مع أصدقائك، سجّل الدخول بحساب Google. يمكنك أيضًا تجربة Puzzle Rush مباشرة كضيف!",
                            style = MaterialTheme.typography.bodySmall
                        )
                        GoogleSignInButton(
                            onAuthSuccess = { statusBanner = "تم تسجيل الدخول بنجاح! يمكنك الآن إنشاء غرفة أو الانضمام." },
                            onAuthError = { err -> statusBanner = err }
                        )
                    }
                }
            }
        } else if (selectedRoomId != null) {
            item {
                LiveRoomPlayPanel(
                    roomState = activeRoomState,
                    currentUid = currentUid,
                    boardPalette = boardPalette,
                    pieceStyle = pieceStyle,
                    showCoordinates = showCoordinates,
                    onShareLink = { rm ->
                        val url = MultiplayerRoomsRepository.buildRoomShareUrl(rm.id)
                        val shareText = "انضم إليّ في مباراة شطرنج (${rm.titleArabic}) عبر مدرسة الشطرنج:\nالرابط: $url\nأو استخدم رمز الغرفة: ${rm.roomCode}"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(intent, "مشاركة رابط الغرفة"))
                    },
                    onCopyCode = { rm ->
                        clipboard.setText(AnnotatedString(MultiplayerRoomsRepository.buildRoomShareUrl(rm.id)))
                        statusBanner = "تم نسخ رابط الغرفة (${rm.roomCode}) إلى الحافظة."
                    },
                    onSubmitMove = { rm, newFen, uci, nextTurn, finished, winner, reason ->
                        scope.launch {
                            roomsRepo.submitMove(rm, newFen, uci, nextTurn, finished, winner, reason)
                                .onFailure { statusBanner = it.message }
                        }
                    },
                    onResign = { rm ->
                        scope.launch {
                            roomsRepo.resignRoom(rm).onFailure { statusBanner = it.message }
                        }
                    },
                    onBackToLobby = { selectedRoomId = null }
                )
            }
        } else {
            val isCorrespondence = activeTab == RoomsHubTab.CORRESPONDENCE
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isCorrespondence) "إنشاء غرفة شطرنج بالمراسلة (أيام)" else "إنشاء غرفة لعب مباشر ضد صديق",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = roomTitleInput,
                            onValueChange = { roomTitleInput = it },
                            label = { Text("عنوان الغرفة") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("room_title_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = hostColor == "WHITE", onClick = { hostColor = "WHITE" }, label = { Text("ألعب بالأبيض") })
                            FilterChip(selected = hostColor == "BLACK", onClick = { hostColor = "BLACK" }, label = { Text("ألعب بالأسود") })
                        }
                        if (isCorrespondence) {
                            Text("مهلة كل نقلة في المراسلة:", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(24, 48, 72).forEach { hrs ->
                                    FilterChip(
                                        selected = correspondenceHours == hrs,
                                        onClick = { correspondenceHours = hrs },
                                        label = { Text("$hrs ساعة") }
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = {
                                busy = true
                                scope.launch {
                                    val res = roomsRepo.createRoom(
                                        titleArabic = roomTitleInput,
                                        hostName = currentUserDisplayName ?: "لاعب الشطرنج",
                                        roomType = if (isCorrespondence) "CORRESPONDENCE" else "REALTIME",
                                        timeControlHours = if (isCorrespondence) correspondenceHours else 0,
                                        hostColor = hostColor
                                    )
                                    busy = false
                                    res.onSuccess { created ->
                                        selectedRoomId = created.id
                                        statusBanner = "تم إنشاء الغرفة ${created.roomCode}! شارك الرابط مع صديقك ليبدأ اللعب."
                                    }.onFailure { err ->
                                        statusBanner = err.message ?: "تعذر إنشاء الغرفة."
                                    }
                                }
                            },
                            enabled = !busy && !isOffline,
                            modifier = Modifier.fillMaxWidth().testTag("create_room_btn")
                        ) {
                            if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            else Text(if (isCorrespondence) "إنشاء غرفة مراسلة ومشاركة الرابط" else "إنشاء غرفة ومشاركة الرابط")
                        }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("الانضمام عبر رمز أو رابط غرفة", style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = joinCodeInput,
                                onValueChange = { joinCodeInput = it },
                                label = { Text("رمز الغرفة (RM-...) أو الرابط") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("join_room_code_input")
                            )
                            Button(
                                onClick = {
                                    busy = true
                                    scope.launch {
                                        val res = roomsRepo.joinRoomByIdOrCode(joinCodeInput, currentUserDisplayName ?: "الضيف")
                                        busy = false
                                        res.onSuccess { joined ->
                                            selectedRoomId = joined.id
                                            joinCodeInput = ""
                                            statusBanner = "انضممت إلى الغرفة ${joined.roomCode}!"
                                        }.onFailure { err ->
                                            statusBanner = err.message ?: "تعذر الانضمام."
                                        }
                                    }
                                },
                                enabled = !busy && joinCodeInput.isNotBlank() && !isOffline
                            ) {
                                Text("انضمام")
                            }
                        }
                    }
                }
            }

            // My Active & Correspondence Rooms
            item {
                Text(
                    text = if (isCorrespondence) "مباريات المراسلة الخاصة بك" else "غرفك النشطة والمنتهية",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            when (myRoomsState) {
                is UiState.Loading -> item { CircularProgressIndicator(Modifier.size(24.dp)) }
                is UiState.Error -> item { Text(myRoomsState.arabicMessage, color = MaterialTheme.colorScheme.error) }
                is UiState.Success -> {
                    val filtered = myRoomsState.data.filter {
                        if (isCorrespondence) it.roomType == "CORRESPONDENCE" else it.roomType == "REALTIME"
                    }
                    if (filtered.isEmpty()) {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Text(
                                    text = "لا توجد غرف بعد في هذا النمط. أنشئ غرفة جديدة أو انضم برمز صديقك.",
                                    modifier = Modifier.padding(14.dp),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    } else {
                        items(filtered.size, key = { filtered[it].id }) { idx ->
                            val rm = filtered[idx]
                            val myColor = if (rm.hostUid == currentUid) rm.hostColor else if (rm.hostColor == "WHITE") "BLACK" else "WHITE"
                            val isMyTurn = rm.status == "ACTIVE" && rm.turnColor == myColor
                            RoomSummaryCard(
                                room = rm,
                                isMyTurn = isMyTurn,
                                onClick = { selectedRoomId = rm.id }
                            )
                        }
                    }
                }
                null -> Unit
            }

            // Open Waiting Rooms
            if (waitingRoomsState is UiState.Success) {
                val open = waitingRoomsState.data.filter { it.hostUid != currentUid }
                if (open.isNotEmpty()) {
                    item { Text("غرف متاحة للانضمام (${open.size})", style = MaterialTheme.typography.titleMedium) }
                    items(open.size, key = { "wait_${open[it].id}" }) { idx ->
                        val rm = open[idx]
                        RoomSummaryCard(
                            room = rm,
                            isMyTurn = false,
                            onClick = {
                                scope.launch {
                                    roomsRepo.joinRoomByIdOrCode(rm.id, currentUserDisplayName ?: "الضيف")
                                        .onSuccess { selectedRoomId = it.id }
                                        .onFailure { statusBanner = it.message }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomSummaryCard(
    room: ChessRoomModel,
    isMyTurn: Boolean,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${room.titleArabic} (${room.roomCode})",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val typeLabel = if (room.roomType == "CORRESPONDENCE") "مراسلة ${room.timeControlHours}س" else "مباشر"
                val statusLabel = when (room.status) {
                    "WAITING" -> "بانتظار صديق"
                    "ACTIVE" -> "جارية (${room.movesUci.size} نقلة)"
                    else -> "منتهية"
                }
                Text(
                    text = "$typeLabel • ${room.hostName} ضد ${room.guestName.ifBlank { "—" }} • $statusLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isMyTurn) {
                Badge { Text("دورك") }
            } else if (room.roomType == "CORRESPONDENCE") {
                Icon(Icons.Default.MailOutline, contentDescription = "مراسلة", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun LiveRoomPlayPanel(
    roomState: UiState<ChessRoomModel?>?,
    currentUid: String,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    onShareLink: (ChessRoomModel) -> Unit,
    onCopyCode: (ChessRoomModel) -> Unit,
    onSubmitMove: (ChessRoomModel, String, String, String, String?, String, String) -> Unit,
    onResign: (ChessRoomModel) -> Unit,
    onBackToLobby: () -> Unit
) {
    when (roomState) {
        null, is UiState.Loading -> CircularProgressIndicator()
        is UiState.Error -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(roomState.arabicMessage, color = MaterialTheme.colorScheme.error)
            OutlinedButton(onClick = onBackToLobby) { Text("العودة إلى الغرف") }
        }
        is UiState.Success -> {
            val room = roomState.data
            if (room == null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("لم يعد بالإمكان العثور على هذه الغرفة.")
                    OutlinedButton(onClick = onBackToLobby) { Text("العودة") }
                }
                return
            }

            val mySide = if (room.hostUid == currentUid) {
                if (room.hostColor == "WHITE") PieceColor.WHITE else PieceColor.BLACK
            } else {
                if (room.hostColor == "WHITE") PieceColor.BLACK else PieceColor.WHITE
            }
            val board = remember(room.fen) { ChessBoard.fromFen(room.fen) ?: ChessBoard.initial() }
            val isMyTurn = room.status == "ACTIVE" && board.sideToMove == mySide

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${room.titleArabic} • ${room.roomCode}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = onBackToLobby) { Text("الغرف") }
                    }

                    Text(
                        text = "${room.hostName} ضد ${room.guestName.ifBlank { "بانتظار انضمام صديق..." }}",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onShareLink(room) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("مشاركة الرابط")
                        }
                        OutlinedButton(onClick = { onCopyCode(room) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("نسخ الرابط")
                        }
                    }

                    Surface(
                        color = if (isMyTurn) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val statusTxt = when (room.status) {
                            "WAITING" -> "الغرفة بانتظار انضمام صديقك عبر الرابط أو الرمز ${room.roomCode}"
                            "FINISHED" -> "انتهت المباراة: ${room.resultReasonArabic}"
                            else -> if (isMyTurn) "دورك الآن! نفّذ نقلتك على الرقعة" else "بانتظار نقلة الخصم..."
                        }
                        Text(statusTxt, modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold)
                    }

                    ChessBoardView(
                        board = board,
                        flipped = mySide == PieceColor.BLACK,
                        interactive = isMyTurn,
                        showCoordinates = showCoordinates,
                        palette = boardPalette,
                        pieceStyle = pieceStyle,
                        onMoveSelected = { move ->
                            val nextBoard = board.applyMove(move)
                            val nextTurn = if (nextBoard.sideToMove == PieceColor.WHITE) "WHITE" else "BLACK"
                            val term = nextBoard.getTermination()
                            val finished = if (term != GameTermination.ONGOING) "FINISHED" else null
                            val (winnerUid, reasonArabic) = when (term) {
                                GameTermination.CHECKMATE_WHITE, GameTermination.CHECKMATE_BLACK ->
                                    currentUid to "كش مات!"
                                GameTermination.STALEMATE -> "" to "تعادل بالخنق"
                                GameTermination.THREEFOLD_REPETITION -> "" to "تعادل بتكرار الموقف ثلاث مرات"
                                GameTermination.FIFTY_MOVE_RULE, GameTermination.INSUFFICIENT_MATERIAL -> "" to "تعادل"
                                GameTermination.ONGOING -> "" to ""
                            }
                            onSubmitMove(
                                room,
                                nextBoard.toFen(),
                                move.toUci(),
                                nextTurn,
                                finished,
                                winnerUid,
                                reasonArabic
                            )
                        }
                    )

                    if (room.movesUci.isNotEmpty()) {
                        Text(
                            text = "آخر النقلات: ${room.movesUci.takeLast(12).joinToString(" ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (room.status == "ACTIVE") {
                        OutlinedButton(onClick = { onResign(room) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("انسحاب من المباراة")
                        }
                    }
                }
            }
        }
    }
}
