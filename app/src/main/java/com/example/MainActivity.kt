package com.example

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.Badge
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.firebase.FirebaseSyncRepository
import com.example.data.firebase.GeminiCoachService
import com.example.data.firebase.MultiplayerRoomsRepository
import com.example.data.firebase.UiState
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.configureAppCheck
import com.example.data.local.AppDatabase
import com.example.data.local.SettingsRepository
import com.example.data.local.StorageRegistry
import com.example.data.remote.ChessApiService
import com.example.data.repository.ChessRepository
import com.example.data.system.ArabicTtsManager
import com.example.data.system.ChessSoundPlayer
import com.example.data.system.ConnectivityObserver
import com.example.data.system.ReviewNotificationHelper
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AnalysisScreen
import com.example.ui.screens.GameReviewScreen
import com.example.ui.screens.HelpScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OpeningsScreen
import com.example.ui.screens.PuzzlesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TrainingScreen
import com.example.ui.screens.advanced.AchievementsScreen
import com.example.ui.screens.advanced.AdvancedStatsScreen
import com.example.ui.screens.advanced.AiCoachChatScreen
import com.example.ui.screens.advanced.AnnotatedMastersScreen
import com.example.ui.screens.advanced.BackupRestoreScreen
import com.example.ui.screens.advanced.BulkPgnImportScreen
import com.example.ui.screens.advanced.CalculationTrainingScreen
import com.example.ui.screens.advanced.ChessClockScreen
import com.example.ui.screens.advanced.CustomPositionEditorScreen
import com.example.ui.screens.advanced.DailyTrainingPlanScreen
import com.example.ui.screens.advanced.GuessTheMoveScreen
import com.example.ui.screens.advanced.MiddlegameLessonsScreen
import com.example.ui.screens.advanced.MultiEngineComparisonScreen
import com.example.ui.screens.advanced.OpeningTrapsScreen
import com.example.ui.screens.advanced.PatternRecognitionScreen
import com.example.ui.screens.advanced.RepertoireBuilderScreen
import com.example.ui.screens.advanced.SpacedRepetitionScreen
import com.example.ui.screens.advanced.TeachingScenariosScreen
import com.example.ui.screens.advanced.UnifiedSyncScreen
import com.example.ui.screens.advanced.WatchMasterGamesScreen
import com.example.ui.screens.competitive.BeginnerAndMastersHubScreen
import com.example.ui.screens.competitive.GeminiCoachAndPlanScreen
import com.example.ui.screens.competitive.MultiplayerRoomsScreen
import com.example.ui.screens.competitive.MyStatsAndMistakePuzzlesScreen
import com.example.ui.screens.pro.CoachPsychologyAndDigestScreen
import com.example.ui.screens.pro.EcoEncyclopediaScreen
import com.example.ui.screens.pro.EcosystemAndLanguageScreen
import com.example.ui.screens.pro.SupportScreen
import com.example.ui.screens.pro.VariantsPlayScreen
import com.example.ui.theme.AppI18n
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.ChessSchoolTheme
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.viewmodel.AnalysisViewModel
import com.example.ui.viewmodel.AppViewModelFactory
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.OpeningsTabMode
import com.example.ui.viewmodel.OpeningsViewModel
import com.example.ui.viewmodel.PuzzlesViewModel
import com.example.ui.viewmodel.TrainingSubTab
import com.example.ui.viewmodel.TrainingViewModel
import com.example.ui.viewmodel.VisionViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class AppDestination(
    val arabicTitle: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isBottomTab: Boolean,
    val i18nKey: String? = null
) {
    HOME("الرئيسية", Icons.Filled.Home, Icons.Outlined.Home, true, "tab_home"),
    ANALYSIS("التحليل", Icons.Filled.Analytics, Icons.Outlined.Analytics, true, "tab_analysis"),
    OPENINGS("الافتتاحيات", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, true, "tab_openings"),
    TRAINING("التدريب", Icons.Filled.SmartToy, Icons.Outlined.SmartToy, true, "tab_training"),
    PUZZLES("الألغاز", Icons.Filled.Extension, Icons.Outlined.Extension, true, "tab_puzzles"),

    // Core Drawer
    GAME_REVIEW("مراجعة المباراة", Icons.Filled.Assessment, Icons.Filled.Assessment, false),
    STATS("الإحصاءات", Icons.Filled.BarChart, Icons.Filled.BarChart, false),
    SETTINGS("الإعدادات", Icons.Filled.Settings, Icons.Filled.Settings, false, "nav_settings"),
    HELP("المساعدة", Icons.AutoMirrored.Filled.HelpOutline, Icons.AutoMirrored.Filled.HelpOutline, false),
    ABOUT("حول التطبيق", Icons.Filled.Info, Icons.Filled.Info, false),

    // Competition & Advanced Training (Prompt 5/6)
    ROOMS_HUB("الغرف", Icons.Filled.Groups, Icons.Filled.Groups, false, "nav_rooms"),
    LESSONS_HUB("الدروس", Icons.Filled.School, Icons.Filled.School, false, "nav_lessons"),
    CHAT_COACH("Chat Coach", Icons.Filled.Psychology, Icons.Filled.Psychology, false, "nav_chat_coach"),
    MY_STATS("إحصاءاتي", Icons.Filled.QueryStats, Icons.Filled.QueryStats, false, "nav_my_stats"),

    // Advanced Features (100% Free)
    VARIANTS_PLAY("التنويعات (960+)", Icons.Filled.Casino, Icons.Filled.Casino, false, "nav_variants"),
    ECO_ENCYCLOPEDIA("موسوعة ECO", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Filled.MenuBook, false, "nav_eco"),
    PSYCH_DIGEST("النفسي والتقرير", Icons.Filled.Summarize, Icons.Filled.Summarize, false, "nav_psych_report"),
    ECOSYSTEM_LANG("اللغة والأوفلاين", Icons.Filled.Language, Icons.Filled.Language, false, "nav_ecosystem_lang"),
    SUPPORT("ادعمنا", Icons.Filled.Coffee, Icons.Filled.Coffee, false, "nav_support"),

    // Group A: التحليل والمحركات
    MULTI_ENGINE("مقارنة المحركات", Icons.AutoMirrored.Filled.CompareArrows, Icons.AutoMirrored.Filled.CompareArrows, false),
    CALCULATION("تدريب الحساب", Icons.Filled.Psychology, Icons.Filled.Psychology, false),
    ADV_STATS("الإحصاءات المتقدمة", Icons.Filled.QueryStats, Icons.Filled.QueryStats, false),

    // Group B: التدريب والتعلم
    REPERTOIRE("Repertoire شخصي", Icons.Filled.Bookmark, Icons.Filled.Bookmark, false, "nav_repertoire"),
    SPACED_REP("مراجعة اليوم", Icons.Filled.Today, Icons.Filled.Today, false),
    DAILY_PLAN("خطة التدريب اليومية", Icons.Filled.AutoAwesome, Icons.Filled.AutoAwesome, false),
    GUESS_MOVE("خمّن النقلة", Icons.Filled.Psychology, Icons.Filled.Psychology, false),
    MASTERS_LIB("مباريات الأساتذة", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Filled.MenuBook, false),
    TRAPS("مصائد الافتتاحيات", Icons.Filled.Shield, Icons.Filled.Shield, false),
    MIDDLEGAME("دروس وسط المباراة", Icons.Filled.School, Icons.Filled.School, false),
    PATTERN_DRILLS("التعرّف على الأنماط", Icons.Filled.FlashOn, Icons.Filled.FlashOn, false),

    // Group C: البيانات والاستيراد
    UNIFIED_SYNC("المزامنة الموحدة", Icons.Filled.Sync, Icons.Filled.Sync, false),
    POS_EDITOR("محرر المواقف", Icons.Filled.Edit, Icons.Filled.Edit, false),
    BULK_PGN("استيراد PGN جماعي", Icons.Filled.FolderZip, Icons.Filled.FolderZip, false),
    BACKUP_RESTORE("النسخ الاحتياطي والاستعادة", Icons.Filled.Backup, Icons.Filled.Backup, false),

    // Group D: الواجهة والإتاحة
    ACHIEVEMENTS("الإنجازات والسلاسل", Icons.Filled.EmojiEvents, Icons.Filled.EmojiEvents, false),
    CHESS_CLOCK("الساعة وإدارة الوقت", Icons.Filled.Timer, Icons.Filled.Timer, false),

    // Group E: الذكاء الاصطناعي
    AI_COACH("المدرب الذكي التفاعلي", Icons.Filled.Psychology, Icons.Filled.Psychology, false),
    TEACHING_SCENARIOS("سيناريوهات تعليمية", Icons.Filled.School, Icons.Filled.School, false),

    // Group F: المجتمع والمشاهدة
    WATCH_MASTER("مباريات الأساتذة المباشرة", Icons.Filled.LiveTv, Icons.Filled.LiveTv, false);

    fun displayTitle(lang: AppLanguage): String = i18nKey?.let { AppI18n.t(lang, it) } ?: arabicTitle
}

