package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import com.example.R
import com.example.game.NeruAccessory
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val InkOutline = Color(0xFF1F2937)
private val RibbonPink = Color(0xFFFF69B4)
private val RibbonPinkDark = Color(0xFFDB2777)
private val GoldBright = Color(0xFFFFD54F)
private val GoldDeep = Color(0xFFD97706)
private val SproutLeaf = Color(0xFF34D399)
private val SproutStem = Color(0xFF059669)
private val ShadesLens = Color(0xFF1E293B)
private val HatPurple = Color(0xFF7C3AED)
private val HatPurpleDark = Color(0xFF4C1D95)
private val RubyJewel = Color(0xFFEF4444)
private val SapphireJewel = Color(0xFF38BDF8)

/**
 * Renders the user's pixel-art cat mascot cleanly with nearest-neighbor scaling
 * and an optional proportional vector dress-up accessory overlay (0..100 coordinate space).
 */
@Composable
fun NeruCatSprite(
    contentDescription: String?,
    modifier: Modifier = Modifier,
    accessory: NeruAccessory = NeruAccessory.NONE,
) {
    val bitmap = ImageBitmap.imageResource(id = R.drawable.neru_cat)
    Box(
        modifier = modifier.aspectRatio(1f),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            filterQuality = FilterQuality.None,
            modifier = Modifier.fillMaxSize(),
        )
        if (accessory != NeruAccessory.NONE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (accessory) {
                    NeruAccessory.NONE -> Unit
                    NeruAccessory.RIBBON -> drawPinkRibbon()
                    NeruAccessory.FLOWER_PIN -> drawFlowerPin()
                    NeruAccessory.BOW_TIE -> drawBowTie()
                    NeruAccessory.BLUE_RIBBON -> drawBlueRibbon()
                    NeruAccessory.CAT_BELL -> drawCatBell()
                    NeruAccessory.SPROUT -> drawSprout()
                    NeruAccessory.GLASSES -> drawTeacherGlasses()
                    NeruAccessory.BANDANA -> drawBandana()
                    NeruAccessory.BERET -> drawBeret()
                    NeruAccessory.STRAW_HAT -> drawStrawHat()
                    NeruAccessory.HEART_SHADES -> drawHeartShades()
                    NeruAccessory.LEAF_HAT -> drawLeafHat()
                    NeruAccessory.HALO -> drawHalo()
                    NeruAccessory.CAP -> drawCap()
                    NeruAccessory.MONOCLE -> drawMonocle()
                    NeruAccessory.BUNNY_EARS -> drawBunnyEars()
                    NeruAccessory.STAR_SHADES -> drawStarShades()
                    NeruAccessory.GRAD_CAP -> drawGradCap()
                    NeruAccessory.HEADPHONES -> drawHeadphones()
                    NeruAccessory.CROWN -> drawCrown()
                    NeruAccessory.CHEF_HAT -> drawChefHat()
                    NeruAccessory.NINJA_SCARF -> drawNinjaScarf()
                    NeruAccessory.PIRATE_HAT -> drawPirateHat()
                    NeruAccessory.TIARA -> drawTiara()
                    NeruAccessory.STAR_CROWN -> drawStarCrown()
                    NeruAccessory.MASTER_HAT -> drawMasterHat()
                }
            }
        }
    }
}

internal fun DrawScope.px(v: Float): Float = size.minDimension * (v / 100f)

