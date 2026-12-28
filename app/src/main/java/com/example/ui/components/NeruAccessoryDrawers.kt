package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF1F2937)
private val Gold = Color(0xFFFFD54F)
private val GoldDark = Color(0xFFD97706)
private val PinkSoft = Color(0xFFFF9EC7)
private val PinkDeep = Color(0xFFEC4899)
private val SkyBlue = Color(0xFF38BDF8)
private val SkyDark = Color(0xFF0284C7)
private val Crimson = Color(0xFFEF4444)
private val CrimsonDark = Color(0xFFB91C1C)
private val MintLeaf = Color(0xFF34D399)
private val MintDark = Color(0xFF059669)
private val Teal = Color(0xFF2DD4BF)
private val TealDark = Color(0xFF0F766E)
private val Straw = Color(0xFFFDE047)
private val StrawDark = Color(0xFFCA8A04)
private val Navy = Color(0xFF1E3A8A)
private val Slate = Color(0xFF334155)
private val Silver = Color(0xFFE2E8F0)
private val OrangeCap = Color(0xFFFB923C)
private val OrangeDark = Color(0xFFEA580C)
private val Indigo = Color(0xFF4338CA)
private val IndigoDark = Color(0xFF312E81)

internal fun DrawScope.drawFlowerPin() {
    val sw = px(2.0f).coerceAtLeast(1.2f)
    val cx = px(70f)
    val cy = px(21f)
    val petalDist = px(6.2f)
    val petalR = px(4.6f)
    for (i in 0 until 5) {
        val a = -PI / 2.0 + i * (2.0 * PI / 5.0)
        val p = Offset(cx + (cos(a) * petalDist).toFloat(), cy + (sin(a) * petalDist).toFloat())
        drawCircle(PinkSoft, radius = petalR, center = p)
        drawCircle(Ink, radius = petalR, center = p, style = Stroke(sw))
    }
    drawCircle(Gold, radius = px(4.2f), center = Offset(cx, cy))
    drawCircle(Ink, radius = px(4.2f), center = Offset(cx, cy), style = Stroke(sw))
}

internal fun DrawScope.drawBowTie() {
    val sw = px(2.2f).coerceAtLeast(1.3f)
    val cy = px(82f)
    val left = Path().apply {
        moveTo(px(50f), cy)
        lineTo(px(33f), px(74f))
        lineTo(px(33f), px(90f))
        close()
    }
    val right = Path().apply {
        moveTo(px(50f), cy)
        lineTo(px(67f), px(74f))
        lineTo(px(67f), px(90f))
        close()
    }
    drawPath(left, Crimson)
    drawPath(left, Ink, style = Stroke(sw, join = StrokeJoin.Round))
    drawPath(right, Crimson)
    drawPath(right, Ink, style = Stroke(sw, join = StrokeJoin.Round))
    drawRoundRect(
        color = CrimsonDark,
        topLeft = Offset(px(45.5f), px(77f)),
        size = Size(px(9f), px(10f)),
        cornerRadius = CornerRadius(px(2.5f), px(2.5f)),
    )
    drawRoundRect(
        color = Ink,
        topLeft = Offset(px(45.5f), px(77f)),
        size = Size(px(9f), px(10f)),
        cornerRadius = CornerRadius(px(2.5f), px(2.5f)),
        style = Stroke(sw),
    )
}

