package com.example.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.KeyStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import com.example.ui.theme.AppLanguage

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "chess_school_prefs")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class BoardPalette(val arabicName: String) {
    WALNUT("خشبي"),
    EMERALD("حديث (أخضر)"),
    SLATE("كلاسيكي"),
    MARBLE("رخامي")
}

enum class PieceStyle(val arabicName: String) {
    CLASSIC("كلاسيكي"),
    NEO("نيو (Chess.com)"),
    ALPHA("ألفا")
}

enum class FontScaleLevel(val arabicName: String, val scaleFactor: Float) {
    SMALL("صغير", 0.90f),
    MEDIUM("متوسط", 1.0f),
    LARGE("كبير", 1.18f)
}

enum class DailyGoalType(val arabicName: String) {
    TACTICS("تحسين التكتيك"),
    OPENINGS("إتقان الافتتاحيات"),
    ENDGAMES("النهايات"),
    CALCULATION("الحساب")
}

enum class AiProvider(val arabicName: String) {
    GEMINI("Google Gemini"),
    DEEPSEEK("DeepSeek")
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val engineDepth: Int = 14,
    val engineElo: Int = 1200,
    val showCoordinates: Boolean = true,
    val showLegalMoveDots: Boolean = true,
    val highlightLastMove: Boolean = true,
    val soundEnabled: Boolean = true,
    val boardPalette: BoardPalette = BoardPalette.EMERALD,
    val pieceStyle: PieceStyle = PieceStyle.NEO,
    val highContrastMode: Boolean = false,
    val fontScaleLevel: FontScaleLevel = FontScaleLevel.MEDIUM,
    val ttsEnabled: Boolean = false,
    val cloudEngineEnabled: Boolean = false,
    val experimentalFeaturesEnabled: Boolean = true,
    val aiExplanationEnabled: Boolean = false,
    val aiProvider: AiProvider = AiProvider.GEMINI,
    val lastChessComUser: String = "",
    val lastLichessUser: String = "",
    val hasApiKey: Boolean = false,
    val dailyGoalType: DailyGoalType = DailyGoalType.TACTICS,
    val dailyStreak: Int = 0,
    val lastStreakDate: String = "",
    val dailyPlanCompletedCsv: String = "",
    val learnedTrapsCsv: String = "",
    val unlockedAchievementsCsv: String = "",
    val favoritePuzzlesCsv: String = "",
    val puzzleRushBest: Int = 0,
    val beginnerCompletedCsv: String = "",
    val savedWeeklyPlanJson: String = "",
    val appLanguage: AppLanguage = AppLanguage.AUTO,
    val telegramBotUrl: String = "",
    val telegramChatId: String = "",
    val weeklyEmail: String = "",
    val offlinePinnedGameIdsCsv: String = ""
)

class SecureKeyStorage(context: Context) {
    private val prefs = context.getSharedPreferences("chess_school_secure_keys", Context.MODE_PRIVATE)
    private val keyAlias = "chess_school_api_aes_key"

    private fun getOrCreateKey(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = ks.getKey(keyAlias, null) as? SecretKey
        if (existing != null) return existing

        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            .apply { init(spec) }
            .generateKey()
    }

    fun saveApiKey(rawKey: String) {
        if (rawKey.isBlank()) {
            prefs.edit().remove("enc_key").remove("enc_iv").apply()
            return
        }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(rawKey.trim().toByteArray(Charsets.UTF_8))
        prefs.edit()
            .putString("enc_iv", Base64.encodeToString(iv, Base64.NO_WRAP))
            .putString("enc_key", Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .apply()
    }

    fun getApiKey(): String {
        val ivStr = prefs.getString("enc_iv", null) ?: return ""
        val encStr = prefs.getString("enc_key", null) ?: return ""
        return try {
            val iv = Base64.decode(ivStr, Base64.NO_WRAP)
            val enc = Base64.decode(encStr, Base64.NO_WRAP)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(enc), Charsets.UTF_8)
        } catch (_: Exception) {
            ""
        }
    }

    fun hasKey(): Boolean = prefs.contains("enc_key")
}