private fun DrawScope.drawPinkRibbon() {
    val strokeW = px(2.3f).coerceAtLeast(1.4f)
    rotate(degrees = 18f, pivot = Offset(px(69f), px(20f))) {
        val leftLoop = Path().apply {
            moveTo(px(69f), px(20f))
            cubicTo(px(58f), px(8f), px(53f), px(25f), px(69f), px(20f))
            close()
        }
        val rightLoop = Path().apply {
            moveTo(px(69f), px(20f))
            cubicTo(px(80f), px(8f), px(85f), px(25f), px(69f), px(20f))
            close()
        }
        val leftTail = Path().apply {
            moveTo(px(68f), px(22f))
            lineTo(px(62f), px(31f))
            lineTo(px(67f), px(28f))
            lineTo(px(69f), px(22f))
            close()
        }
        val rightTail = Path().apply {
            moveTo(px(70f), px(22f))
            lineTo(px(76f), px(31f))
            lineTo(px(71f), px(28f))
            lineTo(px(69f), px(22f))
            close()
        }
        drawPath(leftTail, RibbonPinkDark)
        drawPath(leftTail, InkOutline, style = Stroke(strokeW * 0.8f, join = StrokeJoin.Round))
        drawPath(rightTail, RibbonPinkDark)
        drawPath(rightTail, InkOutline, style = Stroke(strokeW * 0.8f, join = StrokeJoin.Round))

        drawPath(leftLoop, RibbonPink)
        drawPath(leftLoop, InkOutline, style = Stroke(strokeW, join = StrokeJoin.Round))
        drawPath(rightLoop, RibbonPink)
        drawPath(rightLoop, InkOutline, style = Stroke(strokeW, join = StrokeJoin.Round))

        // Shine dots on bow loops
        drawCircle(Color.White.copy(alpha = 0.72f), radius = px(2.0f), center = Offset(px(61.5f), px(17f)))
        drawCircle(Color.White.copy(alpha = 0.72f), radius = px(2.0f), center = Offset(px(76.5f), px(17f)))

        // Center knot
        drawCircle(RibbonPinkDark, radius = px(4.6f), center = Offset(px(69f), px(20f)))
        drawCircle(InkOutline, radius = px(4.6f), center = Offset(px(69f), px(20f)), style = Stroke(strokeW))
    }
}

private fun DrawScope.drawTeacherGlasses() {
    val rimOuter = px(3.8f).coerceAtLeast(2f)
    val rimInner = px(2.0f).coerceAtLeast(1.2f)
    val leftCenter = Offset(px(33f), px(49f))
    val rightCenter = Offset(px(67f), px(49f))
    val r = px(11.5f)

    // Subtle lens tint
    drawCircle(Color.White.copy(alpha = 0.22f), radius = r, center = leftCenter)
    drawCircle(Color.White.copy(alpha = 0.22f), radius = r, center = rightCenter)

    // Bridge
    drawLine(InkOutline, Offset(px(44.5f), px(47.5f)), Offset(px(55.5f), px(47.5f)), strokeWidth = rimOuter, cap = StrokeCap.Round)
    drawLine(GoldBright, Offset(px(44.5f), px(47.5f)), Offset(px(55.5f), px(47.5f)), strokeWidth = rimInner, cap = StrokeCap.Round)

    // Side temples
    drawLine(InkOutline, Offset(px(16f), px(44f)), Offset(px(22f), px(47.5f)), strokeWidth = rimOuter * 0.85f, cap = StrokeCap.Round)
    drawLine(InkOutline, Offset(px(84f), px(44f)), Offset(px(78f), px(47.5f)), strokeWidth = rimOuter * 0.85f, cap = StrokeCap.Round)

    // Rims
    drawCircle(InkOutline, radius = r, center = leftCenter, style = Stroke(rimOuter))
    drawCircle(GoldBright, radius = r, center = leftCenter, style = Stroke(rimInner))
    drawCircle(InkOutline, radius = r, center = rightCenter, style = Stroke(rimOuter))
    drawCircle(GoldBright, radius = r, center = rightCenter, style = Stroke(rimInner))

    // Cute lens gleams
    drawLine(Color.White.copy(alpha = 0.85f), Offset(px(26.5f), px(44f)), Offset(px(30f), px(40.5f)), strokeWidth = px(2.0f), cap = StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.85f), Offset(px(60.5f), px(44f)), Offset(px(64f), px(40.5f)), strokeWidth = px(2.0f), cap = StrokeCap.Round)
}