internal fun DrawScope.drawBlueRibbon() {
    val sw = px(2.3f).coerceAtLeast(1.4f)
    rotate(degrees = -18f, pivot = Offset(px(31f), px(20f))) {
        val leftLoop = Path().apply {
            moveTo(px(31f), px(20f))
            cubicTo(px(20f), px(8f), px(15f), px(25f), px(31f), px(20f))
            close()
        }
        val rightLoop = Path().apply {
            moveTo(px(31f), px(20f))
            cubicTo(px(42f), px(8f), px(47f), px(25f), px(31f), px(20f))
            close()
        }
        val leftTail = Path().apply {
            moveTo(px(30f), px(22f))
            lineTo(px(24f), px(31f))
            lineTo(px(29f), px(28f))
            lineTo(px(31f), px(22f))
            close()
        }
        val rightTail = Path().apply {
            moveTo(px(32f), px(22f))
            lineTo(px(38f), px(31f))
            lineTo(px(33f), px(28f))
            lineTo(px(31f), px(22f))
            close()
        }
        drawPath(leftTail, SkyDark)
        drawPath(leftTail, Ink, style = Stroke(sw * 0.8f, join = StrokeJoin.Round))
        drawPath(rightTail, SkyDark)
        drawPath(rightTail, Ink, style = Stroke(sw * 0.8f, join = StrokeJoin.Round))
        drawPath(leftLoop, SkyBlue)
        drawPath(leftLoop, Ink, style = Stroke(sw, join = StrokeJoin.Round))
        drawPath(rightLoop, SkyBlue)
        drawPath(rightLoop, Ink, style = Stroke(sw, join = StrokeJoin.Round))
        drawCircle(Color.White.copy(alpha = 0.72f), radius = px(2.0f), center = Offset(px(23.5f), px(17f)))
        drawCircle(Color.White.copy(alpha = 0.72f), radius = px(2.0f), center = Offset(px(38.5f), px(17f)))
        drawCircle(SkyDark, radius = px(4.6f), center = Offset(px(31f), px(20f)))
        drawCircle(Ink, radius = px(4.6f), center = Offset(px(31f), px(20f)), style = Stroke(sw))
    }
}

internal fun DrawScope.drawCatBell() {
    val sw = px(2.2f).coerceAtLeast(1.3f)
    // Red collar arc
    drawLine(Ink, Offset(px(26f), px(77f)), Offset(px(74f), px(77f)), strokeWidth = px(7.6f), cap = StrokeCap.Round)
    drawLine(Crimson, Offset(px(26f), px(77f)), Offset(px(74f), px(77f)), strokeWidth = px(4.2f), cap = StrokeCap.Round)
    // Golden bell
    val bc = Offset(px(50f), px(85f))
    drawCircle(Gold, radius = px(8.2f), center = bc)
    drawCircle(Ink, radius = px(8.2f), center = bc, style = Stroke(sw))
    drawLine(GoldDark, Offset(px(43f), px(85f)), Offset(px(57f), px(85f)), strokeWidth = px(1.8f))
    drawCircle(Ink, radius = px(2.1f), center = Offset(px(50f), px(88.5f)))
    drawLine(Ink, Offset(px(50f), px(88.5f)), Offset(px(50f), px(92.5f)), strokeWidth = px(1.9f), cap = StrokeCap.Round)
    drawCircle(Color.White.copy(alpha = 0.8f), radius = px(1.8f), center = Offset(px(46.8f), px(81.5f)))
}

internal fun DrawScope.drawBandana() {
    val sw = px(2.3f).coerceAtLeast(1.3f)
    // Trailing knot ribbons on right
    val t1 = Path().apply {
        moveTo(px(74f), px(29f))
        lineTo(px(90f), px(24f))
        lineTo(px(86f), px(33f))
        close()
    }
    val t2 = Path().apply {
        moveTo(px(74f), px(31f))
        lineTo(px(89f), px(37f))
        lineTo(px(80f), px(40f))
        close()
    }
    drawPath(t1, CrimsonDark)
    drawPath(t1, Ink, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))
    drawPath(t2, Crimson)
    drawPath(t2, Ink, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))
    // Headband
    drawRoundRect(
        color = Crimson,
        topLeft = Offset(px(19f), px(25f)),
        size = Size(px(62f), px(8.5f)),
        cornerRadius = CornerRadius(px(4f), px(4f)),
    )
    drawRoundRect(
        color = Ink,
        topLeft = Offset(px(19f), px(25f)),
        size = Size(px(62f), px(8.5f)),
        cornerRadius = CornerRadius(px(4f), px(4f)),
        style = Stroke(sw),
    )
    // Center emblem dot
    drawCircle(Gold, radius = px(3.0f), center = Offset(px(50f), px(29.2f)))
    drawCircle(Ink, radius = px(3.0f), center = Offset(px(50f), px(29.2f)), style = Stroke(px(1.4f)))
}