class SettingsRepository(private val context: Context) {
    private val secureStorage = SecureKeyStorage(context)

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ENGINE_DEPTH = intPreferencesKey("engine_depth")
        val ENGINE_ELO = intPreferencesKey("engine_elo")
        val SHOW_COORDS = booleanPreferencesKey("show_coords")
        val SHOW_LEGAL_DOTS = booleanPreferencesKey("show_legal_dots")
        val HIGHLIGHT_LAST = booleanPreferencesKey("highlight_last_move")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val BOARD_PALETTE = stringPreferencesKey("board_palette")
        val PIECE_STYLE = stringPreferencesKey("piece_style")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast_mode")
        val FONT_SCALE = stringPreferencesKey("font_scale_level")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val CLOUD_ENGINE = booleanPreferencesKey("cloud_engine_enabled")
        val EXPERIMENTAL = booleanPreferencesKey("experimental_features")
        val AI_ENABLED = booleanPreferencesKey("ai_enabled")
        val AI_PROVIDER = stringPreferencesKey("ai_provider")
        val LAST_CHESS_COM = stringPreferencesKey("last_chess_com")
        val LAST_LICHESS = stringPreferencesKey("last_lichess")
        val HAS_KEY_TICK = intPreferencesKey("has_key_tick")
        val DAILY_GOAL = stringPreferencesKey("daily_goal_type")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val LAST_STREAK_DATE = stringPreferencesKey("last_streak_date")
        val DAILY_PLAN_DONE = stringPreferencesKey("daily_plan_done")
        val LEARNED_TRAPS = stringPreferencesKey("learned_traps_csv")
        val UNLOCKED_ACHIEVEMENTS = stringPreferencesKey("unlocked_achievements_csv")
        val FAVORITE_PUZZLES = stringPreferencesKey("favorite_puzzles_csv")
        val PUZZLE_RUSH_BEST = intPreferencesKey("puzzle_rush_best")
        val BEGINNER_COMPLETED = stringPreferencesKey("beginner_completed_csv")
        val SAVED_WEEKLY_PLAN = stringPreferencesKey("saved_weekly_plan_json")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val TELEGRAM_BOT_URL = stringPreferencesKey("telegram_bot_url")
        val TELEGRAM_CHAT_ID = stringPreferencesKey("telegram_chat_id")
        val WEEKLY_EMAIL = stringPreferencesKey("weekly_email")
        val OFFLINE_PINNED_GAMES = stringPreferencesKey("offline_pinned_games_csv")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            engineDepth = (prefs[Keys.ENGINE_DEPTH] ?: 14).coerceIn(12, 18),
            engineElo = (prefs[Keys.ENGINE_ELO] ?: 1200).coerceIn(800, 2000),
            showCoordinates = prefs[Keys.SHOW_COORDS] ?: true,
            showLegalMoveDots = prefs[Keys.SHOW_LEGAL_DOTS] ?: true,
            highlightLastMove = prefs[Keys.HIGHLIGHT_LAST] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            boardPalette = prefs[Keys.BOARD_PALETTE]?.let { runCatching { BoardPalette.valueOf(it) }.getOrNull() } ?: BoardPalette.EMERALD,
            pieceStyle = prefs[Keys.PIECE_STYLE]?.let { runCatching { PieceStyle.valueOf(it) }.getOrNull() } ?: PieceStyle.NEO,
            highContrastMode = prefs[Keys.HIGH_CONTRAST] ?: false,
            fontScaleLevel = prefs[Keys.FONT_SCALE]?.let { runCatching { FontScaleLevel.valueOf(it) }.getOrNull() } ?: FontScaleLevel.MEDIUM,
            ttsEnabled = prefs[Keys.TTS_ENABLED] ?: false,
            cloudEngineEnabled = prefs[Keys.CLOUD_ENGINE] ?: false,
            experimentalFeaturesEnabled = prefs[Keys.EXPERIMENTAL] ?: true,
            aiExplanationEnabled = prefs[Keys.AI_ENABLED] ?: false,
            aiProvider = prefs[Keys.AI_PROVIDER]?.let { runCatching { AiProvider.valueOf(it) }.getOrNull() } ?: AiProvider.GEMINI,
            lastChessComUser = prefs[Keys.LAST_CHESS_COM] ?: "",
            lastLichessUser = prefs[Keys.LAST_LICHESS] ?: "",
            hasApiKey = secureStorage.hasKey() && ((prefs[Keys.HAS_KEY_TICK] ?: 0) >= 0),
            dailyGoalType = prefs[Keys.DAILY_GOAL]?.let { runCatching { DailyGoalType.valueOf(it) }.getOrNull() } ?: DailyGoalType.TACTICS,
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
            lastStreakDate = prefs[Keys.LAST_STREAK_DATE] ?: "",
            dailyPlanCompletedCsv = prefs[Keys.DAILY_PLAN_DONE] ?: "",
            learnedTrapsCsv = prefs[Keys.LEARNED_TRAPS] ?: "",
            unlockedAchievementsCsv = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: "",
            favoritePuzzlesCsv = prefs[Keys.FAVORITE_PUZZLES] ?: "",
            puzzleRushBest = prefs[Keys.PUZZLE_RUSH_BEST] ?: 0,
            beginnerCompletedCsv = prefs[Keys.BEGINNER_COMPLETED] ?: "",
            savedWeeklyPlanJson = prefs[Keys.SAVED_WEEKLY_PLAN] ?: "",
            appLanguage = prefs[Keys.APP_LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.AUTO,
            telegramBotUrl = prefs[Keys.TELEGRAM_BOT_URL] ?: "",
            telegramChatId = prefs[Keys.TELEGRAM_CHAT_ID] ?: "",
            weeklyEmail = prefs[Keys.WEEKLY_EMAIL] ?: "",
            offlinePinnedGameIdsCsv = prefs[Keys.OFFLINE_PINNED_GAMES] ?: ""
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) { context.dataStore.edit { it[Keys.THEME_MODE] = mode.name } }
    suspend fun setEngineDepth(depth: Int) { context.dataStore.edit { it[Keys.ENGINE_DEPTH] = depth.coerceIn(12, 18) } }
    suspend fun setEngineElo(elo: Int) { context.dataStore.edit { it[Keys.ENGINE_ELO] = elo.coerceIn(800, 2000) } }
    suspend fun setShowCoordinates(show: Boolean) { context.dataStore.edit { it[Keys.SHOW_COORDS] = show } }
    suspend fun setShowLegalMoveDots(show: Boolean) { context.dataStore.edit { it[Keys.SHOW_LEGAL_DOTS] = show } }
    suspend fun setHighlightLastMove(show: Boolean) { context.dataStore.edit { it[Keys.HIGHLIGHT_LAST] = show } }
    suspend fun setSoundEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled } }
    suspend fun setBoardPalette(palette: BoardPalette) { context.dataStore.edit { it[Keys.BOARD_PALETTE] = palette.name } }
    suspend fun setPieceStyle(style: PieceStyle) { context.dataStore.edit { it[Keys.PIECE_STYLE] = style.name } }
    suspend fun setHighContrastMode(enabled: Boolean) { context.dataStore.edit { it[Keys.HIGH_CONTRAST] = enabled } }
    suspend fun setFontScaleLevel(level: FontScaleLevel) { context.dataStore.edit { it[Keys.FONT_SCALE] = level.name } }
    suspend fun setTtsEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.TTS_ENABLED] = enabled } }
    suspend fun setCloudEngineEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.CLOUD_ENGINE] = enabled } }
    suspend fun setExperimentalFeaturesEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.EXPERIMENTAL] = enabled } }
    suspend fun setAiEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.AI_ENABLED] = enabled } }
    suspend fun setAiProvider(provider: AiProvider) { context.dataStore.edit { it[Keys.AI_PROVIDER] = provider.name } }
    suspend fun setDailyGoalType(goal: DailyGoalType) { context.dataStore.edit { it[Keys.DAILY_GOAL] = goal.name } }

    suspend fun setLastUsername(isChessCom: Boolean, username: String) {
        context.dataStore.edit {
            if (isChessCom) it[Keys.LAST_CHESS_COM] = username else it[Keys.LAST_LICHESS] = username
        }
    }

    suspend fun saveApiKey(key: String) {
        secureStorage.saveApiKey(key)
        context.dataStore.edit { it[Keys.HAS_KEY_TICK] = (it[Keys.HAS_KEY_TICK] ?: 0) + 1 }
    }

    fun readApiKey(): String = secureStorage.getApiKey()

    suspend fun incrementDailyStreakToday() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        context.dataStore.edit { prefs ->
            val last = prefs[Keys.LAST_STREAK_DATE] ?: ""
            if (last != today) {
                prefs[Keys.DAILY_STREAK] = (prefs[Keys.DAILY_STREAK] ?: 0) + 1
                prefs[Keys.LAST_STREAK_DATE] = today
                prefs[Keys.DAILY_PLAN_DONE] = ""
            }
        }
    }

    suspend fun toggleDailyPlanTask(taskId: String) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        context.dataStore.edit { prefs ->
            val prefix = "$today:"
            val raw = prefs[Keys.DAILY_PLAN_DONE] ?: ""
            val current = if (raw.startsWith(prefix)) {
                raw.removePrefix(prefix).split(',').filter { it.isNotBlank() }.toMutableSet()
            } else mutableSetOf()
            if (!current.add(taskId)) current.remove(taskId)
            prefs[Keys.DAILY_PLAN_DONE] = prefix + current.joinToString(",")
        }
    }

    suspend fun markTrapLearned(trapId: String) {
        context.dataStore.edit { prefs ->
            val set = (prefs[Keys.LEARNED_TRAPS] ?: "").split(',').filter { it.isNotBlank() }.toMutableSet()
            if (set.contains(trapId)) set.remove(trapId) else set.add(trapId)
            prefs[Keys.LEARNED_TRAPS] = set.joinToString(",")
        }
    }

    suspend fun unlockAchievements(ids: Set<String>) {
        if (ids.isEmpty()) return
        context.dataStore.edit { prefs ->
            val set = (prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: "").split(',').filter { it.isNotBlank() }.toMutableSet()
            set.addAll(ids)
            prefs[Keys.UNLOCKED_ACHIEVEMENTS] = set.joinToString(",")
        }
    }

    suspend fun toggleFavoritePuzzle(puzzleId: String) {
        context.dataStore.edit { prefs ->
            val set = (prefs[Keys.FAVORITE_PUZZLES] ?: "").split(',').filter { it.isNotBlank() }.toMutableSet()
            if (!set.add(puzzleId)) set.remove(puzzleId)
            prefs[Keys.FAVORITE_PUZZLES] = set.joinToString(",")
        }
    }

    suspend fun recordPuzzleRushScore(score: Int) {
        context.dataStore.edit { prefs ->
            val prev = prefs[Keys.PUZZLE_RUSH_BEST] ?: 0
            if (score > prev) prefs[Keys.PUZZLE_RUSH_BEST] = score
        }
    }

    suspend fun markBeginnerLessonCompleted(lessonId: String) {
        context.dataStore.edit { prefs ->
            val set = (prefs[Keys.BEGINNER_COMPLETED] ?: "").split(',').filter { it.isNotBlank() }.toMutableSet()
            set.add(lessonId)
            prefs[Keys.BEGINNER_COMPLETED] = set.joinToString(",")
        }
    }

    suspend fun saveWeeklyPlanJson(json: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SAVED_WEEKLY_PLAN] = json
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    }

    suspend fun setDigestTargets(botUrl: String, chatId: String, email: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TELEGRAM_BOT_URL] = botUrl.trim()
            prefs[Keys.TELEGRAM_CHAT_ID] = chatId.trim()
            prefs[Keys.WEEKLY_EMAIL] = email.trim()
        }
    }

    suspend fun toggleOfflinePinnedGame(gameId: Long) {
        context.dataStore.edit { prefs ->
            val set = (prefs[Keys.OFFLINE_PINNED_GAMES] ?: "").split(',').filter { it.isNotBlank() }.toMutableSet()
            val key = gameId.toString()
            if (!set.add(key)) set.remove(key)
            prefs[Keys.OFFLINE_PINNED_GAMES] = set.joinToString(",")
        }
    }
}