private fun DrawScope.drawSprout() {
    val strokeW = px(2.4f).coerceAtLeast(1.4f)
    // Stem
    val stem = Path().apply {
        moveTo(px(50f), px(21f))
        quadraticTo(px(48f), px(13f), px(50f), px(9f))
    }
    drawPath(stem, InkOutline, style = Stroke(px(4.8f), cap = StrokeCap.Round))
    drawPath(stem, SproutStem, style = Stroke(px(2.6f), cap = StrokeCap.Round))

    // Left leaf
    val leftLeaf = Path().apply {
        moveTo(px(50f), px(12f))
        cubicTo(px(41f), px(2f), px(31f), px(9f), px(39f), px(15f))
        cubicTo(px(43f), px(18f), px(48f), px(15f), px(50f), px(12f))
        close()
    }
    // Right leaf
    val rightLeaf = Path().apply {
        moveTo(px(50f), px(12f))
        cubicTo(px(59f), px(2f), px(69f), px(9f), px(61f), px(15f))
        cubicTo(px(57f), px(18f), px(52f), px(15f), px(50f), px(12f))
        close()
    }
    drawPath(leftLeaf, SproutLeaf)
    drawPath(leftLeaf, InkOutline, style = Stroke(strokeW, join = StrokeJoin.Round))
    drawPath(rightLeaf, SproutLeaf)
    drawPath(rightLeaf, InkOutline, style = Stroke(strokeW, join = StrokeJoin.Round))

    drawLine(Color.White.copy(alpha = 0.65f), Offset(px(42f), px(9.5f)), Offset(px(46f), px(11.5f)), strokeWidth = px(1.5f), cap = StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.65f), Offset(px(58f), px(9.5f)), Offset(px(54f), px(11.5f)), strokeWidth = px(1.5f), cap = StrokeCap.Round)
}

private fun DrawScope.drawStarShades() {
    val strokeW = px(2.4f).coerceAtLeast(1.4f)
    // Bridge
    drawLine(InkOutline, Offset(px(42f), px(47f)), Offset(px(58f), px(47f)), strokeWidth = px(4.2f), cap = StrokeCap.Round)
    drawLine(GoldBright, Offset(px(42f), px(47f)), Offset(px(58f), px(47f)), strokeWidth = px(2.0f), cap = StrokeCap.Round)

    drawStarLens(center = Offset(px(33f), px(49f)), outerR = px(16.5f), innerR = px(8.8f), strokeW = strokeW)
    drawStarLens(center = Offset(px(67f), px(49f)), outerR = px(16.5f), innerR = px(8.8f), strokeW = strokeW)
}

