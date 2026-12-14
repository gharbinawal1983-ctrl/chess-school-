package com.example.ui.theme

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Unified Arabic pluralization, Western-digit enforcement, and locale-consistent date/number formatting.
 */
object ArabicFormatters {
    private val arabicSaLocale = Locale.forLanguageTag("ar-SA")

    /**
     * Standard Arabic count formatting:
     * - 0 -> "0 <plural>" (or explicit zeroLabel if provided)
     * - 1 -> "<singular>"
     * - 2 -> "<dual>"
     * - 3..10 (mod 100) -> "<n> <plural>"
     * - 11..99 (mod 100) -> "<n> <accusativeSingular>"
     * - >= 100 ending in 00/01/02 -> "<n> <singular>"
     */
    fun countPhrase(
        count: Int,
        singular: String,
        dual: String,
        plural: String,
        accusativeSingular: String = singular,
        zeroLabel: String? = null
    ): String {
        val c = count.coerceAtLeast(0)
        if (c == 0 && zeroLabel != null) return zeroLabel
        val mod100 = c % 100
        return when {
            c == 1 -> singular
            c == 2 -> dual
            mod100 in 3..10 -> "$c $plural"
            mod100 in 11..99 -> "$c $accusativeSingular"
            else -> "$c $singular"
        }
    }

    fun puzzlesCount(count: Int): String =
        countPhrase(count, "لغز واحد", "لغزان", "ألغاز", "لغزًا")

    fun gamesCount(count: Int): String = gamesCount(count.toLong())

    fun gamesCount(count: Long): String {
        val c = count.coerceAtLeast(0L)
        val mod100 = (c % 100L).toInt()
        return when {
            c == 1L -> "مباراة واحدة"
            c == 2L -> "مباراتان"
            mod100 in 3..10 -> "$c مباريات"
            else -> "$c مباراة"
        }
    }

    fun daysCount(count: Int): String =
        countPhrase(count, "يوم واحد", "يومان", "أيام", "يومًا")

    fun movesCount(count: Int): String =
        countPhrase(count, "نقلة واحدة", "نقلتان", "نقلات", "نقلة")

    fun linesCount(count: Int): String =
        countPhrase(count, "خط واحد", "خطان", "خطوط", "خطًا")

    fun blundersCountPhrase(count: Int): String =
        countPhrase(count, "خطأ فادح واحد", "خطآن فادحان", "أخطاء فادحة", "خطأً فادحًا")

    fun achievementsCount(count: Int): String =
        countPhrase(count, "إنجاز جديد", "إنجازان جديدان", "إنجازات جديدة", "إنجازًا جديدًا")

    fun formatDecimal1(value: Double): String =
        String.format(Locale.US, "%.1f", value)

    fun formatClockMs(ms: Long): String {
        val totalSec = (ms.coerceAtLeast(0L) / 1000L).toInt()
        val min = totalSec / 60
        val sec = totalSec % 60
        return String.format(Locale.US, "%02d:%02d", min, sec)
    }

    fun normalizeWesternDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '\u0660'..'\u0669' -> sb.append(('0'.code + (ch.code - 0x0660)).toChar())
                in '\u06F0'..'\u06F9' -> sb.append(('0'.code + (ch.code - 0x06F0)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Converts common ISO / Chess.com yyyy.MM.dd labels into readable Arabic (ar-SA) with Western digits.
     */
    fun formatDateLabel(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed == "—" || trimmed.contains("?")) return trimmed
        val parsers = listOf("yyyy-MM-dd", "yyyy.MM.dd")
        for (pattern in parsers) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }.parse(trimmed)
            }.getOrNull()
            if (parsed != null) {
                val formatted = SimpleDateFormat("d MMM yyyy", arabicSaLocale).format(parsed)
                return normalizeWesternDigits(formatted)
            }
        }
        return normalizeWesternDigits(trimmed)
    }

    fun formatTimestampArabic(epochMs: Long): String {
        val formatted = SimpleDateFormat("d MMM yyyy", arabicSaLocale).format(Date(epochMs))
        return normalizeWesternDigits(formatted)
    }
}
