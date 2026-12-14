package com.example.ui.screens.advanced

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoard
import com.example.chess.PgnParser
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.data.local.BoardPalette
import com.example.data.local.GuessGameScoreEntity
import com.example.data.local.PatternDrillStatEntity
import com.example.data.local.PieceStyle
import com.example.data.remote.ImportedGameItem
import com.example.data.repository.AdvancedCurriculum
import com.example.data.repository.ChessRepository
import com.example.data.repository.FamousAnnotatedGame
import com.example.data.repository.MastersAndTrapsCurriculum
import com.example.data.repository.MiddlegameLesson
import com.example.data.repository.OpeningTrap
import com.example.ui.components.BoardArrow
import com.example.ui.components.ChessBoardView
import com.example.ui.theme.ArabicFormatters
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GuessTheMoveScreen(
    guessScores: List<GuessGameScoreEntity>,
    repository: ChessRepository,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val games = MastersAndTrapsCurriculum.famousGames
    var selectedGame by remember { mutableStateOf<FamousAnnotatedGame?>(null) }
    var parsedMoves by remember { mutableStateOf(emptyList<Pair<com.example.chess.ChessMove, String>>()) }
    var stepIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var revealed by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    val currentGame = selectedGame
    val keySteps = currentGame?.keyMovesForGuess.orEmpty()
    val activeKeyStep = keySteps.getOrNull(stepIndex)

    val boardBeforeStep = remember(currentGame, parsedMoves, activeKeyStep) {
        if (currentGame == null || activeKeyStep == null) ChessBoard.initial()
        else {
            var b = ChessBoard.initial()
            val limit = activeKeyStep.plyIndexZeroBased.coerceAtMost(parsedMoves.size)
            for (i in 0 until limit) b = b.applyMove(parsedMoves[i].first)
            b
        }
    }
    val expectedMove = activeKeyStep?.let { parsedMoves.getOrNull(it.plyIndexZeroBased) }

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
                Text("خمّن النقلة (20 مباراة)", style = MaterialTheme.typography.headlineSmall)
                if (currentGame != null) {
                    OutlinedButton(onClick = { selectedGame = null }) {
                        Text("المباريات")
                    }
                }
            }
        }

        if (currentGame == null) {
            items(games, key = { it.id }) { game ->
                val prevScore = guessScores.firstOrNull { it.gameId == game.id }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val parsed = PgnParser.parse(game.pgn)?.moves.orEmpty()
                            parsedMoves = parsed
                            selectedGame = game
                            stepIndex = 0
                            correctCount = 0
                            revealed = false
                            feedback = null
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = game.titleArabic,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${game.whitePlayer} ضد ${game.blackPlayer} (${game.year})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (prevScore != null) {
                            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.small) {
                                Text("${prevScore.accuracyPercent}%", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        } else if (activeKeyStep != null && expectedMove != null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${currentGame.titleArabic} — السؤال ${stepIndex + 1}/${keySteps.size}", style = MaterialTheme.typography.titleMedium)
                        Text(activeKeyStep.questionArabic, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        ChessBoardView(
                            board = if (revealed) boardBeforeStep.applyMove(expectedMove.first) else boardBeforeStep,
                            flipped = boardBeforeStep.sideToMove == PieceColor.BLACK,
                            interactive = !revealed,
                            showCoordinates = showCoordinates,
                            palette = boardPalette,
                            pieceStyle = pieceStyle,
                            lastMove = if (revealed) expectedMove.first.from to expectedMove.first.to else null,
                            onMoveSelected = { move ->
                                val isRight = move.toUci() == expectedMove.first.toUci()
                                if (isRight) correctCount += 1
                                revealed = true
                                feedback = if (isRight) {
                                    "إجابة مطابقة لنقلة الأستاذ (${expectedMove.second})! ${activeKeyStep.masterCommentArabic}"
                                } else {
                                    "لعبت ${boardBeforeStep.moveToSan(move)}، بينما لعب الأستاذ (${expectedMove.second}): ${activeKeyStep.masterCommentArabic}"
                                }
                                if (stepIndex + 1 >= keySteps.size) {
                                    scope.launch {
                                        repository.saveGuessGameScore(currentGame.id, currentGame.titleArabic, correctCount, keySteps.size)
                                    }
                                }
                            }
                        )
                        feedback?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary) }
                        if (revealed) {
                            if (stepIndex + 1 < keySteps.size) {
                                Button(onClick = {
                                    stepIndex += 1
                                    revealed = false
                                    feedback = null
                                }) { Text("الموقف التالي") }
                            } else {
                                val pct = (correctCount * 100) / keySteps.size.coerceAtLeast(1)
                                Text("أنهيت المباراة! الدقة المسجلة: $pct% ($correctCount/${keySteps.size})", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnnotatedMastersScreen(
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    onOpenInAnalysis: (ImportedGameItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val games = MastersAndTrapsCurriculum.famousGames
    var selectedGame by remember { mutableStateOf<FamousAnnotatedGame?>(null) }
    var ply by remember { mutableIntStateOf(0) }
    val parsed = remember(selectedGame) { selectedGame?.let { PgnParser.parse(it.pgn) } }
    val boards = remember(parsed) {
        if (parsed == null) listOf(ChessBoard.initial())
        else {
            val out = mutableListOf(ChessBoard.initial())
            parsed.moves.forEach { out.add(out.last().applyMove(it.first)) }
            out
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
                Text("مباريات الأساتذة المشروحة (${games.size})", style = MaterialTheme.typography.headlineSmall)
                if (selectedGame != null) {
                    OutlinedButton(onClick = { selectedGame = null }) { Text("القائمة") }
                }
            }
        }

        if (selectedGame == null) {
            items(games, key = { it.id }) { g ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedGame = g
                        ply = 0
                    }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = g.titleArabic,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${g.whitePlayer} ضد ${g.blackPlayer} • ${g.year} • ${g.openingArabic}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(g.introArabic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            val game = selectedGame!!
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(game.titleArabic, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${game.whitePlayer} ضد ${game.blackPlayer} (${game.year})", style = MaterialTheme.typography.bodySmall)
                        Text(game.introArabic, style = MaterialTheme.typography.bodyMedium)
                        ChessBoardView(
                            board = boards.getOrElse(ply) { boards.last() },
                            interactive = false,
                            showCoordinates = showCoordinates,
                            palette = boardPalette,
                            pieceStyle = pieceStyle
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = { if (ply > 0) ply -= 1 }, enabled = ply > 0) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "النقلة السابقة")
                            }
                            Text("نقلة $ply / ${(boards.size - 1).coerceAtLeast(0)}")
                            OutlinedButton(onClick = { if (ply < boards.lastIndex) ply += 1 }, enabled = ply < boards.lastIndex) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "النقلة التالية")
                            }
                        }
                        game.keyMovesForGuess.firstOrNull { it.plyIndexZeroBased + 1 == ply }?.let { note ->
                            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.small) {
                                Text(note.masterCommentArabic, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Button(
                            onClick = {
                                onOpenInAnalysis(
                                    ImportedGameItem(
                                        source = "مكتبة الأساتذة",
                                        whiteName = game.whitePlayer,
                                        blackName = game.blackPlayer,
                                        whiteElo = "أستاذ كبير",
                                        blackElo = "أستاذ كبير",
                                        result = parsed?.result ?: "*",
                                        timeControl = "كلاسيكي",
                                        eco = "",
                                        openingName = game.openingArabic,
                                        pgn = game.pgn,
                                        dateLabel = game.year.toString()
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("افتح في التحليل")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OpeningTrapsScreen(
    learnedTrapsCsv: String,
    onToggleLearned: (String) -> Unit,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    modifier: Modifier = Modifier
) {
    val traps = MastersAndTrapsCurriculum.openingTraps
    val learnedSet = remember(learnedTrapsCsv) { learnedTrapsCsv.split(',').filter { it.isNotBlank() }.toSet() }
    var search by remember { mutableStateOf("") }
    var selectedTrap by remember { mutableStateOf<OpeningTrap?>(null) }
    var ply by remember { mutableIntStateOf(0) }

    val filtered = remember(search) {
        if (search.isBlank()) traps
        else traps.filter { it.titleArabic.contains(search, true) || it.openingArabic.contains(search, true) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("مصائد الافتتاحيات (${learnedSet.size}/${traps.size})", style = MaterialTheme.typography.headlineSmall)
                if (selectedTrap != null) {
                    OutlinedButton(onClick = { selectedTrap = null }) { Text("القائمة") }
                }
            }
        }

        if (selectedTrap == null) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("ابحث عن مصيدة أو افتتاحية") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (filtered.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "لا توجد مصائد مطابقة لعبارة البحث.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            OutlinedButton(onClick = { search = "" }) {
                                Text("مسح البحث")
                            }
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { trap ->
                    val learned = trap.id in learnedSet
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth().clickable {
                            selectedTrap = trap
                            ply = 0
                        }
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = trap.titleArabic,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${trap.openingArabic} • لصالح ${trap.sidePunishing}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (learned) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "تم التعلم", tint = MaterialTheme.colorScheme.primary)
                            } else {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        } else {
            val trap = selectedTrap!!
            val parsed = PgnParser.parse(trap.pgn)
            val boards = mutableListOf(ChessBoard.initial()).apply {
                parsed?.moves?.forEach { add(last().applyMove(it.first)) }
            }
            val learned = trap.id in learnedSet
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(trap.titleArabic, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${trap.openingArabic} • يعاقب ${trap.sidePunishing}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        ChessBoardView(
                            board = boards.getOrElse(ply) { boards.last() },
                            flipped = trap.sidePunishing == "الأسود",
                            interactive = false,
                            showCoordinates = showCoordinates,
                            palette = boardPalette,
                            pieceStyle = pieceStyle
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = { if (ply > 0) ply -= 1 }, enabled = ply > 0) { Text("السابق") }
                            Text("نقلة $ply / ${(boards.size - 1).coerceAtLeast(0)}")
                            OutlinedButton(onClick = { if (ply < boards.lastIndex) ply += 1 }, enabled = ply < boards.lastIndex) { Text("التالي") }
                        }
                        Text("الفكرة: ${trap.explanationArabic}", style = MaterialTheme.typography.bodyMedium)
                        Text("كيف تتجنبها: ${trap.howToAvoidArabic}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        FilterChip(
                            selected = learned,
                            onClick = { onToggleLearned(trap.id) },
                            label = { Text(if (learned) "تم التعلم ✓" else "تحديد كمُتعَلَّم") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MiddlegameLessonsScreen(
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    modifier: Modifier = Modifier
) {
    val lessons = AdvancedCurriculum.middlegameLessons
    var selectedLesson by remember { mutableStateOf<MiddlegameLesson?>(null) }
    var practiceIdx by remember { mutableIntStateOf(0) }
    var practiceBoard by remember { mutableStateOf(ChessBoard.initial()) }
    var practiceFeedback by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("دروس وسط المباراة (5 دروس)", style = MaterialTheme.typography.headlineSmall)
                if (selectedLesson != null) {
                    OutlinedButton(onClick = { selectedLesson = null }) { Text("الدروس") }
                }
            }
        }

        if (selectedLesson == null) {
            items(lessons, key = { it.id }) { lesson ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedLesson = lesson
                        practiceIdx = 0
                        practiceFeedback = null
                        practiceBoard = ChessBoard.fromFen(lesson.practicePositions[0].fen) ?: ChessBoard.initial()
                    }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(lesson.titleArabic, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(lesson.summaryArabic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            val lesson = selectedLesson!!
            val demoBoard = ChessBoard.fromFen(lesson.demoFen) ?: ChessBoard.initial()
            val arrowFrom = Square.fromAlgebraic(lesson.highlightArrowUci.take(2))
            val arrowTo = Square.fromAlgebraic(lesson.highlightArrowUci.substring(2, 4))
            val arrows = if (arrowFrom != null && arrowTo != null) listOf(BoardArrow(arrowFrom, arrowTo, Color(0xCC2E8B57))) else emptyList()
            val activePractice = lesson.practicePositions.getOrNull(practiceIdx)

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(lesson.titleArabic, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(lesson.summaryArabic, style = MaterialTheme.typography.bodyMedium)
                        Text("نصيحة ذهبية: ${lesson.keyAdviceArabic}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        ChessBoardView(
                            board = demoBoard,
                            interactive = false,
                            showCoordinates = showCoordinates,
                            palette = boardPalette,
                            pieceStyle = pieceStyle,
                            arrows = arrows
                        )
                    }
                }
            }

            if (activePractice != null) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("تطبيق عملي (${practiceIdx + 1}/2): ${activePractice.titleArabic}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(activePractice.hintArabic, style = MaterialTheme.typography.bodySmall)
                            ChessBoardView(
                                board = practiceBoard,
                                interactive = true,
                                showCoordinates = showCoordinates,
                                palette = boardPalette,
                                pieceStyle = pieceStyle,
                                onMoveSelected = { mv ->
                                    if (mv.toUci() == activePractice.solutionUci) {
                                        practiceBoard = practiceBoard.applyMove(mv)
                                        practiceFeedback = "ممتاز! نقلة استراتيجية موفقة ✓"
                                    } else {
                                        practiceFeedback = "حاول مجددًا: ${activePractice.hintArabic}"
                                    }
                                }
                            )
                            practiceFeedback?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                lesson.practicePositions.forEachIndexed { idx, _ ->
                                    FilterChip(
                                        selected = practiceIdx == idx,
                                        onClick = {
                                            practiceIdx = idx
                                            practiceFeedback = null
                                            practiceBoard = ChessBoard.fromFen(lesson.practicePositions[idx].fen) ?: ChessBoard.initial()
                                        },
                                        label = { Text("تدريب ${idx + 1}") }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PatternRecognitionScreen(
    patternStats: List<PatternDrillStatEntity>,
    repository: ChessRepository,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val drills = AdvancedCurriculum.patternDrills
    val options = remember { listOf("شوكة", "ربط", "سيخ", "كش مكشوف", "مات في نقلتين") }
    var idx by remember { mutableIntStateOf(0) }
    var countdown by remember { mutableIntStateOf(3) }
    var hidden by remember { mutableStateOf(false) }
    var answered by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var revealStartMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val current = drills[idx % drills.size]
    val board = remember(current.id) { ChessBoard.fromFen(current.fen) ?: ChessBoard.initial() }

    LaunchedEffect(current.id) {
        countdown = 3
        hidden = false
        answered = false
        feedback = null
        while (countdown > 0) {
            delay(1000L)
            countdown -= 1
        }
        hidden = true
        revealStartMs = System.currentTimeMillis()
    }

    val totalCorrect = patternStats.count { it.correct }
    val avgReactionSec = if (patternStats.isNotEmpty()) {
        patternStats.map { it.reactionTimeMs }.average() / 1000.0
    } else 0.0

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.FlashOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("التعرّف السريع على الأنماط", style = MaterialTheme.typography.headlineSmall)
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Text(
                    text = "الإحصاءات: $totalCorrect/${patternStats.size} صحيح • متوسط زمن الاستجابة: ${ArabicFormatters.formatDecimal1(avgReactionSec)} ثانية",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (!hidden) "احفظ الموقف خلال: $countdown ثوانٍ!" else "ما النمط التكتيكي في الموقف الذي رأيته؟",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    ChessBoardView(
                        board = board,
                        interactive = false,
                        hideAllPieces = hidden && !answered,
                        showCoordinates = showCoordinates,
                        palette = boardPalette,
                        pieceStyle = pieceStyle
                    )
                    if (hidden) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            options.forEach { opt ->
                                Button(
                                    onClick = {
                                        if (answered) return@Button
                                        answered = true
                                        val isRight = opt == current.patternArabic
                                        val elapsed = (System.currentTimeMillis() - revealStartMs).coerceAtLeast(100L)
                                        feedback = if (isRight) {
                                            "صحيح (${current.patternArabic}) خلال ${ArabicFormatters.formatDecimal1(elapsed / 1000.0)}ث! ${current.hintArabic}"
                                        } else {
                                            "النمط الصحيح هو: ${current.patternArabic} — ${current.hintArabic}"
                                        }
                                        scope.launch {
                                            repository.recordPatternDrill(current.patternArabic, isRight, elapsed)
                                        }
                                    },
                                    enabled = !answered
                                ) {
                                    Text(opt)
                                }
                            }
                        }
                    }
                    feedback?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                    if (answered) {
                        OutlinedButton(onClick = { idx += 1 }, modifier = Modifier.fillMaxWidth()) {
                            Text("الموقف التالي")
                        }
                    }
                }
            }
        }
    }
}