internal fun DrawScope.drawBeret() {
    val sw = px(2.4f).coerceAtLeast(1.4f)
    rotate(degrees = -12f, pivot = Offset(px(48f), px(17f))) {
        drawLine(Ink, Offset(px(48f), px(8f)), Offset(px(48f), px(3.5f)), strokeWidth = px(3.2f), cap = StrokeCap.Round)
        drawOval(
            color = Teal,
            topLeft = Offset(px(21f), px(6f)),
            size = Size(px(56f), px(18f)),
        )
        drawOval(
            color = Ink,
            topLeft = Offset(px(21f), px(6f)),
            size = Size(px(56f), px(18f)),
            style = Stroke(sw),
        )
        drawRoundRect(
            color = TealDark,
            topLeft = Offset(px(27f), px(19.5f)),
            size = Size(px(44f), px(5.2f)),
            cornerRadius = CornerRadius(px(2.6f), px(2.6f)),
        )
        drawRoundRect(
            color = Ink,
            topLeft = Offset(px(27f), px(19.5f)),
            size = Size(px(44f), px(5.2f)),
            cornerRadius = CornerRadius(px(2.6f), px(2.6f)),
            style = Stroke(sw * 0.85f),
        )
        drawOval(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(px(30f), px(9f)),
            size = Size(px(16f), px(4.5f)),
        )
    }
}

internal fun DrawScope.drawStrawHat() {
    val sw = px(2.4f).coerceAtLeast(1.4f)
    // Crown dome
    val dome = Path().apply {
        moveTo(px(30f), px(20f))
        quadraticTo(px(31f), px(5f), px(50f), px(5f))
        quadraticTo(px(69f), px(5f), px(70f), px(20f))
        close()
    }
    drawPath(dome, Straw)
    drawPath(dome, Ink, style = Stroke(sw, join = StrokeJoin.Round))
    // Red ribbon band
    drawRoundRect(
        color = Crimson,
        topLeft = Offset(px(30f), px(15.5f)),
        size = Size(px(40f), px(4.8f)),
        cornerRadius = CornerRadius(px(1.5f), px(1.5f)),
    )
    drawRoundRect(
        color = Ink,
        topLeft = Offset(px(30f), px(15.5f)),
        size = Size(px(40f), px(4.8f)),
        cornerRadius = CornerRadius(px(1.5f), px(1.5f)),
        style = Stroke(sw * 0.75f),
    )
    // Wide brim
    drawOval(color = StrawDark, topLeft = Offset(px(16f), px(18f)), size = Size(px(68f), px(9f)))
    drawOval(color = Straw, topLeft = Offset(px(18f), px(18f)), size = Size(px(64f), px(7.2f)))
    drawOval(color = Ink, topLeft = Offset(px(16f), px(18f)), size = Size(px(68f), px(9f)), style = Stroke(sw))
}

internal fun DrawScope.drawHeartShades() {
    val sw = px(2.2f).coerceAtLeast(1.3f)
    drawLine(Ink, Offset(px(43f), px(47f)), Offset(px(57f), px(47f)), strokeWidth = px(3.8f), cap = StrokeCap.Round)
    drawLine(PinkSoft, Offset(px(43f), px(47f)), Offset(px(57f), px(47f)), strokeWidth = px(1.8f), cap = StrokeCap.Round)
    drawHeartLens(px(33f), px(50f), px(12.5f), sw)
    drawHeartLens(px(67f), px(50f), px(12.5f), sw)
}

private fun DrawScope.drawHeartLens(cx: Float, cy: Float, r: Float, sw: Float) {
    val path = Path().apply {
        moveTo(cx, cy + r * 0.92f)
        cubicTo(cx - r * 1.45f, cy + r * 0.1f, cx - r * 1.25f, cy - r * 1.15f, cx, cy - r * 0.42f)
        cubicTo(cx + r * 1.25f, cy - r * 1.15f, cx + r * 1.45f, cy + r * 0.1f, cx, cy + r * 0.92f)
        close()
    }
    drawPath(path, PinkDeep)
    drawPath(path, Ink, style = Stroke(sw, join = StrokeJoin.Round))
    drawCircle(Color.White.copy(alpha = 0.65f), radius = r * 0.19f, center = Offset(cx - r * 0.42f, cy - r * 0.34f))
}