private data class DrawerSubSection(
    val headerArabic: String,
    val destinations: List<AppDestination>
)

class MainActivity : ComponentActivity() {
    private val deepLinkAnalysisIdState = mutableStateOf<Long?>(null)
    private val deepLinkRoomIdState = mutableStateOf<String?>(null)
    private val deepLinkSupportState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        applyArabicLocale()
        enableEdgeToEdge()
        deepLinkAnalysisIdState.value = parseAnalysisDeepLink(intent?.data)
        deepLinkRoomIdState.value = parseRoomDeepLink(intent?.data)
        deepLinkSupportState.value = isSupportDeepLink(intent?.data)

        StorageRegistry.init(applicationContext)
        val db = AppDatabase.getInstance(applicationContext)
        val settingsRepo = SettingsRepository(applicationContext)
        val repository = ChessRepository(db, ChessApiService(), settingsRepo)
        val factory = AppViewModelFactory(repository)

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ChessSchoolApp(
                    factory = factory,
                    deepLinkAnalysisId = deepLinkAnalysisIdState.value,
                    onConsumeDeepLink = { deepLinkAnalysisIdState.value = null },
                    deepLinkRoomId = deepLinkRoomIdState.value,
                    onConsumeRoomDeepLink = { deepLinkRoomIdState.value = null },
                    deepLinkSupport = deepLinkSupportState.value,
                    onConsumeSupportDeepLink = { deepLinkSupportState.value = false }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        parseAnalysisDeepLink(intent.data)?.let { id ->
            deepLinkAnalysisIdState.value = id
        }
        parseRoomDeepLink(intent.data)?.let { roomId ->
            deepLinkRoomIdState.value = roomId
        }
        if (isSupportDeepLink(intent.data)) {
            deepLinkSupportState.value = true
        }
    }

    private fun parseAnalysisDeepLink(uri: Uri?): Long? {
        if (uri == null) return null
        val isChessSchoolLink = (uri.scheme == "chessschool" && uri.host == "analysis") ||
            (uri.scheme == "https" && uri.host == "chess-school.app" && uri.path?.startsWith("/analysis") == true)
        if (!isChessSchoolLink) return null
        return uri.lastPathSegment?.toLongOrNull()
    }

    private fun parseRoomDeepLink(uri: Uri?): String? {
        if (uri == null) return null
        val isRoomLink = (uri.scheme == "chessschool" && uri.host == "room") ||
            (uri.scheme == "https" && uri.host == "chess-school.app" && uri.path?.startsWith("/room") == true)
        if (!isRoomLink) return null
        return uri.lastPathSegment?.takeIf { it.isNotBlank() }
    }

    private fun isSupportDeepLink(uri: Uri?): Boolean {
        if (uri == null) return false
        return (uri.scheme == "chessschool" && uri.host == "support") ||
            (uri.scheme == "https" && uri.host == "chess-school.app" && uri.path?.startsWith("/support") == true)
    }

