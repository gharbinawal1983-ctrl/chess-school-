package com.example.ui.screens.advanced

import android.Manifest
import android.os.Build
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.data.local.BoardPalette
import com.example.data.local.DailyGoalType
import com.example.data.local.PieceStyle
import com.example.data.local.RepertoireEntity
import com.example.data.local.SpacedRepetitionItemEntity
import com.example.data.local.UserSettings
import com.example.data.remote.ApiResult
import com.example.data.remote.ExplorerMoveStat
import com.example.data.repository.BuiltInCurriculum
import com.example.data.repository.ChessRepository
import com.example.data.system.ReviewNotificationHelper
import com.example.ui.components.BoardArrow
import com.example.ui.components.ChessBoardView
import com.example.ui.components.WeeklyProgressRing
import com.example.ui.theme.ArabicFormatters
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun parseLinesJson(json: String): List<List<String>> {
    if (json.isBlank()) return emptyList()
    return runCatching {
        val arr = JSONArray(json)
        List(arr.length()) { idx ->
            val sub = arr.optJSONArray(idx) ?: JSONArray()
            List(sub.length()) { j -> sub.optString(j) }.filter { it.isNotBlank() }
        }.filter { it.isNotEmpty() }
    }.getOrDefault(emptyList())
}

private fun encodeLinesJson(lines: List<List<String>>): String {
    val arr = JSONArray()
    lines.forEach { line ->
        val sub = JSONArray()
        line.forEach { sub.put(it) }
        arr.put(sub)
    }
    return arr.toString()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RepertoireBuilderScreen(
    repertoires: List<RepertoireEntity>,
    repository: ChessRepository,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    isOffline: Boolean,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var nameInput by remember { mutableStateOf("افتتاحي المفضل") }
    var sideWhite by remember { mutableStateOf(true) }
    var selectedRep by remember { mutableStateOf<RepertoireEntity?>(null) }

    var lineUciMoves by remember { mutableStateOf<List<String>>(emptyList()) }
    var board by remember { mutableStateOf(ChessBoard.initial()) }
    var explorerMoves by remember { mutableStateOf<List<ExplorerMoveStat>>(emptyList()) }
    var explorerLoading by remember { mutableStateOf(false) }

    var practiceMode by remember { mutableStateOf(false) }
    var practiceLineIdx by remember { mutableIntStateOf(0) }
    var practiceStepIdx by remember { mutableIntStateOf(0) }
    var practiceFeedback by remember { mutableStateOf<String?>(null) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(repertoires) {
        val sel = selectedRep
        if (sel != null) {
            selectedRep = repertoires.firstOrNull { it.id == sel.id }
        }
    }

    val activeLines = remember(selectedRep) {
        selectedRep?.let { parseLinesJson(it.linesJson) }.orEmpty()
    }

    val holesFound = remember(activeLines, selectedRep) {
        val isWhiteRep = selectedRep?.sideWhite ?: true
        val holes = mutableListOf<String>()
        // Check if any saved line ends on the opponent's move without our prepared reply
        activeLines.forEachIndexed { idx, line ->
            val endsOnUserTurn = (isWhiteRep && line.size % 2 == 0) || (!isWhiteRep && line.size % 2 == 1)
            if (endsOnUserTurn && line.isNotEmpty()) {
                holes.add("الخط #${idx + 1}: ينتهي بدورك بعد (${line.takeLast(2).joinToString(" ")}) دون رد مُعد.")
            }
        }
        // Check if first user move has fewer than 2 prepared responses to common replies
        if (activeLines.size == 1) {
            holes.add("ثغرة محتملة: لديك خط واحد فقط؛ أضف تفرعات لردود الخصم الشائعة من المستكشف.")
        }
        holes
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("منشئ الريبيرتوار الافتتاحي", style = MaterialTheme.typography.headlineSmall)
            }
        }

        // Create Repertoire Card
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("إنشاء ريبيرتوار جديد", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("اسم الريبيرتوار") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("repertoire_name_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = sideWhite,
                            onClick = { sideWhite = true },
                            label = { Text("للأبيض") }
                        )
                        FilterChip(
                            selected = !sideWhite,
                            onClick = { sideWhite = false },
                            label = { Text("للأسود") }
                        )
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                val id = repository.upsertRepertoire(
                                    RepertoireEntity(
                                        nameArabic = nameInput.ifBlank { "ريبيرتوار جديد" },
                                        sideWhite = sideWhite,
                                        linesJson = "[]",
                                        version = 1
                                    )
                                )
                                selectedRep = RepertoireEntity(
                                    id = id,
                                    nameArabic = nameInput.ifBlank { "ريبيرتوار جديد" },
                                    sideWhite = sideWhite,
                                    linesJson = "[]",
                                    version = 1
                                )
                                board = ChessBoard.initial()
                                lineUciMoves = emptyList()
                                statusMsg = "تم إنشاء الريبيرتوار وحفظه في قاعدة البيانات."
                            }
                        },
                        modifier = Modifier.testTag("create_repertoire_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("إنشاء")
                    }
                }
            }
        }

        if (repertoires.isNotEmpty()) {
            item {
                Text("مجموعاتك المحفوظة (${repertoires.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(repertoires, key = { it.id }) { rep ->
                val count = parseLinesJson(rep.linesJson).size
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedRep?.id == rep.id) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedRep = rep
                            practiceMode = false
                            board = ChessBoard.initial()
                            lineUciMoves = emptyList()
                            explorerMoves = emptyList()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rep.nameArabic,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${if (rep.sideWhite) "الأبيض" else "الأسود"} • ${ArabicFormatters.linesCount(count)} • الإصدار ${rep.version}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            scope.launch {
                                repository.deleteRepertoire(rep.id)
                                if (selectedRep?.id == rep.id) selectedRep = null
                            }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف الريبيرتوار")
                        }
                    }
                }
            }
        }

        selectedRep?.let { rep ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "العمل على: ${rep.nameArabic}",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            FilterChip(
                                selected = practiceMode,
                                onClick = {
                                    practiceMode = !practiceMode
                                    if (practiceMode && activeLines.isNotEmpty()) {
                                        practiceLineIdx = 0
                                        practiceStepIdx = 0
                                        board = ChessBoard.initial()
                                        practiceFeedback = "العب نقلتك المحفوظة في الخط #1!"
                                        // If user is Black and white starts
                                        if (!rep.sideWhite && activeLines[0].isNotEmpty()) {
                                            val first = activeLines[0][0]
                                            board.applyUciMove(first)?.let {
                                                board = it.first
                                                practiceStepIdx = 1
                                            }
                                        }
                                    }
                                },
                                label = { Text(if (practiceMode) "وضع البناء" else "تدريب الخطوط") }
                            )
                        }

                        ChessBoardView(
                            board = board,
                            flipped = !rep.sideWhite,
                            interactive = true,
                            showCoordinates = showCoordinates,
                            palette = boardPalette,
                            pieceStyle = pieceStyle,
                            onMoveSelected = { move ->
                                val uci = move.toUci()
                                if (!practiceMode) {
                                    board = board.applyMove(move)
                                    lineUciMoves = lineUciMoves + uci
                                } else {
                                    val line = activeLines.getOrNull(practiceLineIdx).orEmpty()
                                    val expected = line.getOrNull(practiceStepIdx)
                                    if (expected == null) {
                                        practiceFeedback = "تم إكمال هذا الخط!"
                                    } else if (uci == expected) {
                                        var nextB = board.applyMove(move)
                                        var nextIdx = practiceStepIdx + 1
                                        val oppMove = line.getOrNull(nextIdx)
                                        if (oppMove != null) {
                                            nextB.applyUciMove(oppMove)?.let {
                                                nextB = it.first
                                                nextIdx += 1
                                            }
                                        }
                                        board = nextB
                                        practiceStepIdx = nextIdx
                                        practiceFeedback = if (nextIdx >= line.size) {
                                            "ممتاز! أتممت الخط المحفوظ بنجاح ✓"
                                        } else {
                                            "نقلة صحيحة! واصل التدريب."
                                        }
                                    } else {
                                        practiceFeedback = "نقلة مختلفة عن الريبيرتوار! المتوقع: $expected"
                                    }
                                }
                            }
                        )

                        if (!practiceMode) {
                            Text(
                                text = "الخط الحالي: ${lineUciMoves.joinToString(" ").ifBlank { "حرّك القطع على الرقعة لبناء الخط" }}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (lineUciMoves.isEmpty()) return@Button
                                        scope.launch {
                                            val updated = (activeLines + listOf(lineUciMoves)).distinct()
                                            val newEntity = rep.copy(
                                                linesJson = encodeLinesJson(updated),
                                                version = rep.version + 1,
                                                updatedAt = System.currentTimeMillis()
                                            )
                                            repository.upsertRepertoire(newEntity)
                                            repository.enqueueRepertoireLineForSm2(
                                                repertoireName = newEntity.nameArabic,
                                                lineUci = lineUciMoves,
                                                sideWhite = newEntity.sideWhite
                                            )
                                            selectedRep = newEntity
                                            statusMsg = "تم حفظ الخط (الإصدار ${newEntity.version}) وإضافته لمراجعة SM-2."
                                        }
                                    },
                                    enabled = lineUciMoves.isNotEmpty()
                                ) {
                                    Text("حفظ الخط")
                                }
                                OutlinedButton(
                                    onClick = {
                                        board = ChessBoard.initial()
                                        lineUciMoves = emptyList()
                                        explorerMoves = emptyList()
                                    }
                                ) {
                                    Text("مسح الرقعة")
                                }
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            explorerLoading = true
                                            when (val res = repository.fetchExplorer(board.toFen(), mastersMode = true)) {
                                                is ApiResult.Success -> explorerMoves = res.data.moves.take(5)
                                                is ApiResult.Error -> statusMsg = res.arabicMessage
                                            }
                                            explorerLoading = false
                                        }
                                    },
                                    enabled = !isOffline && !explorerLoading
                                ) {
                                    Icon(Icons.Default.TravelExplore, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isOffline) "المستكشف (غير متصل)" else "استيراد من المستكشف")
                                }
                            }

                            if (explorerLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp))
                            }

                            if (explorerMoves.isNotEmpty()) {
                                Text("نقلات المستكشف (اضغط لإضافتها للخط):", style = MaterialTheme.typography.labelLarge)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    explorerMoves.forEach { stat ->
                                        FilterChip(
                                            selected = false,
                                            onClick = {
                                                board.applyUciMove(stat.uci)?.let {
                                                    board = it.first
                                                    lineUciMoves = lineUciMoves + stat.uci
                                                    explorerMoves = emptyList()
                                                }
                                            },
                                            label = { Text("${stat.san} (${stat.totalGames})") }
                                        )
                                    }
                                }
                            }
                        } else {
                            practiceFeedback?.let {
                                Text(it, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                            if (activeLines.isEmpty()) {
                                Text("لا توجد خطوط محفوظة للتدريب بعد.", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        if (activeLines.isNotEmpty()) {
                            Text("الخطوط المحفوظة (${activeLines.size}):", style = MaterialTheme.typography.titleSmall)
                            activeLines.forEachIndexed { idx, ln ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${idx + 1}. ${ln.joinToString(" ")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = {
                                        scope.launch {
                                            val updated = activeLines.toMutableList().apply { removeAt(idx) }
                                            val newEntity = rep.copy(
                                                linesJson = encodeLinesJson(updated),
                                                version = rep.version + 1,
                                                updatedAt = System.currentTimeMillis()
                                            )
                                            repository.upsertRepertoire(newEntity)
                                            selectedRep = newEntity
                                        }
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف الخط", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        if (holesFound.isNotEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        Text("ثغرات الريبيرتوار المكتشفة", fontWeight = FontWeight.Bold)
                                    }
                                    holesFound.forEach { hole ->
                                        Text("• $hole", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        statusMsg?.let { msg ->
            item { Text(msg, color = MaterialTheme.colorScheme.primary) }
        }
    }
}

@Composable
fun SpacedRepetitionScreen(
    items: List<SpacedRepetitionItemEntity>,
    dailyStreak: Int,
    repository: ChessRepository,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val now = System.currentTimeMillis()
    val dueItems = remember(items) { items.filter { it.nextReviewEpochMs <= now } }
    var currentIndex by remember { mutableIntStateOf(0) }
    val activeItem = dueItems.getOrNull(currentIndex) ?: dueItems.firstOrNull()

    var board by remember(activeItem?.itemKey) {
        mutableStateOf(activeItem?.let { ChessBoard.fromFen(it.fen) } ?: ChessBoard.initial())
    }
    var solved by remember(activeItem?.itemKey) { mutableStateOf(false) }
    var failedTry by remember(activeItem?.itemKey) { mutableStateOf(false) }
    var feedback by remember(activeItem?.itemKey) { mutableStateOf<String?>(null) }
    var celebrationMsg by remember { mutableStateOf<String?>(null) }
    var notifMessage by remember { mutableStateOf<String?>(null) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReviewNotificationHelper.showReviewReminder(context, dueItems.size, dailyStreak)
            notifMessage = "تم تفعيل تذكير المراجعة اليومي وإرسال تنبيه تجريبي ✓"
        } else {
            notifMessage = "لم يتم منح إذن الإشعارات."
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("مراجعة اليوم (SM-2)", style = MaterialTheme.typography.headlineSmall)
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "السلسلة: ${ArabicFormatters.daysCount(dailyStreak)} • مستحق: ${dueItems.size}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        ReviewNotificationHelper.showReviewReminder(context, dueItems.size, dailyStreak)
                        notifMessage = "تم إرسال تذكير المراجعة بنجاح ✓"
                    }
                },
                modifier = Modifier.testTag("sr_enable_notifications_btn")
            ) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("تفعيل تذكير المراجعة اليومي")
            }
            notifMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
        }

        celebrationMsg?.let { msg ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(msg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (activeItem == null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("أنجزت جميع مراجعات اليوم!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (items.isEmpty()) {
                                "الألغاز التي تخطئ فيها وأخطاؤك في المباريات ستُضاف تلقائيًا هنا لتراجعها بجدولة SM-2."
                            } else {
                                "لديك ${items.size} عناصر مجدولة للأيام القادمة. حافظ على حل الألغاز والتحليل يوميًا."
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (items.isEmpty()) {
                            Button(onClick = {
                                scope.launch {
                                    BuiltInCurriculum.puzzles.take(3).forEach { repository.enqueueSpacedRepetitionPuzzle(it) }
                                }
                            }) {
                                Text("أضف 3 تمارين نموذجية للمراجعة الآن")
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(activeItem.titleArabic, style = MaterialTheme.typography.titleMedium)
                        val typeArabic = when (activeItem.itemType) {
                            "PUZZLE" -> "لغز فائت"
                            "REPERTOIRE" -> "ريبيرتوار (SM-2)"
                            else -> "خطأ من مباراتك"
                        }
                        Text(
                            text = "النوع: $typeArabic • التكرارات: ${activeItem.repetitions}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ChessBoardView(
                            board = board,
                            flipped = board.sideToMove == PieceColor.BLACK,
                            interactive = !solved,
                            showCoordinates = showCoordinates,
                            palette = boardPalette,
                            pieceStyle = pieceStyle,
                            onMoveSelected = { move ->
                                val expected = activeItem.solutionUciCsv.split(',').firstOrNull()?.trim().orEmpty()
                                if (move.toUci() == expected) {
                                    board = board.applyMove(move)
                                    solved = true
                                    feedback = "إجابة متقنة! قيّم مدى سهولة التذكّر أدناه:"
                                } else {
                                    failedTry = true
                                    feedback = "ليست النقلة المثلى. تلميح: ${activeItem.hintArabic}"
                                }
                            }
                        )
                        feedback?.let {
                            Text(
                                text = it,
                                color = if (solved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        if (solved || failedTry) {
                            Text("تقييم المراجعة (SM-2):", style = MaterialTheme.typography.labelLarge)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            repository.recordSpacedRepetitionReview(activeItem, 2)
                                            currentIndex = 0
                                            if (dueItems.size <= 1) celebrationMsg = "أحسنت! أتممت مراجعة اليوم وحافظت على السلسلة."
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("صعب") }
                                Button(
                                    onClick = {
                                        scope.launch {
                                            repository.recordSpacedRepetitionReview(activeItem, 4)
                                            currentIndex = 0
                                            if (dueItems.size <= 1) celebrationMsg = "رائع! أنهيت مراجعة اليوم بنجاح 🎉"
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("جيد") }
                                Button(
                                    onClick = {
                                        scope.launch {
                                            repository.recordSpacedRepetitionReview(activeItem, 5)
                                            currentIndex = 0
                                            if (dueItems.size <= 1) celebrationMsg = "ممتاز! سلسلة من ${ArabicFormatters.daysCount(dailyStreak + 1)} في تقدم مستمر 🔥"
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("ممتاز") }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class DailyPlanTask(
    val id: String,
    val titleArabic: String,
    val durationArabic: String,
    val targetActionArabic: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyTrainingPlanScreen(
    settings: UserSettings,
    weeklySolved: Int,
    onSelectGoal: (DailyGoalType) -> Unit,
    onToggleTask: (String) -> Unit,
    onLaunchLessons: () -> Unit,
    onLaunchPuzzles: () -> Unit,
    onLaunchEndgames: () -> Unit,
    onLaunchAnalysis: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayPrefix = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) + ":" }
    val completedSet = remember(settings.dailyPlanCompletedCsv, todayPrefix) {
        if (settings.dailyPlanCompletedCsv.startsWith(todayPrefix)) {
            settings.dailyPlanCompletedCsv.removePrefix(todayPrefix).split(',').filter { it.isNotBlank() }.toSet()
        } else emptySet()
    }

    val planTasks = remember(settings.dailyGoalType) {
        when (settings.dailyGoalType) {
            DailyGoalType.TACTICS -> listOf(
                DailyPlanTask("t_lesson", "1 درس تكتيك أو وسط مباراة", "5 دقائق", "افتح الدروس"),
                DailyPlanTask("t_puzzles", "5 ألغاز تكتيكية مركّزة", "8 دقائق", "افتح الألغاز"),
                DailyPlanTask("t_endgame", "1 تمرين نهاية أساسي", "5 دقائق", "افتح النهايات"),
                DailyPlanTask("t_analysis", "تحليل مباراة واحدة ومراجعة الأخطاء", "7 دقائق", "افتح التحليل")
            )
            DailyGoalType.OPENINGS -> listOf(
                DailyPlanTask("o_lesson", "مراجعة خطين في الافتتاحيات", "7 دقائق", "افتح الدروس"),
                DailyPlanTask("o_puzzles", "3 ألغاز تكتيكية افتتاحية", "5 دقائق", "افتح الألغاز"),
                DailyPlanTask("o_endgame", "1 نهاية متوقعة من افتتاحك", "5 دقائق", "افتح النهايات"),
                DailyPlanTask("o_analysis", "فحص أخطاء الافتتاح في آخر مباراة", "8 دقائق", "افتح التحليل")
            )
            DailyGoalType.ENDGAMES -> listOf(
                DailyPlanTask("e_lesson", "قراءة قاعدة نهاية مع مثال عملي", "5 دقائق", "افتح الدروس"),
                DailyPlanTask("e_endgame", "إتمام تمرينَي نهايات أمام المحرك", "10 دقائق", "افتح النهايات"),
                DailyPlanTask("e_puzzles", "3 ألغاز نهايات وتكشيش", "5 دقائق", "افتح الألغاز"),
                DailyPlanTask("e_analysis", "تحليل مرحلة النهاية في مباراة سابقة", "5 دقائق", "افتح التحليل")
            )
            DailyGoalType.CALCULATION -> listOf(
                DailyPlanTask("c_lesson", "مراجعة فكرة تشتيت أو كش مضاد", "6 دقائق", "افتح الدروس"),
                DailyPlanTask("c_puzzles", "5 ألغاز حساب عميق دون تلميح", "10 دقائق", "افتح الألغاز"),
                DailyPlanTask("c_endgame", "حساب تفرعات نهاية بيادق", "5 دقائق", "افتح النهايات"),
                DailyPlanTask("c_analysis", "تحديد أطول تفريعة في مباراتك", "7 دقائق", "افتح التحليل")
            )
        }
    }

    val completedCount = planTasks.count { it.id in completedSet }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("خطة التدريب اليومية (15–30 دقيقة)", style = MaterialTheme.typography.headlineSmall) }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    WeeklyProgressRing(completed = completedCount, goal = planTasks.size, unitLabel = "مهمة")
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("إنجاز اليوم: $completedCount من ${planTasks.size}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "السلسلة اليومية: ${ArabicFormatters.daysCount(settings.dailyStreak)} • ألغاز الأسبوع: ${ArabicFormatters.puzzlesCount(weeklySolved)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Text("اختر هدفك الحالي:", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DailyGoalType.entries.forEach { goal ->
                    FilterChip(
                        selected = settings.dailyGoalType == goal,
                        onClick = { onSelectGoal(goal) },
                        label = { Text(goal.arabicName) }
                    )
                }
            }
        }

        items(planTasks, key = { it.id }) { task ->
            val checked = task.id in completedSet
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (checked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onToggleTask(task.id) },
                        modifier = Modifier.semantics { contentDescription = "تبديل مهمة ${task.titleArabic}" }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.titleArabic, fontWeight = FontWeight.Bold)
                        Text(task.durationArabic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(onClick = {
                        when {
                            task.id.endsWith("lesson") -> onLaunchLessons()
                            task.id.endsWith("puzzles") -> onLaunchPuzzles()
                            task.id.endsWith("endgame") -> onLaunchEndgames()
                            else -> onLaunchAnalysis()
                        }
                    }) {
                        Text(task.targetActionArabic)
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("الملخص الأسبوعي", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "خلال هذا الأسبوع حللت ${ArabicFormatters.puzzlesCount(weeklySolved)} وحافظت على سلسلة ${ArabicFormatters.daysCount(settings.dailyStreak)}. الاستمرار يوميًا لمدة 20 دقيقة يرفع مستواك بشكل ملحوظ.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