internal fun DrawScope.drawLeafHat() {
    val sw = px(2.3f).coerceAtLeast(1.3f)
    drawLine(Ink, Offset(px(50f), px(10f)), Offset(px(54f), px(3f)), strokeWidth = px(4.0f), cap = StrokeCap.Round)
    drawLine(MintDark, Offset(px(50f), px(10f)), Offset(px(54f), px(3f)), strokeWidth = px(2.0f), cap = StrokeCap.Round)
    val leaf = Path().apply {
        moveTo(px(22f), px(20f))
        quadraticTo(px(50f), px(-2f), px(78f), px(20f))
        quadraticTo(px(50f), px(27f), px(22f), px(20f))
        close()
    }
    drawPath(leaf, MintLeaf)
    drawPath(leaf, Ink, style = Stroke(sw, join = StrokeJoin.Round))
    drawLine(MintDark, Offset(px(50f), px(9f)), Offset(px(50f), px(22f)), strokeWidth = px(1.8f), cap = StrokeCap.Round)
    drawLine(MintDark, Offset(px(50f), px(15f)), Offset(px(36f), px(18f)), strokeWidth = px(1.4f), cap = StrokeCap.Round)
    drawLine(MintDark, Offset(px(50f), px(15f)), Offset(px(64f), px(18f)), strokeWidth = px(1.4f), cap = StrokeCap.Round)
}

internal fun DrawScope.drawHalo() {
    val sw = px(2.2f).coerceAtLeast(1.2f)
    drawOval(
        color = Gold.copy(alpha = 0.35f),
        topLeft = Offset(px(24f), px(1f)),
        size = Size(px(52f), px(13f)),
    )
    drawOval(
        color = Ink,
        topLeft = Offset(px(28f), px(3.5f)),
        size = Size(px(44f), px(8.5f)),
        style = Stroke(px(5.2f)),
    )
    drawOval(
        color = Gold,
        topLeft = Offset(px(28f), px(3.5f)),
        size = Size(px(44f), px(8.5f)),
        style = Stroke(px(2.8f)),
    )
    drawCircle(Color.White.copy(alpha = 0.9f), radius = px(1.7f), center = Offset(px(36f), px(5.2f)))
    drawCircle(Color.White.copy(alpha = 0.9f), radius = px(1.2f), center = Offset(px(63f), px(4.5f)))
}

internal fun DrawScope.drawCap() {
    val sw = px(2.4f).coerceAtLeast(1.4f)
    val dome = Path().apply {
        moveTo(px(26f), px(21f))
        quadraticTo(px(28f), px(4f), px(50f), px(4f))
        quadraticTo(px(72f), px(4f), px(74f), px(21f))
        close()
    }
    drawPath(dome, OrangeCap)
    drawPath(dome, Ink, style = Stroke(sw, join = StrokeJoin.Round))
    drawCircle(Gold, radius = px(2.6f), center = Offset(px(50f), px(4f)))
    drawCircle(Ink, radius = px(2.6f), center = Offset(px(50f), px(4f)), style = Stroke(sw * 0.7f))
    // Visor pointing right
    val visor = Path().apply {
        moveTo(px(34f), px(21f))
        quadraticTo(px(62f), px(18f), px(84f), px(24f))
        quadraticTo(px(62f), px(28f), px(32f), px(24f))
        close()
    }
    drawPath(visor, OrangeDark)
    drawPath(visor, Ink, style = Stroke(sw, join = StrokeJoin.Round))
    drawCircle(Color.White, radius = px(4.2f), center = Offset(px(50f), px(13f)))
    drawCircle(Ink, radius = px(4.2f), center = Offset(px(50f), px(13f)), style = Stroke(px(1.5f)))
}

internal fun DrawScope.drawMonocle() {
    val sw = px(2.2f).coerceAtLeast(1.3f)
    val c = Offset(px(67f), px(49f))
    val r = px(12.0f)
    drawCircle(Color.White.copy(alpha = 0.25f), radius = r, center = c)
    // Chain curving down right cheek
    val chain = Path().apply {
        moveTo(px(79f), px(52f))
        quadraticTo(px(85f), px(68f), px(78f), px(80f))
    }
    drawPath(chain, Ink, style = Stroke(px(3.2f), cap = StrokeCap.Round))
    drawPath(chain, Gold, style = Stroke(px(1.6f), cap = StrokeCap.Round))
    drawCircle(Ink, radius = r, center = c, style = Stroke(px(4.2f)))
    drawCircle(Gold, radius = r, center = c, style = Stroke(px(2.2f)))
    drawLine(Color.White.copy(alpha = 0.85f), Offset(px(60.5f), px(44f)), Offset(px(64.5f), px(40.5f)), strokeWidth = px(2.0f), cap = StrokeCap.Round)
}