    @Suppress("DEPRECATION")
    private fun applyArabicLocale() {
        val locale = Locale("ar", "SA")
        Locale.setDefault(locale)
        val config = Configuration(resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChessSchoolApp(
    factory: AppViewModelFactory,
    deepLinkAnalysisId: Long? = null,
    onConsumeDeepLink: () -> Unit = {},
    deepLinkRoomId: String? = null,
    onConsumeRoomDeepLink: () -> Unit = {},
    deepLinkSupport: Boolean = false,
    onConsumeSupportDeepLink: () -> Unit = {}
) {
    val context = LocalContext.current
    val mainViewModel: MainViewModel = viewModel(factory = factory)
    val analysisViewModel: AnalysisViewModel = viewModel(factory = factory)
    val openingsViewModel: OpeningsViewModel = viewModel(factory = factory)
    val trainingViewModel: TrainingViewModel = viewModel(factory = factory)
    val visionViewModel: VisionViewModel = viewModel(factory = factory)
    val puzzlesViewModel: PuzzlesViewModel = viewModel(factory = factory)

    val connectivityObserver = remember(context) { ConnectivityObserver(context) }
    val ttsManager = remember(context) { ArabicTtsManager(context) }
    val roomsRepo = remember(context) { MultiplayerRoomsRepository(context) }
    val syncRepo = remember(context) { FirebaseSyncRepository(context) }
    val geminiCoachService = remember { GeminiCoachService() }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val firebaseAuthOrNull = remember { runCatching { Firebase.auth }.getOrNull() }
    var currentUser by remember { mutableStateOf(firebaseAuthOrNull?.currentUser) }
    DisposableEffect(firebaseAuthOrNull) {
        val auth = firebaseAuthOrNull
        if (auth == null) {
            onDispose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { fa ->
                currentUser = fa.currentUser
            }
            auth.addAuthStateListener(listener)
            onDispose { auth.removeAuthStateListener(listener) }
        }
    }

    DisposableEffect(connectivityObserver, ttsManager) {
        onDispose {
            connectivityObserver.unregister()
            ttsManager.shutdown()
        }
    }
    val isOffline by connectivityObserver.isOffline.collectAsStateWithLifecycle()
    val arabicTtsAvailable by ttsManager.arabicVoiceAvailable.collectAsStateWithLifecycle()
    val ttsStatusMessage by ttsManager.statusMessage.collectAsStateWithLifecycle()

    val settings by mainViewModel.settings.collectAsStateWithLifecycle()
    val savedGames by mainViewModel.savedGames.collectAsStateWithLifecycle()
    val lastAnalyzedGame by mainViewModel.lastAnalyzedGame.collectAsStateWithLifecycle()
    val openingMastery by mainViewModel.openingMastery.collectAsStateWithLifecycle()
    val puzzleAttempts by mainViewModel.puzzleAttempts.collectAsStateWithLifecycle()
    val weeklySolved by mainViewModel.weeklySolvedCount.collectAsStateWithLifecycle()
    val totalSolved by mainViewModel.totalSolvedCount.collectAsStateWithLifecycle()
    val repertoires by mainViewModel.repertoires.collectAsStateWithLifecycle()
    val spacedRepItems by mainViewModel.spacedRepetitionItems.collectAsStateWithLifecycle()
    val customPositions by mainViewModel.customPositions.collectAsStateWithLifecycle()
    val guessScores by mainViewModel.guessScores.collectAsStateWithLifecycle()
    val patternStats by mainViewModel.patternStats.collectAsStateWithLifecycle()
    val clockStats by mainViewModel.clockStats.collectAsStateWithLifecycle()

    val analysisState by analysisViewModel.uiState.collectAsStateWithLifecycle()
    val recentFiveReviews by analysisViewModel.recentFiveReviews.collectAsStateWithLifecycle()
    val allReviews by analysisViewModel.allReviews.collectAsStateWithLifecycle()
    val openingsState by openingsViewModel.uiState.collectAsStateWithLifecycle()
    val trainingState by trainingViewModel.uiState.collectAsStateWithLifecycle()
    val endgameProgress by trainingViewModel.endgameProgress.collectAsStateWithLifecycle()
    val lessonProgress by trainingViewModel.lessonProgress.collectAsStateWithLifecycle()
    val visionProgress by visionViewModel.visionProgress.collectAsStateWithLifecycle()
    val puzzlesState by puzzlesViewModel.uiState.collectAsStateWithLifecycle()

    val dueReviewCount = remember(spacedRepItems) {
        val now = System.currentTimeMillis()
        spacedRepItems.count { it.nextReviewEpochMs <= now }
    }
    val todayPrefix = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) + ":" }
    val dailyPlanCompletedCount = remember(settings.dailyPlanCompletedCsv, todayPrefix) {
        if (settings.dailyPlanCompletedCsv.startsWith(todayPrefix)) {
            settings.dailyPlanCompletedCsv.removePrefix(todayPrefix).split(',').count { it.isNotBlank() }
        } else 0
    }

    LaunchedEffect(trainingState.moveHistory.size) {
        val lastMove = trainingState.moveHistory.lastOrNull() ?: return@LaunchedEffect
        val boardBefore = trainingState.boardHistory.getOrNull(trainingState.boardHistory.size - 2) ?: return@LaunchedEffect
        val after = trainingState.boardHistory.lastOrNull()
        val isCheck = after?.isInCheck() == true
        val isMate = isCheck && after.generateLegalMoves().isEmpty()
        ChessSoundPlayer.playMoveSound(
            enabled = settings.soundEnabled,
            isCapture = lastMove.isCapture,
            isCheck = isCheck,
            isCheckmate = isMate
        )
        if (settings.ttsEnabled) {
            ttsManager.announceMove(boardBefore, lastMove)
        }
    }

    LaunchedEffect(puzzlesState.activePuzzle.id, puzzlesState.stepIndex) {
        if (puzzlesState.stepIndex > 0) {
            val isCheck = puzzlesState.board.isInCheck()
            val isMate = isCheck && puzzlesState.board.generateLegalMoves().isEmpty()
            ChessSoundPlayer.playMoveSound(
                enabled = settings.soundEnabled,
                isCapture = false,
                isCheck = isCheck,
                isCheckmate = isMate
            )
        }
    }

    LaunchedEffect(openingsState.selectedOpening?.id, openingsState.trainerStepIndex) {
        if (openingsState.trainerStepIndex > 0) {
            val move = openingsState.trainerLastMove
            val isCheck = openingsState.trainerBoard.isInCheck()
            val isMate = isCheck && openingsState.trainerBoard.generateLegalMoves().isEmpty()
            ChessSoundPlayer.playMoveSound(
                enabled = settings.soundEnabled,
                isCapture = move?.isCapture == true,
                isCheck = isCheck,
                isCheckmate = isMate
            )
        }
    }

    LaunchedEffect(analysisState.activeGameItem, analysisState.currentPly) {
        if (analysisState.currentPly > 0) {
            val move = analysisState.rawMoves.getOrNull(analysisState.currentPly - 1)?.first
            val board = analysisState.boardsTimeline.getOrNull(analysisState.currentPly)
            val isCheck = board?.isInCheck() == true
            val isMate = isCheck && board.generateLegalMoves().isEmpty()
            ChessSoundPlayer.playMoveSound(
                enabled = settings.soundEnabled,
                isCapture = move?.isCapture == true,
                isCheck = isCheck,
                isCheckmate = isMate
            )
        }
    }

    var currentDestination by remember { mutableStateOf(AppDestination.HOME) }
    var isFocusMode by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(firebaseAuthOrNull) {
        val auth = firebaseAuthOrNull ?: return@LaunchedEffect
        if (auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    LaunchedEffect(deepLinkAnalysisId) {
        if (deepLinkAnalysisId != null) {
            analysisViewModel.loadGameById(deepLinkAnalysisId)
            currentDestination = AppDestination.ANALYSIS
            onConsumeDeepLink()
        }
    }

    LaunchedEffect(deepLinkRoomId) {
        if (!deepLinkRoomId.isNullOrBlank()) {
            currentDestination = AppDestination.ROOMS_HUB
        }
    }

    LaunchedEffect(deepLinkSupport) {
        if (deepLinkSupport) {
            currentDestination = AppDestination.SUPPORT
            onConsumeSupportDeepLink()
        }
    }

    val notifiedCorrespondenceTurns = remember { mutableSetOf<String>() }
    LaunchedEffect(currentUser?.uid) {
        val uid = currentUser?.uid ?: return@LaunchedEffect
        var isInitialSnapshot = true
        roomsRepo.observeMyRooms(uid).collect { state ->
            if (state is UiState.Success) {
                state.data
                    .filter { it.roomType == "CORRESPONDENCE" && it.status == "ACTIVE" }
                    .forEach { rm ->
                        val myColor = if (rm.hostUid == uid) rm.hostColor else if (rm.hostColor == "WHITE") "BLACK" else "WHITE"
                        val key = "${rm.id}_${rm.movesUci.size}"
                        if (rm.turnColor == myColor && rm.lastMoveByUid != uid && !isInitialSnapshot && notifiedCorrespondenceTurns.add(key)) {
                            val opponent = if (rm.hostUid == uid) rm.guestName.ifBlank { "صديقك" } else rm.hostName
                            ReviewNotificationHelper.showCorrespondenceTurnNotification(
                                context = context,
                                roomTitle = rm.titleArabic,
                                opponentName = opponent
                            )
                        } else if (isInitialSnapshot) {
                            notifiedCorrespondenceTurns.add(key)
                        }
                    }
                isInitialSnapshot = false
            }
        }
    }

    val favoritePuzzleIds = remember(settings.favoritePuzzlesCsv) {
        settings.favoritePuzzlesCsv.split(',').filter { it.isNotBlank() }.toSet()
    }
    val unlockedAchievementsCount = remember(settings.unlockedAchievementsCsv) {
        settings.unlockedAchievementsCsv.split(',').count { it.isNotBlank() }
    }
    val canToggleFocusHere = currentDestination in setOf(
        AppDestination.ANALYSIS,
        AppDestination.PUZZLES,
        AppDestination.TRAINING,
        AppDestination.OPENINGS
    )

    val advancedSuiteDestinations = remember {
        listOf(
            AppDestination.VARIANTS_PLAY,
            AppDestination.ECO_ENCYCLOPEDIA,
            AppDestination.PSYCH_DIGEST,
            AppDestination.ECOSYSTEM_LANG
        )
    }

    val competitiveHubDestinations = remember {
        listOf(
            AppDestination.ROOMS_HUB,
            AppDestination.REPERTOIRE,
            AppDestination.LESSONS_HUB,
            AppDestination.CHAT_COACH,
            AppDestination.MY_STATS
        )
    }

    val advancedSections = remember {
        listOf(
            DrawerSubSection(
                "التحليل والمحركات",
                listOf(AppDestination.MULTI_ENGINE, AppDestination.CALCULATION, AppDestination.ADV_STATS)
            ),
            DrawerSubSection(
                "التدريب والتعلم",
                listOf(
                    AppDestination.SPACED_REP,
                    AppDestination.DAILY_PLAN,
                    AppDestination.GUESS_MOVE,
                    AppDestination.MASTERS_LIB,
                    AppDestination.TRAPS,
                    AppDestination.MIDDLEGAME,
                    AppDestination.PATTERN_DRILLS
                )
            ),
            DrawerSubSection(
                "البيانات والاستيراد",
                listOf(AppDestination.UNIFIED_SYNC, AppDestination.POS_EDITOR, AppDestination.BULK_PGN, AppDestination.BACKUP_RESTORE)
            ),
            DrawerSubSection(
                "الواجهة والإتاحة",
                listOf(AppDestination.ACHIEVEMENTS, AppDestination.CHESS_CLOCK)
            ),
            DrawerSubSection(
                "الذكاء الاصطناعي",
                listOf(AppDestination.AI_COACH, AppDestination.TEACHING_SCENARIOS)
            ),
            DrawerSubSection(
                "المجتمع والمشاهدة",
                listOf(AppDestination.WATCH_MASTER)
            )
        )
    }

    if (isFocusMode) {
        BackHandler { isFocusMode = false }
    } else if (currentDestination != AppDestination.HOME) {
        BackHandler {
            currentDestination = if (currentDestination == AppDestination.GAME_REVIEW) {
                AppDestination.ANALYSIS
            } else {
                AppDestination.HOME
            }
        }
    }

    val effectiveLang = remember(settings.appLanguage) {
        AppI18n.resolveEffectiveLanguage(settings.appLanguage)
    }
    val appLayoutDirection = remember(settings.appLanguage) {
        AppI18n.layoutDirectionFor(settings.appLanguage)
    }

    CompositionLocalProvider(
        LocalAppLanguage provides effectiveLang,
        LocalLayoutDirection provides appLayoutDirection
    ) {
        ChessSchoolTheme(
            themeMode = settings.themeMode,
            highContrastMode = settings.highContrastMode,
            fontScaleLevel = settings.fontScaleLevel
        ) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = AppI18n.t(effectiveLang, "app_title"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                        Text(
                            text = AppI18n.t(effectiveLang, "app_subtitle"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                        )
                        Text(
                            text = currentUser?.let { "متصل: ${it.displayName ?: it.email ?: "حساب Google"}" }
                                ?: "وضع الضيف المحلي (التقدم محفوظ على الجهاز)",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (currentUser != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = AppI18n.t(effectiveLang, "advanced_section_header"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                        advancedSuiteDestinations.forEach { dest ->
                            val title = dest.displayTitle(effectiveLang)
                            NavigationDrawerItem(
                                label = { Text(title) },
                                selected = currentDestination == dest,
                                onClick = {
                                    currentDestination = dest
                                    scope.launch { drawerState.close() }
                                },
                                icon = { Icon(dest.selectedIcon, contentDescription = title) },
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 1.dp)
                                    .testTag("drawer_item_${dest.name.lowercase()}")
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = AppI18n.t(effectiveLang, "comp_section_header"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                        competitiveHubDestinations.forEach { dest ->
                            val title = dest.displayTitle(effectiveLang)
                            NavigationDrawerItem(
                                label = { Text(title) },
                                selected = currentDestination == dest,
                                onClick = {
                                    currentDestination = dest
                                    scope.launch { drawerState.close() }
                                },
                                icon = { Icon(dest.selectedIcon, contentDescription = title) },
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 1.dp)
                                    .testTag("drawer_item_${dest.name.lowercase()}")
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(6.dp))
                        listOf(
                            AppDestination.GAME_REVIEW,
                            AppDestination.STATS,
                            AppDestination.SETTINGS,
                            AppDestination.HELP,
                            AppDestination.ABOUT
                        ).forEach { dest ->
                            val title = dest.displayTitle(effectiveLang)
                            NavigationDrawerItem(
                                label = { Text(title) },
                                selected = currentDestination == dest,
                                onClick = {
                                    currentDestination = dest
                                    scope.launch { drawerState.close() }
                                },
                                icon = { Icon(dest.selectedIcon, contentDescription = title) },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                            )
                        }

                    if (settings.experimentalFeaturesEnabled) {
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider()
                        Text(
                            text = "متقدم",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        )

                        advancedSections.forEach { sec ->
                            Text(
                                text = sec.headerArabic,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                            )
                            sec.destinations.forEach { dest ->
                                NavigationDrawerItem(
                                    label = { Text(dest.arabicTitle) },
                                    selected = currentDestination == dest,
                                    badge = if (dest == AppDestination.SPACED_REP && dueReviewCount > 0) {
                                        { Badge { Text("$dueReviewCount") } }
                                    } else null,
                                    onClick = {
                                        currentDestination = dest
                                        scope.launch { drawerState.close() }
                                    },
                                    icon = { Icon(dest.selectedIcon, contentDescription = dest.arabicTitle) },
                                    modifier = Modifier
                                        .padding(horizontal = 12.dp, vertical = 1.dp)
                                        .testTag("drawer_item_${dest.name.lowercase()}")
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider()
                    NavigationDrawerItem(
                        label = { Text(AppI18n.t(effectiveLang, "footer_support_link")) },
                        selected = currentDestination == AppDestination.SUPPORT,
                        onClick = {
                            currentDestination = AppDestination.SUPPORT
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.Coffee, contentDescription = AppI18n.t(effectiveLang, "nav_support")) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag("drawer_item_support")
                    )
                    Spacer(Modifier.height(20.dp))
                }
            }
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    if (!isFocusMode) {
                        TopAppBar(
                            title = {
                                Text(
                                    text = if (currentDestination == AppDestination.HOME) AppI18n.t(effectiveLang, "app_title")
                                    else currentDestination.displayTitle(effectiveLang),
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("drawer_menu_button")
                                ) {
                                    Icon(Icons.Default.Menu, contentDescription = "فتح القائمة")
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { mainViewModel.setSoundEnabled(!settings.soundEnabled) },
                                    modifier = Modifier.testTag("topbar_mute_button")
                                ) {
                                    Icon(
                                        imageVector = if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                        contentDescription = if (settings.soundEnabled) "كتم الصوت" else "تفعيل الصوت"
                                    )
                                }
                                if (canToggleFocusHere) {
                                    IconButton(
                                        onClick = { isFocusMode = true },
                                        modifier = Modifier.testTag("topbar_focus_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Fullscreen,
                                            contentDescription = "وضع التركيز"
                                        )
                                    }
                                }
                            }
                        )
                    }
                },
                bottomBar = {
                    if (!isFocusMode) {
                        NavigationBar {
                            AppDestination.entries.filter { it.isBottomTab }.forEach { dest ->
                                val selected = currentDestination == dest
                                val tabTitle = dest.displayTitle(effectiveLang)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentDestination = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = tabTitle
                                        )
                                    },
                                    label = { Text(tabTitle, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_tab_${dest.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isOffline && !isFocusMode) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth().testTag("offline_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.WifiOff, contentDescription = "وضع عدم الاتصال", modifier = Modifier.size(16.dp))
                                Text(
                                    text = AppI18n.t(effectiveLang, "offline_banner"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (currentDestination) {
                            AppDestination.HOME -> HomeScreen(
                                weeklySolved = weeklySolved,
                                dailyStreak = settings.dailyStreak,
                                dueReviewCount = dueReviewCount,
                                dailyPlanCompleted = dailyPlanCompletedCount,
                                dailyPlanTotal = 4,
                                dailyPuzzle = puzzlesViewModel.deterministicDailyPuzzle(),
                                lastAnalyzedGame = lastAnalyzedGame,
                                onNavigateToAnalysis = { currentDestination = AppDestination.ANALYSIS },
                                onOpenSavedGame = { saved ->
                                    analysisViewModel.loadSavedGame(saved)
                                    currentDestination = AppDestination.ANALYSIS
                                },
                                onNavigateToPuzzles = {
                                    puzzlesViewModel.loadDailyPuzzle()
                                    currentDestination = AppDestination.PUZZLES
                                },
                                onNavigateToEngine = {
                                    trainingViewModel.selectSubTab(TrainingSubTab.PLAY_ENGINE)
                                    currentDestination = AppDestination.TRAINING
                                },
                                onNavigateToOpeningsTrainer = {
                                    openingsViewModel.setMode(OpeningsTabMode.TRAINER)
                                    currentDestination = AppDestination.OPENINGS
                                },
                                onNavigateToEndgames = {
                                    trainingViewModel.selectSubTab(TrainingSubTab.ENDGAMES)
                                    currentDestination = AppDestination.TRAINING
                                },
                                onNavigateToTacticsLessons = {
                                    trainingViewModel.selectSubTab(TrainingSubTab.LESSONS)
                                    currentDestination = AppDestination.TRAINING
                                },
                                onNavigateToVision = {
                                    trainingViewModel.selectSubTab(TrainingSubTab.VISION)
                                    currentDestination = AppDestination.TRAINING
                                },
                                onNavigateToDailyPlan = { currentDestination = AppDestination.DAILY_PLAN },
                                onNavigateToSpacedRepetition = { currentDestination = AppDestination.SPACED_REP },
                                unlockedAchievementsCount = unlockedAchievementsCount,
                                totalAchievementsCount = 20,
                                onNavigateToAchievements = { currentDestination = AppDestination.ACHIEVEMENTS },
                                onNavigateToSupport = { currentDestination = AppDestination.SUPPORT }
                            )

                            AppDestination.ANALYSIS -> AnalysisScreen(
                                state = analysisState,
                                viewModel = analysisViewModel,
                                boardPalette = settings.boardPalette,
                                showCoordinates = settings.showCoordinates,
                                pieceStyle = settings.pieceStyle,
                                showLegalMoveDots = settings.showLegalMoveDots,
                                highlightLastMove = settings.highlightLastMove,
                                isOffline = isOffline,
                                focusMode = isFocusMode,
                                onToggleFocusMode = { isFocusMode = !isFocusMode },
                                onSelectBoardPalette = mainViewModel::setBoardPalette,
                                onOpenGameReview = {
                                    analysisViewModel.generateAndSaveCoachReview {
                                        currentDestination = AppDestination.GAME_REVIEW
                                    }
                                },
                                onNavigateToSettings = {
                                    currentDestination = AppDestination.SETTINGS
                                }
                            )

                            AppDestination.GAME_REVIEW -> GameReviewScreen(
                                activeReview = analysisState.activeCoachReview ?: allReviews.firstOrNull(),
                                recentFiveReviews = recentFiveReviews,
                                allReviews = allReviews,
                                onSelectReview = analysisViewModel::selectSavedReview,
                                onDeleteReview = analysisViewModel::deleteSavedReview,
                                onBackToAnalysis = { currentDestination = AppDestination.ANALYSIS }
                            )

                            AppDestination.OPENINGS -> OpeningsScreen(
                                state = openingsState,
                                viewModel = openingsViewModel,
                                boardPalette = settings.boardPalette,
                                showCoordinates = settings.showCoordinates,
                                pieceStyle = settings.pieceStyle,
                                showLegalMoveDots = settings.showLegalMoveDots,
                                highlightLastMove = settings.highlightLastMove,
                                onAddExplorerLineToRepertoire = {
                                    currentDestination = AppDestination.REPERTOIRE
                                }
                            )

                            AppDestination.TRAINING -> TrainingScreen(
                                state = trainingState,
                                viewModel = trainingViewModel,
                                visionViewModel = visionViewModel,
                                boardPalette = settings.boardPalette,
                                showCoordinates = settings.showCoordinates,
                                pieceStyle = settings.pieceStyle,
                                showLegalMoveDots = settings.showLegalMoveDots,
                                highlightLastMove = settings.highlightLastMove
                            )

                            AppDestination.PUZZLES -> PuzzlesScreen(
                                state = puzzlesState,
                                viewModel = puzzlesViewModel,
                                boardPalette = settings.boardPalette,
                                showCoordinates = settings.showCoordinates,
                                pieceStyle = settings.pieceStyle,
                                showLegalMoveDots = settings.showLegalMoveDots,
                                highlightLastMove = settings.highlightLastMove,
                                favoritePuzzleIds = favoritePuzzleIds,
                                onToggleFavorite = mainViewModel::toggleFavoritePuzzle,
                                dailyStreak = settings.dailyStreak
                            )

                            AppDestination.STATS -> StatsScreen(
                                savedGames = savedGames,
                                openingMastery = openingMastery,
                                savedReviews = allReviews,
                                completedEndgamesCount = endgameProgress.count { it.completed },
                                completedLessonsCount = lessonProgress.count { it.completed },
                                totalPuzzlesSolved = totalSolved,
                                weeklyPuzzlesSolved = weeklySolved,
                                onOpenSavedGame = { saved ->
                                    analysisViewModel.loadSavedGame(saved)
                                    currentDestination = AppDestination.ANALYSIS
                                },
                                onOpenReview = { rev ->
                                    analysisViewModel.selectSavedReview(rev)
                                    currentDestination = AppDestination.GAME_REVIEW
                                },
                                onDeleteGame = mainViewModel::deleteSavedGame
                            )

                            AppDestination.SETTINGS -> SettingsScreen(
                                settings = settings,
                                viewModel = mainViewModel,
                                arabicTtsAvailable = arabicTtsAvailable,
                                ttsStatusMessage = ttsStatusMessage
                            )

                            AppDestination.HELP -> HelpScreen()

                            AppDestination.ABOUT -> AboutScreen()

                            // Competition & Advanced Training (Prompt 5/6)
                            AppDestination.ROOMS_HUB -> key(currentUser?.uid ?: "guest") {
                                MultiplayerRoomsScreen(
                                    currentUid = currentUser?.uid,
                                    currentUserDisplayName = currentUser?.displayName,
                                    initialDeepLinkRoomId = deepLinkRoomId,
                                    onConsumeRoomDeepLink = onConsumeRoomDeepLink,
                                    localPuzzleRushBest = settings.puzzleRushBest,
                                    repository = mainViewModel.repository,
                                    roomsRepo = roomsRepo,
                                    syncRepo = syncRepo,
                                    boardPalette = settings.boardPalette,
                                    pieceStyle = settings.pieceStyle,
                                    showCoordinates = settings.showCoordinates,
                                    isOffline = isOffline
                                )
                            }

                            AppDestination.LESSONS_HUB -> BeginnerAndMastersHubScreen(
                                completedBeginnerIdsCsv = settings.beginnerCompletedCsv,
                                onMarkBeginnerCompleted = { lessonId ->
                                    scope.launch {
                                        mainViewModel.repository.settingsRepository.markBeginnerLessonCompleted(lessonId)
                                    }
                                },
                                onPlayFirstFullGameVsEngine = {
                                    trainingViewModel.selectSubTab(TrainingSubTab.PLAY_ENGINE)
                                    currentDestination = AppDestination.TRAINING
                                },
                                onOpenMasterGameInAnalysis = { item ->
                                    analysisViewModel.openGameForAnalysis(item)
                                    currentDestination = AppDestination.ANALYSIS
                                },
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates
                            )

                            AppDestination.CHAT_COACH -> key(currentUser?.uid ?: "guest") {
                                GeminiCoachAndPlanScreen(
                                    currentUid = currentUser?.uid,
                                    currentAnalysisFen = analysisState.boardsTimeline
                                        .getOrElse(analysisState.currentPly) { analysisState.boardsTimeline.first() }
                                        .toFen(),
                                    savedGames = savedGames,
                                    openingMastery = openingMastery,
                                    savedWeeklyPlanJson = settings.savedWeeklyPlanJson,
                                    repository = mainViewModel.repository,
                                    geminiCoachService = geminiCoachService,
                                    syncRepo = syncRepo,
                                    boardPalette = settings.boardPalette,
                                    pieceStyle = settings.pieceStyle,
                                    showCoordinates = settings.showCoordinates,
                                    isOffline = isOffline
                                )
                            }

                            AppDestination.MY_STATS -> key(currentUser?.uid ?: "guest") {
                                MyStatsAndMistakePuzzlesScreen(
                                    currentUid = currentUser?.uid,
                                    currentUserDisplayName = currentUser?.displayName,
                                    currentUserEmail = currentUser?.email,
                                    settings = settings,
                                    savedGames = savedGames,
                                    openingMastery = openingMastery,
                                    repertoires = repertoires,
                                    totalPuzzlesSolved = totalSolved,
                                    completedLessonsCount = lessonProgress.count { it.completed },
                                    repository = mainViewModel.repository,
                                    syncRepo = syncRepo,
                                    boardPalette = settings.boardPalette,
                                    pieceStyle = settings.pieceStyle,
                                    showCoordinates = settings.showCoordinates,
                                    isOffline = isOffline
                                )
                            }

                            // Group A
                            AppDestination.MULTI_ENGINE -> MultiEngineComparisonScreen(
                                repository = mainViewModel.repository,
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates,
                                engineDepth = settings.engineDepth,
                                isOffline = isOffline
                            )

                            AppDestination.CALCULATION -> CalculationTrainingScreen(
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates
                            )

                            AppDestination.ADV_STATS -> AdvancedStatsScreen(
                                repository = mainViewModel.repository,
                                savedGames = savedGames,
                                openingMastery = openingMastery
                            )

                            // Group B
                            AppDestination.REPERTOIRE -> RepertoireBuilderScreen(
                                repertoires = repertoires,
                                repository = mainViewModel.repository,
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates,
                                isOffline = isOffline
                            )

                            AppDestination.SPACED_REP -> SpacedRepetitionScreen(
                                items = spacedRepItems,
                                dailyStreak = settings.dailyStreak,
                                repository = mainViewModel.repository,
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates
                            )

                            AppDestination.DAILY_PLAN -> DailyTrainingPlanScreen(
                                settings = settings,
                                weeklySolved = weeklySolved,
                                onSelectGoal = mainViewModel::setDailyGoalType,
                                onToggleTask = mainViewModel::toggleDailyPlanTask,
                                onLaunchLessons = { currentDestination = AppDestination.MIDDLEGAME },
                                onLaunchPuzzles = { currentDestination = AppDestination.PUZZLES },
                                onLaunchEndgames = {
                                    trainingViewModel.selectSubTab(TrainingSubTab.ENDGAMES)
                                    currentDestination = AppDestination.TRAINING
                                },
                                onLaunchAnalysis = { currentDestination = AppDestination.ANALYSIS }
                            )

                            AppDestination.GUESS_MOVE -> GuessTheMoveScreen(
                                guessScores = guessScores,
                                repository = mainViewModel.repository,
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates
                            )

                            AppDestination.MASTERS_LIB -> AnnotatedMastersScreen(
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates,
                                onOpenInAnalysis = { item ->
                                    analysisViewModel.openGameForAnalysis(item)
                                    currentDestination = AppDestination.ANALYSIS
                                }
                            )

                            AppDestination.TRAPS -> OpeningTrapsScreen(
                                learnedTrapsCsv = settings.learnedTrapsCsv,
                                onToggleLearned = mainViewModel::toggleTrapLearned,
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates
                            )

                            AppDestination.MIDDLEGAME -> MiddlegameLessonsScreen(
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates
                            )

                            AppDestination.PATTERN_DRILLS -> PatternRecognitionScreen(
                                patternStats = patternStats,
                                repository = mainViewModel.repository,
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates
                            )

                            // Group C
                            AppDestination.UNIFIED_SYNC -> UnifiedSyncScreen(
                                repository = mainViewModel.repository,
                                initialChessComUser = settings.lastChessComUser,
                                initialLichessUser = settings.lastLichessUser,
                                onOpenGameInAnalysis = { item ->
                                    analysisViewModel.openGameForAnalysis(item)
                                    currentDestination = AppDestination.ANALYSIS
                                },
                                isOffline = isOffline
                            )

                            AppDestination.POS_EDITOR -> CustomPositionEditorScreen(
                                repository = mainViewModel.repository,
                                savedPositions = customPositions,
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates,
                                onAnalyzeFen = { fen, title ->
                                    analysisViewModel.loadCustomFen(fen, title)
                                    currentDestination = AppDestination.ANALYSIS
                                },
                                onPlayFen = { fen, title ->
                                    trainingViewModel.startFromCustomFen(fen, title)
                                    currentDestination = AppDestination.TRAINING
                                }
                            )

                            AppDestination.BULK_PGN -> BulkPgnImportScreen(
                                repository = mainViewModel.repository
                            )

                            AppDestination.BACKUP_RESTORE -> BackupRestoreScreen(
                                repository = mainViewModel.repository
                            )

                            // Group D
                            AppDestination.ACHIEVEMENTS -> AchievementsScreen(
                                settings = settings,
                                savedGamesCount = savedGames.size,
                                totalPuzzlesSolved = totalSolved,
                                completedEndgamesCount = endgameProgress.count { it.completed },
                                completedLessonsCount = lessonProgress.count { it.completed },
                                repertoiresCount = repertoires.size,
                                guessScoresCount = guessScores.size,
                                patternStatsCount = patternStats.size,
                                clockStatsCount = clockStats.size,
                                visionTotalSessions = visionProgress.sumOf { it.totalSessions },
                                onUnlockAchievements = mainViewModel::unlockAchievements
                            )

                            AppDestination.CHESS_CLOCK -> ChessClockScreen(
                                clockStats = clockStats,
                                repository = mainViewModel.repository,
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates
                            )

                            // Group E
                            AppDestination.AI_COACH -> AiCoachChatScreen(
                                settings = settings,
                                currentAnalysisFen = analysisState.boardsTimeline
                                    .getOrElse(analysisState.currentPly) { analysisState.boardsTimeline.first() }
                                    .toFen(),
                                isOffline = isOffline,
                                repository = mainViewModel.repository,
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates,
                                onNavigateToSettings = { currentDestination = AppDestination.SETTINGS }
                            )

                            AppDestination.TEACHING_SCENARIOS -> TeachingScenariosScreen(
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates
                            )

                            // Advanced Features (100% Free)
                            AppDestination.VARIANTS_PLAY -> VariantsPlayScreen(
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates,
                                maxEngineDepth = settings.engineDepth
                            )

                            AppDestination.ECO_ENCYCLOPEDIA -> EcoEncyclopediaScreen(
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates,
                                onOpenInAnalysis = { item ->
                                    analysisViewModel.openGameForAnalysis(item)
                                    currentDestination = AppDestination.ANALYSIS
                                }
                            )

                            AppDestination.PSYCH_DIGEST -> CoachPsychologyAndDigestScreen(
                                settings = settings,
                                savedGames = savedGames,
                                puzzleAttempts = puzzleAttempts,
                                openingMastery = openingMastery,
                                currentAnalysisFen = analysisState.boardsTimeline
                                    .getOrElse(analysisState.currentPly) { analysisState.boardsTimeline.first() }
                                    .toFen(),
                                repository = mainViewModel.repository,
                                onSaveDigestTargets = mainViewModel::setDigestTargets,
                                isOffline = isOffline
                            )

                            AppDestination.ECOSYSTEM_LANG -> EcosystemAndLanguageScreen(
                                settings = settings,
                                savedGames = savedGames,
                                onSelectLanguage = mainViewModel::setAppLanguage,
                                onTogglePinOfflineGame = mainViewModel::toggleOfflinePinnedGame,
                                onOpenSavedGame = { saved ->
                                    analysisViewModel.loadSavedGame(saved)
                                    currentDestination = AppDestination.ANALYSIS
                                },
                                onOpenSupportPage = { currentDestination = AppDestination.SUPPORT }
                            )

                            AppDestination.SUPPORT -> SupportScreen(
                                onBack = { currentDestination = AppDestination.HOME }
                            )

                            // Group F
                            AppDestination.WATCH_MASTER -> WatchMasterGamesScreen(
                                repository = mainViewModel.repository,
                                isOffline = isOffline,
                                boardPalette = settings.boardPalette,
                                pieceStyle = settings.pieceStyle,
                                showCoordinates = settings.showCoordinates,
                                onAnalyzeGame = { item ->
                                    analysisViewModel.openGameForAnalysis(item)
                                    currentDestination = AppDestination.ANALYSIS
                                }
                            )
                        }
                        if (isFocusMode) {
                            FilledTonalButton(
                                onClick = { isFocusMode = false },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                                    .testTag("exit_focus_mode_pill")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FullscreenExit,
                                    contentDescription = "خروج من وضع التركيز",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.size(6.dp))
                                Text("خروج من التركيز")
                            }
                        }
                    }
                }
            }
        }
        }
    }
}
