package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.local.BoardPalette
import com.example.data.local.PieceStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class BoardArrow(
    val from: Square,
    val to: Square,
    val color: Color = Color(0xCC1B8A5A)
)

private data class MovingPieceAnim(
    val piece: Piece,
    val from: Square,
    val to: Square
)

private data class CapturedGhostAnim(
    val piece: Piece,
    val square: Square
)

private data class BoardMoveAnimation(
    val movingPieces: List<MovingPieceAnim>,
    val capturedGhost: CapturedGhostAnim? = null
)

private class BoardSnapshotTracker(
    var board: ChessBoard,
    var fen: String
)

private fun computeMoveAnimation(
    oldBoard: ChessBoard,
    newBoard: ChessBoard
): BoardMoveAnimation? {
    val vacated = ArrayList<Square>(4)
    val changed = ArrayList<Square>(4)

    for (idx in 0..63) {
        val sq = Square(idx)
        val oldP = oldBoard.pieceAt(sq)
        val newP = newBoard.pieceAt(sq)
        if (oldP != newP) {
            if (oldP != null && newP == null) {
                vacated.add(sq)
            } else if (newP != null) {
                changed.add(sq)
            }
        }
    }

    // 1) Standard move, capture, or pawn promotion
    if (vacated.size == 1 && changed.size == 1) {
        val from = vacated[0]
        val to = changed[0]
        val oldPiece = oldBoard.pieceAt(from) ?: return null
        val newPiece = newBoard.pieceAt(to) ?: return null
        if (oldPiece.color != newPiece.color) return null
        val captured = oldBoard.pieceAt(to)?.let { CapturedGhostAnim(it, to) }
        return BoardMoveAnimation(
            movingPieces = listOf(MovingPieceAnim(newPiece, from, to)),
            capturedGhost = captured
        )
    }

    // 2) Castling (both king and rook glide simultaneously like Chess.com)
    if (vacated.size == 2 && changed.size == 2) {
        val kingFrom = vacated.firstOrNull { oldBoard.pieceAt(it)?.type == PieceType.KING }
        val rookFrom = vacated.firstOrNull { oldBoard.pieceAt(it)?.type == PieceType.ROOK }
        val kingTo = changed.firstOrNull { newBoard.pieceAt(it)?.type == PieceType.KING }
        val rookTo = changed.firstOrNull { newBoard.pieceAt(it)?.type == PieceType.ROOK }
        if (kingFrom != null && rookFrom != null && kingTo != null && rookTo != null) {
            val king = newBoard.pieceAt(kingTo) ?: return null
            val rook = newBoard.pieceAt(rookTo) ?: return null
            if (king.color == rook.color && abs(kingTo.file - kingFrom.file) == 2) {
                return BoardMoveAnimation(
                    movingPieces = listOf(
                        MovingPieceAnim(king, kingFrom, kingTo),
                        MovingPieceAnim(rook, rookFrom, rookTo)
                    )
                )
            }
        }
    }

    // 3) En passant capture
    if (vacated.size == 2 && changed.size == 1) {
        val to = changed[0]
        val mover = newBoard.pieceAt(to) ?: return null
        if (mover.type == PieceType.PAWN) {
            val from = vacated.firstOrNull { oldBoard.pieceAt(it)?.color == mover.color }
            val capSq = vacated.firstOrNull { it != from }
            val capPiece = capSq?.let { oldBoard.pieceAt(it) }
            if (from != null && capSq != null && capPiece != null && capPiece.color != mover.color) {
                return BoardMoveAnimation(
                    movingPieces = listOf(MovingPieceAnim(mover, from, to)),
                    capturedGhost = CapturedGhostAnim(capPiece, capSq)
                )
            }
        }
    }

    // 4) Stepping backward across a capture in Analysis / Explorer
    if (vacated.isEmpty() && changed.size == 2) {
        val restoredEmpty = changed.firstOrNull { oldBoard.pieceAt(it) == null }
        val movedBackFrom = changed.firstOrNull { it != restoredEmpty }
        if (restoredEmpty != null && movedBackFrom != null) {
            val restoredPiece = newBoard.pieceAt(restoredEmpty) ?: return null
            return BoardMoveAnimation(
                movingPieces = listOf(MovingPieceAnim(restoredPiece, movedBackFrom, restoredEmpty))
            )
        }
    }

    return null
}