internal fun DrawScope.drawBunnyEars() {
    val sw = px(2.3f).coerceAtLeast(1.3f)
    // Left bunny ear
    rotate(degrees = -12f, pivot = Offset(px(36f), px(20f))) {
        drawOval(Color.White, topLeft = Offset(px(29f), px(-2f)), size = Size(px(14f), px(24f)))
        drawOval(PinkSoft, topLeft = Offset(px(32.5f), px(2.5f)), size = Size(px(7f), px(16f)))
        drawOval(Ink, topLeft = Offset(px(29f), px(-2f)), size = Size(px(14f), px(24f)), style = Stroke(sw))
    }
    // Right bunny ear
    rotate(degrees = 12f, pivot = Offset(px(64f), px(20f))) {
        drawOval(Color.White, topLeft = Offset(px(57f), px(-2f)), size = Size(px(14f), px(24f)))
        drawOval(PinkSoft, topLeft = Offset(px(60.5f), px(2.5f)), size = Size(px(7f), px(16f)))
        drawOval(Ink, topLeft = Offset(px(57f), px(-2f)), size = Size(px(14f), px(24f)), style = Stroke(sw))
    }
    // Headband arch
    drawRoundRect(PinkDeep, topLeft = Offset(px(27f), px(19f)), size = Size(px(46f), px(4.5f)), cornerRadius = CornerRadius(px(2.2f), px(2.2f)))
    drawRoundRect(Ink, topLeft = Offset(px(27f), px(19f)), size = Size(px(46f), px(4.5f)), cornerRadius = CornerRadius(px(2.2f), px(2.2f)), style = Stroke(sw * 0.75f))
}

internal fun DrawScope.drawGradCap() {
    val sw = px(2.2f).coerceAtLeast(1.3f)
    // Cap base
    drawRoundRect(Slate, topLeft = Offset(px(32f), px(15f)), size = Size(px(36f), px(9f)), cornerRadius = CornerRadius(px(2.5f), px(2.5f)))
    drawRoundRect(Ink, topLeft = Offset(px(32f), px(15f)), size = Size(px(36f), px(9f)), cornerRadius = CornerRadius(px(2.5f), px(2.5f)), style = Stroke(sw))
    // Flat diamond top board
    val board = Path().apply {
        moveTo(px(50f), px(3f))
        lineTo(px(82f), px(12f))
        lineTo(px(50f), px(21f))
        lineTo(px(18f), px(12f))
        close()
    }
    drawPath(board, Slate)
    drawPath(board, Ink, style = Stroke(sw, join = StrokeJoin.Round))
    // Gold tassel
    drawLine(Ink, Offset(px(50f), px(12f)), Offset(px(76f), px(15f)), strokeWidth = px(3.0f), cap = StrokeCap.Round)
    drawLine(Gold, Offset(px(50f), px(12f)), Offset(px(76f), px(15f)), strokeWidth = px(1.6f), cap = StrokeCap.Round)
    drawLine(Ink, Offset(px(76f), px(15f)), Offset(px(77f), px(29f)), strokeWidth = px(3.2f), cap = StrokeCap.Round)
    drawLine(Gold, Offset(px(76f), px(15f)), Offset(px(77f), px(29f)), strokeWidth = px(1.8f), cap = StrokeCap.Round)
    drawCircle(Gold, radius = px(2.4f), center = Offset(px(50f), px(12f)))
}

