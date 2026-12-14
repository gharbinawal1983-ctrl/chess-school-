package com.example.ui.screens.advanced

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoard
import com.example.chess.PgnParser
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.local.BoardPalette
import com.example.data.local.CustomPositionEntity
import com.example.data.local.PieceStyle
import com.example.data.remote.ApiResult
import com.example.data.remote.ImportedGameItem
import com.example.data.repository.ChessRepository
import com.example.ui.components.ChessBoardView
import com.example.ui.theme.ArabicFormatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun UnifiedSyncScreen(
    repository: ChessRepository,
    initialChessComUser: String,
    initialLichessUser: String,
    onOpenGameInAnalysis: (ImportedGameItem) -> Unit,
    isOffline: Boolean = false,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var chessComUser by remember { mutableStateOf(initialChessComUser) }
    var lichessUser by remember { mutableStateOf(initialLichessUser) }
    var loading by remember { mutableStateOf(false) }
    var mergedGames by remember { mutableStateOf<List<ImportedGameItem>>(emptyList()) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Sync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("المزامنة الموحدة", style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = chessComUser,
                        onValueChange = { chessComUser = it },
                        label = { Text("اسم المستخدم في Chess.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lichessUser,
                        onValueChange = { lichessUser = it },
                        label = { Text("اسم المستخدم في Lichess") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (isOffline) {
                        Text(
                            text = "المزامنة معطلة في وضع عدم الاتصال بالإنترنت.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                loading = true
                                statusMsg = null
                                val cDef = async {
                                    if (chessComUser.isNotBlank()) repository.importChessComGames(chessComUser) else null
                                }
                                val lDef = async {
                                    if (lichessUser.isNotBlank()) repository.importLichessGames(lichessUser) else null
                                }
                                val cRes = cDef.await()
                                val lRes = lDef.await()
                                val list = mutableListOf<ImportedGameItem>()
                                (cRes as? ApiResult.Success)?.data?.let { list.addAll(it) }
                                (lRes as? ApiResult.Success)?.data?.let { list.addAll(it) }
                                mergedGames = list.sortedByDescending { it.dateLabel }
                                loading = false
                                statusMsg = when {
                                    mergedGames.isNotEmpty() -> "تم دمج ${ArabicFormatters.gamesCount(mergedGames.size)} زمنيًا من المنصتين."
                                    cRes is ApiResult.Error -> cRes.arabicMessage
                                    lRes is ApiResult.Error -> lRes.arabicMessage
                                    else -> "لم يتم العثور على مباريات؛ تأكد من أسماء المستخدمين والاتصال."
                                }
                            }
                        },
                        enabled = !isOffline && !loading && (chessComUser.isNotBlank() || lichessUser.isNotBlank()),
                        modifier = Modifier.fillMaxWidth().testTag("unified_sync_btn")
                    ) {
                        if (loading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("مزامنة ودمج المباريات")
                    }
                    statusMsg?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
                }
            }
        }
        items(mergedGames) { game ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenGameInAnalysis(game) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${game.whiteName} ضد ${game.blackName}",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${game.dateLabel} • ${game.result} • ${game.timeControl}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = game.source,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomPositionEditorScreen(
    repository: ChessRepository,
    savedPositions: List<CustomPositionEntity>,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    onAnalyzeFen: (String, String) -> Unit,
    onPlayFen: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var piecesArray by remember { mutableStateOf(ChessBoard.initial().let { b -> Array(64) { i -> b.pieceAt(Square(i)) } }) }
    var selectedPalettePiece by remember { mutableStateOf<Piece?>(Piece(PieceType.QUEEN, PieceColor.WHITE)) }
    var whiteToMove by remember { mutableStateOf(true) }
    var castleWK by remember { mutableStateOf(true) }
    var castleWQ by remember { mutableStateOf(true) }
    var castleBK by remember { mutableStateOf(true) }
    var castleBQ by remember { mutableStateOf(true) }
    var enPassantInput by remember { mutableStateOf("-") }
    var titleInput by remember { mutableStateOf("موقفي المخصص") }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    val enPassantClean = enPassantInput.trim().ifBlank { "-" }
    val enPassantValid = remember(enPassantClean) {
        enPassantClean == "-" || Regex("^[a-h][36]$").matches(enPassantClean)
    }

    fun buildFen(): String {
        val sb = StringBuilder()
        for (rank in 7 downTo 0) {
            var empty = 0
            for (file in 0..7) {
                val p = piecesArray[rank * 8 + file]
                if (p == null) {
                    empty++
                } else {
                    if (empty > 0) { sb.append(empty); empty = 0 }
                    val ch = when (p.type) {
                        PieceType.KING -> 'k'
                        PieceType.QUEEN -> 'q'
                        PieceType.ROOK -> 'r'
                        PieceType.BISHOP -> 'b'
                        PieceType.KNIGHT -> 'n'
                        PieceType.PAWN -> 'p'
                    }
                    sb.append(if (p.color == PieceColor.WHITE) ch.uppercaseChar() else ch)
                }
            }
            if (empty > 0) sb.append(empty)
            if (rank > 0) sb.append('/')
        }
        sb.append(if (whiteToMove) " w " else " b ")
        val castling = buildString {
            if (castleWK) append('K')
            if (castleWQ) append('Q')
            if (castleBK) append('k')
            if (castleBQ) append('q')
        }.ifBlank { "-" }
        sb.append(castling).append(' ')
        sb.append(if (enPassantValid) enPassantClean else "-").append(" 0 1")
        return sb.toString()
    }

    val currentFen = buildFen()
    val previewBoard = ChessBoard.fromFen(currentFen) ?: ChessBoard.initial()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("محرر المواقف ومكتبة «مواقفي»", style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            ChessBoardView(
                board = previewBoard,
                interactive = true,
                showCoordinates = showCoordinates,
                palette = boardPalette,
                pieceStyle = pieceStyle,
                onSquareClickOverride = { sq ->
                    val copy = piecesArray.copyOf()
                    copy[sq.index] = selectedPalettePiece
                    piecesArray = copy
                    statusMsg = null
                }
            )
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("اختر قطعة لوضعها على الرقعة:", style = MaterialTheme.typography.titleSmall)
                    val paletteOptions: List<Pair<String, Piece?>> = listOf(
                        "مسح" to null,
                        "ملك أ" to Piece(PieceType.KING, PieceColor.WHITE),
                        "وزير أ" to Piece(PieceType.QUEEN, PieceColor.WHITE),
                        "رخ أ" to Piece(PieceType.ROOK, PieceColor.WHITE),
                        "فيل أ" to Piece(PieceType.BISHOP, PieceColor.WHITE),
                        "حصان أ" to Piece(PieceType.KNIGHT, PieceColor.WHITE),
                        "بيدق أ" to Piece(PieceType.PAWN, PieceColor.WHITE),
                        "ملك س" to Piece(PieceType.KING, PieceColor.BLACK),
                        "وزير س" to Piece(PieceType.QUEEN, PieceColor.BLACK),
                        "رخ س" to Piece(PieceType.ROOK, PieceColor.BLACK),
                        "فيل س" to Piece(PieceType.BISHOP, PieceColor.BLACK),
                        "حصان س" to Piece(PieceType.KNIGHT, PieceColor.BLACK),
                        "بيدق س" to Piece(PieceType.PAWN, PieceColor.BLACK)
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        paletteOptions.forEach { (label, piece) ->
                            FilterChip(
                                selected = selectedPalettePiece == piece,
                                onClick = { selectedPalettePiece = piece },
                                label = { Text(label) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = whiteToMove, onClick = { whiteToMove = true }, label = { Text("دور الأبيض") })
                        FilterChip(selected = !whiteToMove, onClick = { whiteToMove = false }, label = { Text("دور الأسود") })
                        OutlinedButton(onClick = {
                            val clear = Array<Piece?>(64) { null }
                            clear[Square.fromAlgebraic("e1")!!.index] = Piece(PieceType.KING, PieceColor.WHITE)
                            clear[Square.fromAlgebraic("e8")!!.index] = Piece(PieceType.KING, PieceColor.BLACK)
                            piecesArray = clear
                        }) { Text("تفريغ الرقعة") }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = castleWK, onClick = { castleWK = !castleWK }, label = { Text("تبييت قصير (أبيض)") })
                        FilterChip(selected = castleWQ, onClick = { castleWQ = !castleWQ }, label = { Text("تبييت طويل (أبيض)") })
                        FilterChip(selected = castleBK, onClick = { castleBK = !castleBK }, label = { Text("تبييت قصير (أسود)") })
                        FilterChip(selected = castleBQ, onClick = { castleBQ = !castleBQ }, label = { Text("تبييت طويل (أسود)") })
                    }
                    OutlinedTextField(
                        value = enPassantInput,
                        onValueChange = {
                            enPassantInput = it
                            statusMsg = null
                        },
                        label = { Text("مربع الأخذ بالمرور (مثل e3 أو -)") },
                        isError = !enPassantValid,
                        supportingText = if (!enPassantValid) {
                            { Text("أدخل (-) أو مربعًا في الصف 3 أو 6 مثل e3 أو d6.") }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("اسم الموقف") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val fen = buildFen()
                    if (!enPassantValid) {
                        statusMsg = "مربع الأخذ بالمرور غير صالح."
                    } else if (ChessBoard.fromFen(fen) != null) {
                        onAnalyzeFen(fen, titleInput)
                    } else {
                        statusMsg = "الموقف غير صالح (تأكد من وجود الملكين)."
                    }
                }) {
                    Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("حلل هذا الموقف")
                }
                Button(onClick = {
                    val fen = buildFen()
                    if (!enPassantValid) {
                        statusMsg = "مربع الأخذ بالمرور غير صالح."
                    } else if (ChessBoard.fromFen(fen) != null) {
                        onPlayFen(fen, titleInput)
                    } else {
                        statusMsg = "الموقف غير صالح."
                    }
                }) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("العب من هنا")
                }
                OutlinedButton(onClick = {
                    val fen = buildFen()
                    if (!enPassantValid) {
                        statusMsg = "مربع الأخذ بالمرور غير صالح."
                    } else if (ChessBoard.fromFen(fen) == null) {
                        statusMsg = "الموقف غير صالح للحفظ."
                    } else {
                        scope.launch {
                            repository.saveCustomPosition(titleInput.ifBlank { "تمرين مخصص" }, fen, "محفوظ من محرر المواقف")
                            statusMsg = "تم حفظ الموقف في مكتبة «مواقفي»."
                        }
                    }
                }) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("احفظ كتمرين")
                }
            }
            statusMsg?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
        }
        item {
            Text("مكتبة «مواقفي» (${savedPositions.size})", style = MaterialTheme.typography.titleMedium)
        }
        items(savedPositions, key = { it.id }) { pos ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).clickable { onAnalyzeFen(pos.fen, pos.titleArabic) }) {
                        Text(
                            text = pos.titleArabic,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = pos.fen,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { onPlayFen(pos.fen, pos.titleArabic) }) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "العب من هنا")
                    }
                    IconButton(onClick = { scope.launch { repository.deleteCustomPosition(pos.id) } }) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف")
                    }
                }
            }
        }
    }
}

