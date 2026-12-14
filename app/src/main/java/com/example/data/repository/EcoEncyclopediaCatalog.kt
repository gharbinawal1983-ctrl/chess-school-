package com.example.data.repository

import com.example.chess.ChessBoard

/**
 * مدخل موسوعة ECO (موسوعة افتتاحيات الشطرنج القياسية A00–E99)
 */
data class EcoOpeningEntry(
    val id: String,
    val eco: String,
    val volume: Char,
    val nameArabic: String,
    val nameEnglish: String,
    val nameFrench: String,
    val movesSan: String,
    val summaryArabic: String
) {
    fun localizedName(langCode: String): String = when (langCode) {
        "en" -> nameEnglish
        "fr" -> nameFrench
        else -> nameArabic
    }
}

object EcoEncyclopediaCatalog {
    val allEntries: List<EcoOpeningEntry> by lazy {
        EcoVolumeAData.entries +
            EcoVolumeBData.entries +
            EcoVolumeCData.entries +
            EcoVolumeDData.entries +
            EcoVolumeEData.entries
    }

    fun search(query: String, volumeFilter: Char? = null): List<EcoOpeningEntry> {
        val q = query.trim().lowercase()
        return allEntries.filter { entry ->
            val volOk = volumeFilter == null || entry.volume == volumeFilter
            val queryOk = q.isBlank() ||
                entry.eco.lowercase().contains(q) ||
                entry.nameArabic.lowercase().contains(q) ||
                entry.nameEnglish.lowercase().contains(q) ||
                entry.nameFrench.lowercase().contains(q) ||
                entry.movesSan.lowercase().contains(q)
            volOk && queryOk
        }
    }

    fun computePreviewBoard(movesSan: String): ChessBoard {
        var board = ChessBoard.initial()
        val tokens = movesSan.replace(Regex("\\d+\\."), " ")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
        for (san in tokens) {
            val mv = board.parseSan(san) ?: break
            board = board.applyMove(mv)
        }
        return board
    }

    /**
     * أداة مساعدة لبناء مدخل ECO من صف مضغوط لتقليل حجم البيانات
     */
    internal fun row(
        eco: String,
        vol: Char,
        ar: String,
        en: String,
        fr: String,
        moves: String,
        descAr: String
    ): EcoOpeningEntry = EcoOpeningEntry(
        id = "eco_${eco.lowercase()}_${en.lowercase().replace(Regex("[^a-z0-9]"), "_").take(18)}_${(en + moves).hashCode().toUInt()}",
        eco = eco,
        volume = vol,
        nameArabic = ar,
        nameEnglish = en,
        nameFrench = fr,
        movesSan = moves,
        summaryArabic = descAr
    )
}