internal fun DrawScope.drawHeadphones() {
    val sw = px(2.3f).coerceAtLeast(1.3f)
    // Arch over top
    val arch = Path().apply {
        moveTo(px(14f), px(49f))
        cubicTo(px(14f), px(2f), px(86f), px(2f), px(86f), px(49f))
    }
    drawPath(arch, Ink, style = Stroke(px(7.4f), cap = StrokeCap.Round))
    drawPath(arch, SkyBlue, style = Stroke(px(3.8f), cap = StrokeCap.Round))
    // Left & right ear cups
    drawRoundRect(SkyDark, topLeft = Offset(px(6f), px(38f)), size = Size(px(14f), px(24f)), cornerRadius = CornerRadius(px(6f), px(6f)))
    drawRoundRect(Ink, topLeft = Offset(px(6f), px(38f)), size = Size(px(14f), px(24f)), cornerRadius = CornerRadius(px(6f), px(6f)), style = Stroke(sw))
    drawRoundRect(SkyDark, topLeft = Offset(px(80f), px(38f)), size = Size(px(14f), px(24f)), cornerRadius = CornerRadius(px(6f), px(6f)))
    drawRoundRect(Ink, topLeft = Offset(px(80f), px(38f)), size = Size(px(14f), px(24f)), cornerRadius = CornerRadius(px(6f), px(6f)), style = Stroke(sw))
    drawCircle(SkyBlue, radius = px(3.0f), center = Offset(px(13f), px(50f)))
    drawCircle(SkyBlue, radius = px(3.0f), center = Offset(px(87f), px(50f)))
}

internal fun DrawScope.drawChefHat() {
    val sw = px(2.2f).coerceAtLeast(1.3f)
    // Puffy top clouds
    drawCircle(Color.White, radius = px(10.5f), center = Offset(px(36f), px(12f)))
    drawCircle(Color.White, radius = px(10.5f), center = Offset(px(64f), px(12f)))
    drawCircle(Color.White, radius = px(12f), center = Offset(px(50f), px(8f)))
    drawCircle(Ink, radius = px(10.5f), center = Offset(px(36f), px(12f)), style = Stroke(sw))
    drawCircle(Ink, radius = px(10.5f), center = Offset(px(64f), px(12f)), style = Stroke(sw))
    drawCircle(Ink, radius = px(12f), center = Offset(px(50f), px(8f)), style = Stroke(sw))
    // Smooth inner fill over overlaps
    drawCircle(Color.White, radius = px(9.5f), center = Offset(px(36f), px(12f)))
    drawCircle(Color.White, radius = px(9.5f), center = Offset(px(64f), px(12f)))
    drawCircle(Color.White, radius = px(11f), center = Offset(px(50f), px(8f)))
    // Band
    drawRoundRect(Color.White, topLeft = Offset(px(31f), px(15.5f)), size = Size(px(38f), px(8.5f)), cornerRadius = CornerRadius(px(2.5f), px(2.5f)))
    drawRoundRect(Ink, topLeft = Offset(px(31f), px(15.5f)), size = Size(px(38f), px(8.5f)), cornerRadius = CornerRadius(px(2.5f), px(2.5f)), style = Stroke(sw))
}

internal fun DrawScope.drawNinjaScarf() {
    val sw = px(2.2f).coerceAtLeast(1.3f)
    // Fluttering tail to the right
    val tail = Path().apply {
        moveTo(px(66f), px(79f))
        lineTo(px(95f), px(72f))
        lineTo(px(88f), px(84f))
        lineTo(px(96f), px(93f))
        lineTo(px(65f), px(87f))
        close()
    }
    drawPath(tail, CrimsonDark)
    drawPath(tail, Ink, style = Stroke(sw, join = StrokeJoin.Round))
    // Wrap collar
    drawRoundRect(Crimson, topLeft = Offset(px(24f), px(75f)), size = Size(px(52f), px(11f)), cornerRadius = CornerRadius(px(5f), px(5f)))
    drawRoundRect(Ink, topLeft = Offset(px(24f), px(75f)), size = Size(px(52f), px(11f)), cornerRadius = CornerRadius(px(5f), px(5f)), style = Stroke(sw))
    drawLine(Color.White.copy(alpha = 0.4f), Offset(px(30f), px(78.5f)), Offset(px(58f), px(78.5f)), strokeWidth = px(1.8f), cap = StrokeCap.Round)
}