@Composable
fun ChessBoardView(
    board: ChessBoard,
    modifier: Modifier = Modifier,
    flipped: Boolean = false,
    interactive: Boolean = true,
    showCoordinates: Boolean = true,
    showLegalMoveDots: Boolean = true,
    highlightLastMove: Boolean = true,
    palette: BoardPalette = BoardPalette.EMERALD,
    pieceStyle: PieceStyle = PieceStyle.NEO,
    lastMove: Pair<Square, Square>? = null,
    arrows: List<BoardArrow> = emptyList(),
    highlightedSquare: Square? = null,
    tablebaseBadgeText: String? = null,
    hideAllPieces: Boolean = false,
    hiddenPieceTypes: Set<PieceType> = emptySet(),
    legalMovesOverride: List<ChessMove>? = null,
    showCheckHighlight: Boolean = true,
    animateMoves: Boolean = true,
    badgeSquare: Square? = null,
    badgeSymbol: String? = null,
    badgeColor: Color? = null,
    celebrationKey: Any? = null,
    onSquareClickOverride: ((Square) -> Unit)? = null,
    onMoveSelected: (ChessMove) -> Unit = {}
) {
    val currentFen = remember(board) { board.toFen() }
    var selectedSquare by remember(board) { mutableStateOf<Square?>(null) }
    var pendingPromotionMoves by remember(board) { mutableStateOf<List<ChessMove>?>(null) }
    val selectedScale by animateFloatAsState(
        targetValue = if (interactive && selectedSquare != null) 1.07f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "selectedPieceLift"
    )

    // Synchronous board-diff detection ensures Frame 0 renders the moving piece at `from` without flicker.
    val snapshotTracker = remember { BoardSnapshotTracker(board, currentFen) }
    val activeAnimation = remember(currentFen, animateMoves) {
        if (!animateMoves || currentFen == snapshotTracker.fen) {
            null
        } else {
            computeMoveAnimation(snapshotTracker.board, board)
        }
    }
    var finishedAnimFen by remember { mutableStateOf(currentFen) }
    val animProgress = remember(currentFen) { Animatable(if (activeAnimation != null) 0f else 1f) }

    SideEffect {
        snapshotTracker.board = board
        snapshotTracker.fen = currentFen
    }

    LaunchedEffect(currentFen, animateMoves) {
        if (animateMoves && activeAnimation != null && !hideAllPieces) {
            animProgress.snapTo(0f)
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 165, easing = FastOutSlowInEasing)
            )
        }
        finishedAnimFen = currentFen
    }

    val pendingAnim = if (animateMoves && !hideAllPieces && finishedAnimFen != currentFen) activeAnimation else null
    val hiddenDestSquares = remember(pendingAnim) {
        pendingAnim?.movingPieces?.map { it.to }?.toSet() ?: emptySet()
    }

    val badgePop = remember { Animatable(1f) }
    LaunchedEffect(badgeSquare, badgeSymbol, animateMoves) {
        if (badgeSquare != null && !badgeSymbol.isNullOrBlank()) {
            if (animateMoves) {
                badgePop.snapTo(0.35f)
                badgePop.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            } else {
                badgePop.snapTo(1f)
            }
        }
    }

    val sparkleAnim = remember { Animatable(0f) }
    var showSparkles by remember { mutableStateOf(false) }
    LaunchedEffect(celebrationKey, badgeSquare, animateMoves) {
        if (celebrationKey != null && badgeSquare != null && animateMoves) {
            showSparkles = true
            sparkleAnim.snapTo(0f)
            sparkleAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
            )
            showSparkles = false
        } else {
            showSparkles = false
        }
    }

    val legalFromSelected = remember(board, selectedSquare, legalMovesOverride) {
        val sq = selectedSquare ?: return@remember emptyList()
        legalMovesOverride?.filter { it.from == sq } ?: board.generateLegalMovesFrom(sq)
    }

    val (lightSq, darkSq) = when (palette) {
        BoardPalette.EMERALD -> Color(0xFFEEEED2) to Color(0xFF769656)
        BoardPalette.WALNUT -> Color(0xFFF0D9B5) to Color(0xFFB58863)
        BoardPalette.SLATE -> Color(0xFFDEE3E6) to Color(0xFF78909C)
        BoardPalette.MARBLE -> Color(0xFFF5F5F7) to Color(0xFF6B7B8C)
    }

    val checkedKingSq = remember(board, showCheckHighlight) {
        if (showCheckHighlight && board.isInCheck()) board.kingSquare(board.sideToMove) else null
    }

    // Chess coordinates are strictly LTR internationally even inside an Arabic RTL UI
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
        ) {
            val boardSize = maxWidth
            val sqSize = boardSize / 8f

            Column(modifier = Modifier.fillMaxSize()) {
                for (visualRow in 0..7) {
                    val rank = if (flipped) visualRow else 7 - visualRow
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        for (visualCol in 0..7) {
                            val file = if (flipped) 7 - visualCol else visualCol
                            val sq = Square.of(file, rank)
                            val isLight = (file + rank) % 2 != 0
                            val piece = board.pieceAt(sq)
                            val isSelected = selectedSquare == sq
                            val isLastMove = highlightLastMove && (lastMove?.first == sq || lastMove?.second == sq)
                            val isExtraHighlight = highlightedSquare == sq
                            val targetMoves = legalFromSelected.filter { it.to == sq }
                            val isLegalTarget = targetMoves.isNotEmpty()
                            val isCheckedKing = checkedKingSq == sq

                            val baseColor = if (isLight) lightSq else darkSq
                            val bgColor = when {
                                isSelected -> if (isLight) Color(0xFFF7F769) else Color(0xFFBBCB2B)
                                isExtraHighlight -> Color(0xFF4EC08E).copy(alpha = 0.65f)
                                isLastMove -> if (isLight) Color(0xFFF5F682) else Color(0xFFBACA44)
                                else -> baseColor
                            }

                            val coordTextColor = if (isLight) darkSq else lightSq
                            val pieceHidden = hideAllPieces ||
                                (piece != null && piece.type in hiddenPieceTypes) ||
                                (sq in hiddenDestSquares)

                            val sqArabicDesc = buildString {
                                append("مربع ${sq.toAlgebraic()}")
                                if (piece != null && !hideAllPieces && piece.type !in hiddenPieceTypes) {
                                    val colorAr = if (piece.color == PieceColor.WHITE) "أبيض" else "أسود"
                                    val typeAr = when (piece.type) {
                                        PieceType.KING -> "ملك"
                                        PieceType.QUEEN -> "وزير"
                                        PieceType.ROOK -> "رخ"
                                        PieceType.BISHOP -> "فيل"
                                        PieceType.KNIGHT -> "حصان"
                                        PieceType.PAWN -> "بيدق"
                                    }
                                    append("، $typeAr $colorAr")
                                }
                            }

                            val sqModifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .background(bgColor)
                                .semantics {
                                    contentDescription = sqArabicDesc
                                }
                                .let { baseMod ->
                                    if (!interactive) baseMod
                                    else baseMod.clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        if (onSquareClickOverride != null) {
                                            onSquareClickOverride(sq)
                                        } else if (isLegalTarget) {
                                            if (targetMoves.size > 1 && targetMoves.any { it.promotion != null }) {
                                                pendingPromotionMoves = targetMoves
                                            } else {
                                                selectedSquare = null
                                                onMoveSelected(targetMoves.first())
                                            }
                                        } else if (piece != null && piece.color == board.sideToMove) {
                                            selectedSquare = if (selectedSquare == sq) null else sq
                                        } else {
                                            selectedSquare = null
                                        }
                                    }
                                }

                            Box(
                                modifier = sqModifier,
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCheckedKing) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(Color(0xE0E53935), Color.Transparent)
                                                )
                                            )
                                    )
                                }

                                if (piece != null && !pieceHidden) {
                                    val pieceScale = if (isSelected) selectedScale else 1f
                                    ChessPieceIcon(
                                        piece = piece,
                                        pieceStyle = pieceStyle,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(sqSize * 0.055f)
                                            .then(
                                                if (pieceScale != 1f) {
                                                    Modifier.graphicsLayer {
                                                        scaleX = pieceScale
                                                        scaleY = pieceScale
                                                    }
                                                } else Modifier
                                            )
                                    )
                                }

                                if (isLegalTarget && showLegalMoveDots) {
                                    if (piece != null) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(sqSize * 0.045f)
                                                .border(
                                                    width = (sqSize * 0.09f).coerceAtLeast(2.5.dp),
                                                    color = Color(0x28000000),
                                                    shape = CircleShape
                                                )
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(sqSize * 0.33f)
                                                .clip(CircleShape)
                                                .background(Color(0x28000000))
                                        )
                                    }
                                }

                                if (showCoordinates && visualCol == 0) {
                                    Text(
                                        text = "${rank + 1}",
                                        fontSize = 10.sp,
                                        lineHeight = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = coordTextColor,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(start = 3.dp, top = 2.dp)
                                    )
                                }
                                if (showCoordinates && visualRow == 7) {
                                    Text(
                                        text = "${'a' + file}",
                                        fontSize = 10.sp,
                                        lineHeight = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = coordTextColor,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(end = 3.dp, bottom = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Smooth Chess.com piece glide + capture fade overlay
            if (pendingAnim != null) {
                val t = animProgress.value.coerceIn(0f, 1f)
                val glideLift = 1f + 0.075f * sin(t * PI).toFloat()

                pendingAnim.capturedGhost?.let { ghost ->
                    if (ghost.piece.type !in hiddenPieceTypes) {
                        val gCol = if (flipped) 7 - ghost.square.file else ghost.square.file
                        val gRow = if (flipped) ghost.square.rank else 7 - ghost.square.rank
                        val ghostAlpha = (1f - t * 2.1f).coerceIn(0f, 1f)
                        if (ghostAlpha > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .offset(x = sqSize * gCol, y = sqSize * gRow)
                                    .size(sqSize)
                                    .padding(sqSize * 0.055f)
                                    .graphicsLayer { alpha = ghostAlpha }
                            ) {
                                ChessPieceIcon(piece = ghost.piece, pieceStyle = pieceStyle)
                            }
                        }
                    }
                }

                for (moving in pendingAnim.movingPieces) {
                    if (moving.piece.type in hiddenPieceTypes) continue
                    val fromCol = (if (flipped) 7 - moving.from.file else moving.from.file).toFloat()
                    val fromRow = (if (flipped) moving.from.rank else 7 - moving.from.rank).toFloat()
                    val toCol = (if (flipped) 7 - moving.to.file else moving.to.file).toFloat()
                    val toRow = (if (flipped) moving.to.rank else 7 - moving.to.rank).toFloat()

                    val curCol = fromCol + (toCol - fromCol) * t
                    val curRow = fromRow + (toRow - fromRow) * t

                    Box(
                        modifier = Modifier
                            .offset(x = sqSize * curCol, y = sqSize * curRow)
                            .size(sqSize)
                            .padding(sqSize * 0.055f)
                            .graphicsLayer {
                                scaleX = glideLift
                                scaleY = glideLift
                            }
                    ) {
                        ChessPieceIcon(piece = moving.piece, pieceStyle = pieceStyle)
                    }
                }
            }

            // Arrow overlay
            if (arrows.isNotEmpty()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cellPx = size.width / 8f
                    for (arrow in arrows) {
                        val startCol = if (flipped) 7 - arrow.from.file else arrow.from.file
                        val startRow = if (flipped) arrow.from.rank else 7 - arrow.from.rank
                        val endCol = if (flipped) 7 - arrow.to.file else arrow.to.file
                        val endRow = if (flipped) arrow.to.rank else 7 - arrow.to.rank

                        val start = Offset((startCol + 0.5f) * cellPx, (startRow + 0.5f) * cellPx)
                        val end = Offset((endCol + 0.5f) * cellPx, (endRow + 0.5f) * cellPx)

                        val angle = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
                        val headLen = cellPx * 0.38f
                        val shaftEnd = Offset(
                            end.x - (headLen * 0.65f * cos(angle)).toFloat(),
                            end.y - (headLen * 0.65f * sin(angle)).toFloat()
                        )

                        drawLine(
                            color = arrow.color,
                            start = start,
                            end = shaftEnd,
                            strokeWidth = cellPx * 0.16f,
                            cap = StrokeCap.Round
                        )

                        val p1 = Offset(
                            end.x - (headLen * cos(angle - Math.PI / 6)).toFloat(),
                            end.y - (headLen * sin(angle - Math.PI / 6)).toFloat()
                        )
                        val p2 = Offset(
                            end.x - (headLen * cos(angle + Math.PI / 6)).toFloat(),
                            end.y - (headLen * sin(angle + Math.PI / 6)).toFloat()
                        )
                        val headPath = Path().apply {
                            moveTo(end.x, end.y)
                            lineTo(p1.x, p1.y)
                            lineTo(p2.x, p2.y)
                            close()
                        }
                        drawPath(headPath, color = arrow.color)
                    }
                }
            }

            if (showSparkles && badgeSquare != null) {
                val t = sparkleAnim.value.coerceIn(0f, 1f)
                val primaryGlow = badgeColor ?: Color(0xFF1BACA6)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cellPx = size.width / 8f
                    val bCol = if (flipped) 7 - badgeSquare.file else badgeSquare.file
                    val bRow = if (flipped) badgeSquare.rank else 7 - badgeSquare.rank
                    val center = Offset((bCol + 0.5f) * cellPx, (bRow + 0.5f) * cellPx)
                    val fade = (1f - t).coerceIn(0f, 1f)

                    drawCircle(
                        color = primaryGlow.copy(alpha = 0.34f * fade),
                        radius = cellPx * (0.35f + 0.85f * t),
                        center = center
                    )

                    val particleCount = 12
                    for (i in 0 until particleCount) {
                        val angle = (2.0 * PI * i / particleCount) + t * 0.45
                        val radius = cellPx * (0.25f + (if (i % 2 == 0) 1.05f else 0.72f) * t)
                        val px = center.x + (radius * cos(angle)).toFloat()
                        val py = center.y + (radius * sin(angle)).toFloat()
                        val pColor = when (i % 3) {
                            0 -> primaryGlow
                            1 -> Color(0xFFFFD54F)
                            else -> Color.White
                        }.copy(alpha = fade)
                        drawCircle(
                            color = pColor,
                            radius = (cellPx * (if (i % 2 == 0) 0.085f else 0.06f)) * (1f - 0.35f * t),
                            center = Offset(px, py)
                        )
                    }
                }
            }

            if (badgeSquare != null && !badgeSymbol.isNullOrBlank() && badgeColor != null) {
                val bCol = if (flipped) 7 - badgeSquare.file else badgeSquare.file
                val bRow = if (flipped) badgeSquare.rank else 7 - badgeSquare.rank
                val badgeDiameter = (sqSize * 0.42f).coerceIn(18.dp, 28.dp)
                val maxCoord = (boardSize - badgeDiameter - 2.dp).coerceAtLeast(2.dp)
                val xPos = (sqSize * (bCol + 1) - badgeDiameter * 0.72f).coerceIn(2.dp, maxCoord)
                val yPos = (sqSize * bRow - badgeDiameter * 0.22f).coerceIn(2.dp, maxCoord)

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(x = xPos, y = yPos)
                        .size(badgeDiameter)
                        .graphicsLayer {
                            val s = badgePop.value
                            scaleX = s
                            scaleY = s
                        }
                        .clip(CircleShape)
                        .background(badgeColor)
                        .border(1.5.dp, Color.White, CircleShape)
                        .testTag("board_move_badge")
                        .semantics {
                            contentDescription = "تصنيف النقلة: $badgeSymbol"
                        }
                ) {
                    Text(
                        text = badgeSymbol,
                        color = Color.White,
                        fontSize = 10.sp,
                        lineHeight = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }

            if (!tablebaseBadgeText.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = tablebaseBadgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }

    pendingPromotionMoves?.let { promoMoves ->
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            AlertDialog(
                onDismissRequest = { pendingPromotionMoves = null },
                title = { Text("اختر قطعة الترقية") },
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val types = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT, PieceType.KING)
                        for (t in types) {
                            val move = promoMoves.firstOrNull { it.promotion == t } ?: continue
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                tonalElevation = 4.dp,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clickable {
                                        pendingPromotionMoves = null
                                        selectedSquare = null
                                        onMoveSelected(move)
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ChessPieceIcon(
                                        piece = Piece(t, board.sideToMove),
                                        pieceStyle = pieceStyle
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { pendingPromotionMoves = null }) {
                        Text("إلغاء")
                    }
                }
            )
        }
    }
}
