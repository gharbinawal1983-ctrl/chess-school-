package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.data.local.PieceStyle

private data class PiecePaletteColors(
    val fillLight: Color,
    val fillDark: Color,
    val stroke: Color,
    val detail: Color,
    val specular: Color
)

@Composable
fun ChessPieceIcon(
    piece: Piece,
    pieceStyle: PieceStyle = PieceStyle.NEO,
    modifier: Modifier = Modifier
) {
    val colors = when (pieceStyle) {
        PieceStyle.NEO -> if (piece.color == PieceColor.WHITE) {
            PiecePaletteColors(
                fillLight = Color(0xFFFFFFFF),
                fillDark = Color(0xFFDAD6CE),
                stroke = Color(0xFF2D2A27),
                detail = Color(0xFF47433F),
                specular = Color(0xCCFFFFFF)
            )
        } else {
            PiecePaletteColors(
                fillLight = Color(0xFF56534F),
                fillDark = Color(0xFF2B2927),
                stroke = Color(0xFF171513),
                detail = Color(0xFFBAB5AC),
                specular = Color(0x33FFFFFF)
            )
        }

        PieceStyle.CLASSIC -> if (piece.color == PieceColor.WHITE) {
            PiecePaletteColors(
                fillLight = Color(0xFFFDF7E7),
                fillDark = Color(0xFFDECBA4),
                stroke = Color(0xFF2B2219),
                detail = Color(0xFF4A3D30),
                specular = Color(0xB3FFFFFF)
            )
        } else {
            PiecePaletteColors(
                fillLight = Color(0xFF4C4137),
                fillDark = Color(0xFF231D18),
                stroke = Color(0xFF130F0C),
                detail = Color(0xFFCBBBA0),
                specular = Color(0x2BFFFFFF)
            )
        }

        PieceStyle.ALPHA -> if (piece.color == PieceColor.WHITE) {
            PiecePaletteColors(
                fillLight = Color(0xFFF7F2E2),
                fillDark = Color(0xFFE0D7BF),
                stroke = Color(0xFF1E2220),
                detail = Color(0xFF333936),
                specular = Color(0x99FFFFFF)
            )
        } else {
            PiecePaletteColors(
                fillLight = Color(0xFF3D4145),
                fillDark = Color(0xFF1E2023),
                stroke = Color(0xFF0E1012),
                detail = Color(0xFFB8BFC7),
                specular = Color(0x26FFFFFF)
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val strokeWidth = (w * if (pieceStyle == PieceStyle.NEO) 0.042f else 0.045f).coerceAtLeast(1.4f)
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val brush = Brush.linearGradient(
            colors = listOf(colors.fillLight, colors.fillLight, colors.fillDark),
            start = Offset(w * 0.22f, h * 0.14f),
            end = Offset(w * 0.85f, h * 0.88f)
        )

        // Ground contact shadow just like Chess.com Neo pieces
        drawOval(
            color = Color(0x36000000),
            topLeft = Offset(w * 0.17f, h * 0.825f),
            size = Size(w * 0.66f, h * 0.085f)
        )

        when (piece.type) {
            PieceType.PAWN -> drawPawn(w, h, brush, colors, stroke)
            PieceType.ROOK -> drawRook(w, h, brush, colors, stroke)
            PieceType.KNIGHT -> drawKnight(w, h, brush, colors, stroke)
            PieceType.BISHOP -> drawBishop(w, h, brush, colors, stroke)
            PieceType.QUEEN -> drawQueen(w, h, brush, colors, stroke)
            PieceType.KING -> drawKing(w, h, brush, colors, stroke)
        }
    }
}

private fun DrawScope.drawStauntonBase(
    w: Float,
    h: Float,
    widthFactor: Float,
    brush: Brush,
    colors: PiecePaletteColors,
    stroke: Stroke
) {
    // Upper torus molding
    val upperW = w * (widthFactor * 0.84f)
    val upperLeft = (w - upperW) / 2f
    drawRoundRect(
        brush = brush,
        topLeft = Offset(upperLeft, h * 0.725f),
        size = Size(upperW, h * 0.068f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawRoundRect(
        color = colors.stroke,
        topLeft = Offset(upperLeft, h * 0.725f),
        size = Size(upperW, h * 0.068f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        style = stroke
    )

    // Bottom plinth
    val bw = w * widthFactor
    val left = (w - bw) / 2f
    drawRoundRect(
        brush = brush,
        topLeft = Offset(left, h * 0.785f),
        size = Size(bw, h * 0.082f),
        cornerRadius = CornerRadius(w * 0.045f, w * 0.045f)
    )
    drawRoundRect(
        color = colors.stroke,
        topLeft = Offset(left, h * 0.785f),
        size = Size(bw, h * 0.082f),
        cornerRadius = CornerRadius(w * 0.045f, w * 0.045f),
        style = stroke
    )
}

private fun DrawScope.drawPawn(
    w: Float,
    h: Float,
    brush: Brush,
    colors: PiecePaletteColors,
    stroke: Stroke
) {
    // Sculpted stem
    val body = Path().apply {
        moveTo(w * 0.30f, h * 0.73f)
        cubicTo(w * 0.36f, h * 0.62f, w * 0.41f, h * 0.52f, w * 0.42f, h * 0.43f)
        lineTo(w * 0.58f, h * 0.43f)
        cubicTo(w * 0.59f, h * 0.52f, w * 0.64f, h * 0.62f, w * 0.70f, h * 0.73f)
        close()
    }
    drawPath(body, brush, style = Fill)
    drawPath(body, colors.stroke, style = stroke)

    // Collar disc
    drawRoundRect(
        brush = brush,
        topLeft = Offset(w * 0.34f, h * 0.385f),
        size = Size(w * 0.32f, h * 0.062f),
        cornerRadius = CornerRadius(w * 0.035f, w * 0.035f)
    )
    drawRoundRect(
        color = colors.stroke,
        topLeft = Offset(w * 0.34f, h * 0.385f),
        size = Size(w * 0.32f, h * 0.062f),
        cornerRadius = CornerRadius(w * 0.035f, w * 0.035f),
        style = stroke
    )

    // Sphere head
    drawCircle(brush = brush, radius = w * 0.138f, center = Offset(w * 0.50f, h * 0.27f))
    drawCircle(color = colors.specular, radius = w * 0.042f, center = Offset(w * 0.445f, h * 0.225f))
    drawCircle(color = colors.stroke, radius = w * 0.138f, center = Offset(w * 0.50f, h * 0.27f), style = stroke)

    drawStauntonBase(w, h, 0.56f, brush, colors, stroke)
}

private fun DrawScope.drawRook(
    w: Float,
    h: Float,
    brush: Brush,
    colors: PiecePaletteColors,
    stroke: Stroke
) {
    val turret = Path().apply {
        moveTo(w * 0.25f, h * 0.18f)
        lineTo(w * 0.345f, h * 0.18f)
        lineTo(w * 0.345f, h * 0.255f)
        lineTo(w * 0.44f, h * 0.255f)
        lineTo(w * 0.44f, h * 0.18f)
        lineTo(w * 0.56f, h * 0.18f)
        lineTo(w * 0.56f, h * 0.255f)
        lineTo(w * 0.655f, h * 0.255f)
        lineTo(w * 0.655f, h * 0.18f)
        lineTo(w * 0.75f, h * 0.18f)
        lineTo(w * 0.75f, h * 0.34f)
        lineTo(w * 0.675f, h * 0.40f)
        lineTo(w * 0.69f, h * 0.73f)
        lineTo(w * 0.31f, h * 0.73f)
        lineTo(w * 0.325f, h * 0.40f)
        lineTo(w * 0.25f, h * 0.34f)
        close()
    }
    drawPath(turret, brush, style = Fill)
    drawPath(turret, colors.stroke, style = stroke)

    // Neck & upper collar line
    drawLine(
        color = colors.detail,
        start = Offset(w * 0.31f, h * 0.345f),
        end = Offset(w * 0.69f, h * 0.345f),
        strokeWidth = stroke.width * 0.72f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = colors.detail,
        start = Offset(w * 0.335f, h * 0.405f),
        end = Offset(w * 0.665f, h * 0.405f),
        strokeWidth = stroke.width * 0.72f,
        cap = StrokeCap.Round
    )

    drawStauntonBase(w, h, 0.62f, brush, colors, stroke)
}

private fun DrawScope.drawKnight(
    w: Float,
    h: Float,
    brush: Brush,
    colors: PiecePaletteColors,
    stroke: Stroke
) {
    // Classic Staunton Horse Head silhouette facing left
    val silhouette = Path().apply {
        moveTo(w * 0.28f, h * 0.73f)
        // Broad chest curving down from throat
        cubicTo(w * 0.29f, h * 0.62f, w * 0.37f, h * 0.53f, w * 0.455f, h * 0.485f)
        // Jawline under muzzle
        quadraticTo(w * 0.34f, h * 0.515f, w * 0.245f, h * 0.475f)
        // Snout tip & muzzle
        cubicTo(w * 0.19f, h * 0.445f, w * 0.19f, h * 0.39f, w * 0.235f, h * 0.355f)
        // Bridge of nose to brow
        lineTo(w * 0.37f, h * 0.24f)
        // Pointed ear
        lineTo(w * 0.40f, h * 0.145f)
        lineTo(w * 0.475f, h * 0.20f)
        // Second ear / crest start
        lineTo(w * 0.515f, h * 0.155f)
        lineTo(w * 0.545f, h * 0.21f)
        // Flowing arched mane down the back
        cubicTo(w * 0.735f, h * 0.255f, w * 0.775f, h * 0.47f, w * 0.72f, h * 0.73f)
        close()
    }
    drawPath(silhouette, brush, style = Fill)
    drawPath(silhouette, colors.stroke, style = stroke)

    // Inner mane contour & eye/nostril (Chess.com Neo character)
    val maneArc = Path().apply {
        moveTo(w * 0.53f, h * 0.255f)
        cubicTo(w * 0.675f, h * 0.31f, w * 0.705f, h * 0.48f, w * 0.655f, h * 0.685f)
    }
    drawPath(
        maneArc,
        color = colors.detail,
        style = Stroke(width = stroke.width * 0.75f, cap = StrokeCap.Round)
    )

    // Eye
    drawOval(
        color = colors.detail,
        topLeft = Offset(w * 0.375f, h * 0.295f),
        size = Size(w * 0.055f, h * 0.038f)
    )
    // Nostril
    drawCircle(
        color = colors.detail,
        radius = w * 0.018f,
        center = Offset(w * 0.245f, h * 0.415f)
    )

    drawStauntonBase(w, h, 0.62f, brush, colors, stroke)
}

private fun DrawScope.drawBishop(
    w: Float,
    h: Float,
    brush: Brush,
    colors: PiecePaletteColors,
    stroke: Stroke
) {
    // Finial ball
    drawCircle(brush = brush, radius = w * 0.052f, center = Offset(w * 0.50f, h * 0.15f))
    drawCircle(color = colors.stroke, radius = w * 0.052f, center = Offset(w * 0.50f, h * 0.15f), style = stroke)

    // Mitre head & flared stem
    val body = Path().apply {
        moveTo(w * 0.50f, h * 0.20f)
        cubicTo(w * 0.695f, h * 0.305f, w * 0.715f, h * 0.495f, w * 0.605f, h * 0.605f)
        lineTo(w * 0.675f, h * 0.73f)
        lineTo(w * 0.325f, h * 0.73f)
        lineTo(w * 0.395f, h * 0.605f)
        cubicTo(w * 0.285f, h * 0.495f, w * 0.305f, h * 0.305f, w * 0.50f, h * 0.20f)
        close()
    }
    drawPath(body, brush, style = Fill)
    drawPath(body, colors.stroke, style = stroke)

    // Specular accent & collar ring
    drawCircle(color = colors.specular, radius = w * 0.032f, center = Offset(w * 0.42f, h * 0.34f))
    drawRoundRect(
        brush = brush,
        topLeft = Offset(w * 0.355f, h * 0.585f),
        size = Size(w * 0.29f, h * 0.052f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
    drawRoundRect(
        color = colors.stroke,
        topLeft = Offset(w * 0.355f, h * 0.585f),
        size = Size(w * 0.29f, h * 0.052f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        style = stroke
    )

    // Classic Bishop mitre cleft & inner cross-mark
    drawLine(
        color = colors.detail,
        start = Offset(w * 0.425f, h * 0.455f),
        end = Offset(w * 0.575f, h * 0.335f),
        strokeWidth = stroke.width * 0.95f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = colors.detail,
        start = Offset(w * 0.46f, h * 0.35f),
        end = Offset(w * 0.54f, h * 0.44f),
        strokeWidth = stroke.width * 0.75f,
        cap = StrokeCap.Round
    )

    drawStauntonBase(w, h, 0.62f, brush, colors, stroke)
}

private fun DrawScope.drawQueen(
    w: Float,
    h: Float,
    brush: Brush,
    colors: PiecePaletteColors,
    stroke: Stroke
) {
    // 5-spiked coronet just like Chess.com Neo Queen
    val crown = Path().apply {
        moveTo(w * 0.28f, h * 0.73f)
        lineTo(w * 0.165f, h * 0.34f)
        lineTo(w * 0.305f, h * 0.495f)
        lineTo(w * 0.335f, h * 0.255f)
        lineTo(w * 0.435f, h * 0.475f)
        lineTo(w * 0.50f, h * 0.215f)
        lineTo(w * 0.565f, h * 0.475f)
        lineTo(w * 0.665f, h * 0.255f)
        lineTo(w * 0.695f, h * 0.495f)
        lineTo(w * 0.835f, h * 0.34f)
        lineTo(w * 0.72f, h * 0.73f)
        close()
    }
    drawPath(crown, brush, style = Fill)
    drawPath(crown, colors.stroke, style = stroke)

    // Coronet pearl tips
    val tips = listOf(
        Offset(w * 0.16f, h * 0.315f),
        Offset(w * 0.33f, h * 0.23f),
        Offset(w * 0.50f, h * 0.19f),
        Offset(w * 0.67f, h * 0.23f),
        Offset(w * 0.84f, h * 0.315f)
    )
    for (tip in tips) {
        drawCircle(brush = brush, radius = w * 0.036f, center = tip)
        drawCircle(color = colors.stroke, radius = w * 0.036f, center = tip, style = stroke)
    }

    // Arched jewel collar band
    val collarArc = Path().apply {
        moveTo(w * 0.295f, h * 0.66f)
        quadraticTo(w * 0.50f, h * 0.61f, w * 0.705f, h * 0.66f)
    }
    drawPath(
        collarArc,
        color = colors.detail,
        style = Stroke(width = stroke.width * 0.85f, cap = StrokeCap.Round)
    )

    drawStauntonBase(w, h, 0.64f, brush, colors, stroke)
}

private fun DrawScope.drawKing(
    w: Float,
    h: Float,
    brush: Brush,
    colors: PiecePaletteColors,
    stroke: Stroke
) {
    // Bold sculpted cross at apex
    val crossV = Rect(w * 0.468f, h * 0.095f, w * 0.532f, h * 0.26f)
    val crossH = Rect(w * 0.405f, h * 0.145f, w * 0.595f, h * 0.205f)
    drawRoundRect(
        brush = brush,
        topLeft = crossV.topLeft,
        size = crossV.size,
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
    )
    drawRoundRect(
        brush = brush,
        topLeft = crossH.topLeft,
        size = crossH.size,
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
    )
    drawRoundRect(
        color = colors.stroke,
        topLeft = crossV.topLeft,
        size = crossV.size,
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
        style = stroke
    )
    drawRoundRect(
        color = colors.stroke,
        topLeft = crossH.topLeft,
        size = crossH.size,
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
        style = stroke
    )

    // Central crown dome + wide double imperial arches
    val crownBody = Path().apply {
        moveTo(w * 0.29f, h * 0.73f)
        lineTo(w * 0.185f, h * 0.435f)
        cubicTo(w * 0.175f, h * 0.31f, w * 0.365f, h * 0.26f, w * 0.50f, h * 0.32f)
        cubicTo(w * 0.635f, h * 0.26f, w * 0.825f, h * 0.31f, w * 0.815f, h * 0.435f)
        lineTo(w * 0.71f, h * 0.73f)
        close()
    }
    drawPath(crownBody, brush, style = Fill)
    drawPath(crownBody, colors.stroke, style = stroke)

    // Center crown ridge & inner arches
    drawLine(
        color = colors.detail,
        start = Offset(w * 0.50f, h * 0.32f),
        end = Offset(w * 0.50f, h * 0.625f),
        strokeWidth = stroke.width * 0.8f,
        cap = StrokeCap.Round
    )
    val bandArc = Path().apply {
        moveTo(w * 0.305f, h * 0.655f)
        quadraticTo(w * 0.50f, h * 0.605f, w * 0.695f, h * 0.655f)
    }
    drawPath(
        bandArc,
        color = colors.detail,
        style = Stroke(width = stroke.width * 0.85f, cap = StrokeCap.Round)
    )

    drawStauntonBase(w, h, 0.66f, brush, colors, stroke)
}