internal fun DrawScope.drawPirateHat() {
    val sw = px(2.4f).coerceAtLeast(1.4f)
    val brim = Path().apply {
        moveTo(px(14f), px(22f))
        quadraticTo(px(32f), px(2f), px(50f), px(3f))
        quadraticTo(px(68f), px(2f), px(86f), px(22f))
        quadraticTo(px(50f), px(28f), px(14f), px(22f))
        close()
    }
    drawPath(brim, Navy)
    drawPath(brim, Ink, style = Stroke(sw, join = StrokeJoin.Round))
    // Gold trim arc
    val trim = Path().apply {
        moveTo(px(19f), px(21f))
        quadraticTo(px(50f), px(25.5f), px(81f), px(21f))
    }
    drawPath(trim, Gold, style = Stroke(px(2.4f), cap = StrokeCap.Round))
    // Emblem star/crossbone badge
    drawCircle(Color.White, radius = px(4.8f), center = Offset(px(50f), px(13.5f)))
    drawCircle(Ink, radius = px(4.8f), center = Offset(px(50f), px(13.5f)), style = Stroke(px(1.4f)))
    drawCircle(Ink, radius = px(1.1f), center = Offset(px(48.3f), px(13f)))
    drawCircle(Ink, radius = px(1.1f), center = Offset(px(51.7f), px(13f)))
}

internal fun DrawScope.drawTiara() {
    val sw = px(2.1f).coerceAtLeast(1.3f)
    val p = Path().apply {
        moveTo(px(30f), px(22f))
        lineTo(px(35f), px(12f))
        lineTo(px(43f), px(17f))
        lineTo(px(50f), px(5f))
        lineTo(px(57f), px(17f))
        lineTo(px(65f), px(12f))
        lineTo(px(70f), px(22f))
        close()
    }
    drawPath(p, Silver)
    drawPath(p, Ink, style = Stroke(sw, join = StrokeJoin.Round))
    // Pink heart-like jewels
    drawCircle(PinkDeep, radius = px(3.0f), center = Offset(px(50f), px(16f)))
    drawCircle(PinkSoft, radius = px(2.0f), center = Offset(px(38f), px(18.5f)))
    drawCircle(PinkSoft, radius = px(2.0f), center = Offset(px(62f), px(18.5f)))
    drawCircle(Color.White, radius = px(1.6f), center = Offset(px(50f), px(5f)))
}

internal fun DrawScope.drawStarCrown() {
    val sw = px(2.4f).coerceAtLeast(1.4f)
    val crown = Path().apply {
        moveTo(px(30f), px(22f))
        lineTo(px(28f), px(7f))
        lineTo(px(41f), px(13f))
        lineTo(px(50f), px(2f))
        lineTo(px(59f), px(13f))
        lineTo(px(72f), px(7f))
        lineTo(px(70f), px(22f))
        close()
    }
    drawPath(crown, Indigo)
    drawPath(crown, Ink, style = Stroke(sw, join = StrokeJoin.Round))
    drawRoundRect(IndigoDark, topLeft = Offset(px(30f), px(17.5f)), size = Size(px(40f), px(5.2f)), cornerRadius = CornerRadius(px(2f), px(2f)))
    drawRoundRect(Ink, topLeft = Offset(px(30f), px(17.5f)), size = Size(px(40f), px(5.2f)), cornerRadius = CornerRadius(px(2f), px(2f)), style = Stroke(sw * 0.8f))
    // Shining stars on tips and center
    drawMiniStar(Offset(px(50f), px(12f)), px(5.2f), px(2.3f), Gold)
    drawCircle(Gold, radius = px(2.4f), center = Offset(px(28f), px(7f)))
    drawCircle(Gold, radius = px(2.8f), center = Offset(px(50f), px(2f)))
    drawCircle(Gold, radius = px(2.4f), center = Offset(px(72f), px(7f)))
    drawCircle(SkyBlue, radius = px(1.8f), center = Offset(px(39f), px(20f)))
    drawCircle(SkyBlue, radius = px(1.8f), center = Offset(px(61f), px(20f)))
}

private fun DrawScope.drawMiniStar(center: Offset, outerR: Float, innerR: Float, color: Color) {
    val path = Path().apply {
        for (i in 0 until 10) {
            val a = -PI / 2.0 + i * (PI / 5.0)
            val r = if (i % 2 == 0) outerR else innerR
            val x = center.x + (cos(a) * r).toFloat()
            val y = center.y + (sin(a) * r).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(path, color)
}