private fun DrawScope.drawStarLens(
    center: Offset,
    outerR: Float,
    innerR: Float,
    strokeW: Float,
) {
    val starPath = Path().apply {
        for (i in 0 until 10) {
            val angle = -PI / 2.0 + i * (PI / 5.0)
            val r = if (i % 2 == 0) outerR else innerR
            val x = center.x + (cos(angle) * r).toFloat()
            val y = center.y + (sin(angle) * r).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(starPath, GoldBright)
    drawPath(starPath, InkOutline, style = Stroke(strokeW * 1.15f, join = StrokeJoin.Round))

    val innerStar = Path().apply {
        for (i in 0 until 10) {
            val angle = -PI / 2.0 + i * (PI / 5.0)
            val r = (if (i % 2 == 0) outerR else innerR) * 0.72f
            val x = center.x + (cos(angle) * r).toFloat()
            val y = center.y + (sin(angle) * r).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(innerStar, ShadesLens)
    drawLine(
        Color.White.copy(alpha = 0.75f),
        Offset(center.x - outerR * 0.34f, center.y - outerR * 0.14f),
        Offset(center.x - outerR * 0.08f, center.y - outerR * 0.34f),
        strokeWidth = px(2.0f),
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawCrown() {
    val strokeW = px(2.6f).coerceAtLeast(1.5f)
    val crownPath = Path().apply {
        moveTo(px(33f), px(22f))
        lineTo(px(31f), px(8f))
        lineTo(px(42f), px(14f))
        lineTo(px(50f), px(3f))
        lineTo(px(58f), px(14f))
        lineTo(px(69f), px(8f))
        lineTo(px(67f), px(22f))
        close()
    }
    drawPath(crownPath, GoldBright)
    drawPath(crownPath, InkOutline, style = Stroke(strokeW, join = StrokeJoin.Round))

    // Crown bottom band
    drawRoundRect(
        color = GoldDeep,
        topLeft = Offset(px(33f), px(17.5f)),
        size = Size(px(34f), px(5.2f)),
        cornerRadius = CornerRadius(px(2f), px(2f)),
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(px(33f), px(17.5f)),
        size = Size(px(34f), px(5.2f)),
        cornerRadius = CornerRadius(px(2f), px(2f)),
        style = Stroke(strokeW * 0.85f),
    )

    // Tips & jewels
    drawCircle(GoldBright, radius = px(2.4f), center = Offset(px(31f), px(7.5f)))
    drawCircle(InkOutline, radius = px(2.4f), center = Offset(px(31f), px(7.5f)), style = Stroke(strokeW * 0.7f))
    drawCircle(GoldBright, radius = px(2.7f), center = Offset(px(50f), px(3f)))
    drawCircle(InkOutline, radius = px(2.7f), center = Offset(px(50f), px(3f)), style = Stroke(strokeW * 0.7f))
    drawCircle(GoldBright, radius = px(2.4f), center = Offset(px(69f), px(7.5f)))
    drawCircle(InkOutline, radius = px(2.4f), center = Offset(px(69f), px(7.5f)), style = Stroke(strokeW * 0.7f))

    drawCircle(RubyJewel, radius = px(2.5f), center = Offset(px(50f), px(20f)))
    drawCircle(SapphireJewel, radius = px(1.9f), center = Offset(px(40f), px(20f)))
    drawCircle(SapphireJewel, radius = px(1.9f), center = Offset(px(60f), px(20f)))
}

private fun DrawScope.drawMasterHat() {
    val strokeW = px(2.6f).coerceAtLeast(1.5f)
    // Hat cone
    val cone = Path().apply {
        moveTo(px(31f), px(20f))
        quadraticTo(px(38f), px(5f), px(57f), px(2f))
        quadraticTo(px(58f), px(10f), px(69f), px(20f))
        close()
    }
    drawPath(cone, HatPurple)
    drawPath(cone, InkOutline, style = Stroke(strokeW, join = StrokeJoin.Round))

    // Gold band
    drawRoundRect(
        color = GoldBright,
        topLeft = Offset(px(31.5f), px(15.5f)),
        size = Size(px(37f), px(4.8f)),
        cornerRadius = CornerRadius(px(2f), px(2f)),
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(px(31.5f), px(15.5f)),
        size = Size(px(37f), px(4.8f)),
        cornerRadius = CornerRadius(px(2f), px(2f)),
        style = Stroke(strokeW * 0.8f),
    )

    // Wide brim
    drawOval(
        color = HatPurpleDark,
        topLeft = Offset(px(20f), px(16.5f)),
        size = Size(px(60f), px(9f)),
    )
    drawOval(
        color = InkOutline,
        topLeft = Offset(px(20f), px(16.5f)),
        size = Size(px(60f), px(9f)),
        style = Stroke(strokeW),
    )

    // Decorative gold dots / stars
    drawCircle(GoldBright, radius = px(2.1f), center = Offset(px(45f), px(11.5f)))
    drawCircle(GoldBright, radius = px(1.5f), center = Offset(px(54f), px(9.5f)))
    drawCircle(Color.White.copy(alpha = 0.85f), radius = px(1.3f), center = Offset(px(57f), px(3.5f)))
}
