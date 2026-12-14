package com.example

import android.content.Context
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.ChessVariant
import com.example.chess.ChessVariantsEngine
import com.example.chess.MoveClassification
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.chess.VariantGameState
import com.example.chess.VariantResult
import com.example.data.local.AppDatabase
import com.example.data.local.SavedGameEntity
import com.example.data.local.SettingsRepository
import com.example.data.remote.ChessApiService
import com.example.data.repository.ChessRepository
import com.example.data.repository.EcoEncyclopediaCatalog
import com.example.data.repository.PsychologicalStyleAnalyzer
import com.example.ui.theme.AppI18n
import com.example.ui.theme.AppLanguage
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProSuiteTest {

    @Test
    fun chess960_generatesValidScharnaglPositionsAndCastling() {
        for (idx in listOf(0, 127, 518, 777, 959)) {
            val fen = ChessVariantsEngine.generateChess960Fen(idx)
            val board = ChessBoard.fromFen(fen)
            assertNotNull("Invalid Chess960 FEN for index $idx", board)

            val whiteRank = fen.substringAfterLast('/').substringBefore(' ')
            assertEquals(8, whiteRank.length)
            val bishopIndices = whiteRank.mapIndexedNotNull { file, ch -> if (ch == 'B') file else null }
            assertEquals(2, bishopIndices.size)
            assertTrue(
                "Bishops must be on opposite square colors in #$idx",
                (bishopIndices[0] % 2) != (bishopIndices[1] % 2)
            )

            val kingIdx = whiteRank.indexOf('K')
            val rookIndices = whiteRank.mapIndexedNotNull { file, ch -> if (ch == 'R') file else null }
            assertEquals(2, rookIndices.size)
            assertTrue(
                "King must lie strictly between the two rooks in #$idx",
                kingIdx in (rookIndices[0] + 1) until rookIndices[1]
            )
        }

        // التأكد من قانونية التبييت في وضعية Chess960 مفتوحة على الصف الأول
        val open960Fen = "rk5r/pppppppp/8/8/8/8/PPPPPPPP/RK5R w KQkq - 0 1"
        val board = ChessBoard.fromFen(open960Fen)!!
        val state = VariantGameState(
            variant = ChessVariant.CHESS960,
            board = board,
            whiteRookQueenFile = 0,
            whiteRookKingFile = 7,
            blackRookQueenFile = 0,
            blackRookKingFile = 7
        )
        val moves = ChessVariantsEngine.legalMoves(state)
        assertTrue(
            "Expected Chess960 kingside castling move to g1",
            moves.any { it.isCastleKingSide && it.to == Square.fromAlgebraic("g1") }
        )
    }

    @Test
    fun kingOfTheHill_winsImmediatelyOnCenterSquares() {
        val board = ChessBoard.fromFen("4k3/8/8/8/8/4K3/8/8 w - - 0 1")!!
        val state = VariantGameState(
            variant = ChessVariant.KING_OF_THE_HILL,
            board = board,
            whiteCanCastleK = false,
            whiteCanCastleQ = false,
            blackCanCastleK = false,
            blackCanCastleQ = false
        )
        val kingToHill = ChessMove(
            from = Square.fromAlgebraic("e3")!!,
            to = Square.fromAlgebraic("e4")!!
        )
        val next = ChessVariantsEngine.applyVariantMove(state, kingToHill)
        assertEquals(VariantResult.WHITE_WINS, next.result)
    }

    @Test
    fun threeCheck_winsOnThirdCheckDelivered() {
        val board = ChessBoard.fromFen("4k3/8/8/8/8/8/4R3/4K3 w - - 0 1")!!
        val state = VariantGameState(
            variant = ChessVariant.THREE_CHECK,
            board = board,
            whiteChecksGiven = 2,
            whiteCanCastleK = false,
            whiteCanCastleQ = false,
            blackCanCastleK = false,
            blackCanCastleQ = false
        )
        val deliveringCheck = ChessMove(
            from = Square.fromAlgebraic("e2")!!,
            to = Square.fromAlgebraic("e7")!!
        )
        val next = ChessVariantsEngine.applyVariantMove(state, deliveringCheck)
        assertEquals(3, next.whiteChecksGiven)
        assertEquals(VariantResult.WHITE_WINS, next.result)
    }

    @Test
    fun antichess_enforcesMandatoryCaptureAndWinsWhenAllPiecesLost() {
        val board = ChessBoard.fromFen("8/8/8/3p4/4P3/8/8/8 w - - 0 1")!!
        val state = VariantGameState(
            variant = ChessVariant.ANTICHESS,
            board = board,
            whiteCanCastleK = false,
            whiteCanCastleQ = false,
            blackCanCastleK = false,
            blackCanCastleQ = false
        )
        val moves = ChessVariantsEngine.legalMoves(state)
        assertEquals(1, moves.size)
        assertTrue(moves.first().isCapture)
        assertEquals(Square.fromAlgebraic("d5"), moves.first().to)

        // إذا بقي للأبيض قطعة واحدة وأكلها الأسود، يفوز الأسود (لا، يفوز من فقد كل قطعه = الأبيض)
        val whiteSingleFen = "4k3/8/8/3r4/3P4/8/8/8 b - - 0 1"
        val singleState = VariantGameState(
            variant = ChessVariant.ANTICHESS,
            board = ChessBoard.fromFen(whiteSingleFen)!!,
            whiteCanCastleK = false,
            whiteCanCastleQ = false,
            blackCanCastleK = false,
            blackCanCastleQ = false
        )
        val captureMove = ChessMove(
            from = Square.fromAlgebraic("d5")!!,
            to = Square.fromAlgebraic("d4")!!,
            isCapture = true
        )
        val after = ChessVariantsEngine.applyVariantMove(singleState, captureMove)
        assertEquals(VariantResult.WHITE_WINS, after.result)
    }

    @Test
    fun ecoEncyclopedia_containsOver500UniqueEntriesAcrossAllVolumes() {
        val entries = EcoEncyclopediaCatalog.allEntries
        assertTrue("Expected >= 500 ECO entries, got ${entries.size}", entries.size >= 500)
        assertEquals(5, entries.map { it.volume }.toSet().size)
        assertEquals(entries.size, entries.map { it.id }.toSet().size)

        val sicilian = EcoEncyclopediaCatalog.search("B90", 'B')
        assertFalse(sicilian.isEmpty())
        val preview = EcoEncyclopediaCatalog.computePreviewBoard("1. e4 c5 2. Nf3 d6 3. d4 cxd4 4. Nxd4 Nf6 5. Nc3 a6")
        assertEquals(PieceType.KNIGHT, preview.pieceAt(Square.fromAlgebraic("d4")!!)?.type)
    }

    @Test
    fun appI18n_preservesArabicRtlAndSwitchesEnglishFrenchToLtr() {
        assertEquals(LayoutDirection.Rtl, AppI18n.layoutDirectionFor(AppLanguage.AR))
        assertEquals(LayoutDirection.Ltr, AppI18n.layoutDirectionFor(AppLanguage.EN))
        assertEquals(LayoutDirection.Ltr, AppI18n.layoutDirectionFor(AppLanguage.FR))

        assertEquals(AppLanguage.EN, AppI18n.resolveEffectiveLanguage(AppLanguage.AUTO, Locale.ENGLISH))
        assertEquals(AppLanguage.FR, AppI18n.resolveEffectiveLanguage(AppLanguage.AUTO, Locale.FRENCH))
        assertEquals(AppLanguage.AR, AppI18n.resolveEffectiveLanguage(AppLanguage.AUTO, Locale.forLanguageTag("ar-SA")))
        assertEquals("Chess School", AppI18n.t(AppLanguage.EN, "app_title"))
        assertEquals("École d'Échecs", AppI18n.t(AppLanguage.FR, "app_title"))
        assertEquals("مدرسة الشطرنج", AppI18n.t(AppLanguage.AR, "app_title"))
        assertEquals("☕ ادعم الموقع", AppI18n.t(AppLanguage.AR, "footer_support_link"))
        assertEquals("upgrade_cta", AppI18n.t(AppLanguage.AR, "upgrade_cta"))
        assertEquals("pro_tier_badge", AppI18n.t(AppLanguage.AR, "pro_tier_badge"))
    }

    @Test
    fun psychologicalAnalyzer_andWeeklyDigest_computeBoundedScores() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = AppDatabase.getInstance(context)
        val repo = ChessRepository(db, ChessApiService(), SettingsRepository(context))

        val analysis = JSONArray().apply {
            put(JSONObject().put("ply", 1).put("uci", "e2e4").put("san", "e4").put("cls", MoveClassification.BEST.name).put("cpl", 0).put("bestUci", "e2e4").put("bestSan", "e4"))
            put(JSONObject().put("ply", 2).put("uci", "e7e5").put("san", "e5").put("cls", MoveClassification.GOOD.name).put("cpl", 10).put("bestUci", "e7e5").put("bestSan", "e5"))
            put(JSONObject().put("ply", 3).put("uci", "f1c4").put("san", "Bc4").put("cls", MoveClassification.BEST.name).put("cpl", 0).put("bestUci", "f1c4").put("bestSan", "Bc4"))
        }
        val games = listOf(
            SavedGameEntity(
                id = 1L,
                source = "PGN",
                whiteName = "أحمد",
                blackName = "خصم",
                whiteElo = "1500",
                blackElo = "1480",
                result = "1-0",
                eco = "C23",
                openingName = "افتتاح الفيل",
                pgn = "1. e4 e5 2. Bc4",
                dateLabel = "2026-12-10",
                analyzed = true,
                whiteAccuracy = 88,
                blackAccuracy = 74,
                analysisJson = analysis.toString()
            )
        )

        val profile = PsychologicalStyleAnalyzer.analyzeProfile(games, emptyList(), repo)
        assertEquals(1, profile.gamesAnalyzed)
        assertTrue(profile.aggressionScore in 0..100)
        assertTrue(profile.defenseScore in 0..100)
        assertTrue(profile.tacticalPrecisionScore in 0..100)
        assertTrue(profile.recommendationsArabic.isNotEmpty())

        val digest = PsychologicalStyleAnalyzer.buildWeeklyDigest(games, emptyList(), emptyList(), 5, repo)
        assertTrue(digest.formattedTextArabic.contains("التقرير الأسبوعي"))
        assertTrue(digest.formattedTextEnglish.contains("Weekly Chess School Report"))
        assertTrue(digest.formattedTextFrench.contains("Bilan Hebdomadaire"))
    }
}