@Composable
fun BulkPgnImportScreen(
    repository: ChessRepository,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var urlInput by remember { mutableStateOf("") }
    var rawPgnInput by remember { mutableStateOf("") }
    var sourceTag by remember { mutableStateOf("استيراد PGN") }
    var parsedItems by remember { mutableStateOf<List<Pair<ImportedGameItem, Boolean>>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    fun parseBulkText(raw: String) {
        val blocks = repository.advancedRemote.splitMultiPgn(raw)
        val items = blocks.mapNotNull { block ->
            val p = PgnParser.parse(block) ?: return@mapNotNull null
            if (p.moves.isEmpty()) return@mapNotNull null
            ImportedGameItem(
                source = sourceTag.ifBlank { "ملف PGN" },
                whiteName = p.white,
                blackName = p.black,
                whiteElo = p.whiteElo,
                blackElo = p.blackElo,
                result = p.result,
                timeControl = "مستورد",
                eco = p.eco,
                openingName = p.opening,
                pgn = block,
                dateLabel = p.date.ifBlank { "—" }
            ) to true
        }
        parsedItems = items
        statusMsg = if (items.isEmpty()) "لم يتم العثور على مباريات صالحة في الملف." else "تم تجهيز ${items.size} مباراة للمعاينة."
    }

    val fileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull().orEmpty()
            rawPgnInput = content
            parseBulkText(content)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.FolderZip, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("استيراد PGN جماعي", style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            OutlinedTextField(
                value = sourceTag,
                onValueChange = { sourceTag = it },
                label = { Text("وسم المصدر") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { fileLauncher.launch(arrayOf("*/*")) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("اختيار ملف PGN")
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("رابط ملف PGN مباشر") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        scope.launch {
                            loading = true
                            when (val res = repository.advancedRemote.fetchRawTextFromUrl(urlInput.trim())) {
                                is ApiResult.Success -> {
                                    rawPgnInput = res.data
                                    parseBulkText(res.data)
                                }
                                is ApiResult.Error -> {
                                    statusMsg = res.arabicMessage
                                }
                            }
                            loading = false
                        }
                    },
                    enabled = urlInput.isNotBlank() && !loading
                ) {
                    if (loading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    else Text("جلب")
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = rawPgnInput,
                onValueChange = { rawPgnInput = it },
                label = { Text("أو الصق عدة مباريات PGN هنا") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = { parseBulkText(rawPgnInput) }, enabled = rawPgnInput.isNotBlank()) {
                Text("معاينة المباريات")
            }
            statusMsg?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
        }
        items(parsedItems.indices.toList()) { idx ->
            val (item, checked) = parsedItems[idx]
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { c ->
                            parsedItems = parsedItems.toMutableList().also { it[idx] = item to c }
                        }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${item.whiteName} ضد ${item.blackName}",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${item.result} • ${item.openingName.ifBlank { item.eco }}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        if (parsedItems.any { it.second }) {
            item {
                Button(
                    onClick = {
                        scope.launch {
                            val selected = parsedItems.filter { it.second }.map { it.first }
                            selected.forEach { repository.saveAnalyzedGame(it, emptyList()) }
                            statusMsg = "تم استيراد ${selected.size} مباراة إلى السجل المحلي بنجاح."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("استيراد المحدد إلى السجل المحلي")
                }
            }
        }
    }
}

@Composable
fun BackupRestoreScreen(
    repository: ChessRepository,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    val createBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val writeResult = runCatching {
                    val json = repository.backupService.exportAllToJson()
                    withContext(Dispatchers.IO) {
                        val stream = context.contentResolver.openOutputStream(uri)
                            ?: error("تعذر فتح مسار الحفظ")
                        stream.bufferedWriter().use { it.write(json) }
                    }
                }
                statusMsg = if (writeResult.isSuccess) {
                    "تم تصدير النسخة الاحتياطية بنجاح."
                } else {
                    "تعذر حفظ ملف النسخة الاحتياطية على الجهاز."
                }
            }
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (!text.isNullOrBlank()) pendingRestoreJson = text
            else statusMsg = "تعذر قراءة ملف النسخة الاحتياطية."
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("النسخ الاحتياطي والاستعادة", style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "صدّر جميع بياناتك (المباريات المحللة، إتقان الافتتاحيات، الريبيرتوار، جدول التكرار المتباعد، ومواقعك) إلى ملف JSON واحد.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = { createBackupLauncher.launch("chess_school_backup.json") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("حفظ نسخة احتياطية كملف JSON")
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val json = repository.backupService.exportAllToJson()
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, json)
                                    type = "application/json"
                                }
                                context.startActivity(Intent.createChooser(intent, "مشاركة النسخة الاحتياطية"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("مشاركة النسخة الاحتياطية")
                    }
                    OutlinedButton(
                        onClick = { openBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("استعادة من ملف JSON")
                    }
                    statusMsg?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
    }

    pendingRestoreJson?.let { json ->
        AlertDialog(
            onDismissRequest = { pendingRestoreJson = null },
            title = { Text("تأكيد استبدال البيانات") },
            text = { Text("ستقوم الاستعادة باستبدال السجلات الحالية ببيانات النسخة الاحتياطية. هل تريد المتابعة؟") },
            confirmButton = {
                Button(onClick = {
                    val target = json
                    pendingRestoreJson = null
                    scope.launch {
                        val res = repository.backupService.importFromJson(target)
                        statusMsg = res.fold(
                            onSuccess = { count ->
                                "تمت استعادة ${ArabicFormatters.countPhrase(count, "عنصر واحد", "عنصران", "عناصر", "عنصرًا")} بنجاح."
                            },
                            onFailure = { "فشلت الاستعادة: ملف JSON غير صالح." }
                        )
                    }
                }) { Text("نعم، استعادة") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreJson = null }) { Text("إلغاء") }
            }
        )
    }
}
