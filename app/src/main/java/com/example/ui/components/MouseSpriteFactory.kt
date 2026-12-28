package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.game.EnemyKind
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Generates and caches crisp pixel-art color & pattern variants from the user's
 * uploaded mouse sprite (R.drawable.mouse_base), keeping its black outlines,
 * white eye sparkle, and pink ears/nose/tail/paws intact.
 */
object MouseSpriteFactory {
    private val cache = mutableMapOf<EnemyKind, ImageBitmap>()

    private data class FurStyle(
        val baseColor: Int,
        val patternColor: Int,
        val secondaryPatternColor: Int? = null,
        val pattern: FurPattern,
        val earTint: Int? = null,
    )

    private enum class FurPattern {
        SPOTS,
        STRIPES,
        SADDLE,
        CALICO,
        ROYAL_BANDS,
    }

    fun getSprite(context: Context, kind: EnemyKind): ImageBitmap {
        cache[kind]?.let { return it }

        val options = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val source = BitmapFactory.decodeResource(
            context.applicationContext.resources,
            R.drawable.mouse_base,
            options,
        )
        val styled = applyStyle(source, styleFor(kind)).asImageBitmap()
        cache[kind] = styled
        return styled
    }

    private fun styleFor(kind: EnemyKind): FurStyle = when (kind) {
        EnemyKind.SLIME_MINT -> FurStyle(
            baseColor = AndroidColor.rgb(72, 224, 168),     // Fresh mint fur
            patternColor = AndroidColor.rgb(255, 250, 224), // Cream polka spots
            pattern = FurPattern.SPOTS,
        )
        EnemyKind.SLIME_BERRY -> FurStyle(
            baseColor = AndroidColor.rgb(184, 128, 255),    // Berry lavender fur
            patternColor = AndroidColor.rgb(92, 42, 168),   // Deep grape stripes
            pattern = FurPattern.STRIPES,
        )
        EnemyKind.SLIME_LEMON -> FurStyle(
            baseColor = AndroidColor.rgb(255, 232, 102),    // Sunny lemon fur
            patternColor = AndroidColor.rgb(232, 126, 30),  // Warm orange saddle
            pattern = FurPattern.SADDLE,
        )
        EnemyKind.SLIME_CORAL -> FurStyle(
            baseColor = AndroidColor.rgb(255, 240, 222),    // Ivory calico base
            patternColor = AndroidColor.rgb(255, 102, 102), // Coral patch
            secondaryPatternColor = AndroidColor.rgb(138, 86, 44), // Cocoa patch
            pattern = FurPattern.CALICO,
        )
        EnemyKind.BOSS_KING -> FurStyle(
            baseColor = AndroidColor.rgb(92, 74, 196),      // Royal indigo-purple
            patternColor = AndroidColor.rgb(255, 212, 59),  // Golden royal stripes
            pattern = FurPattern.ROYAL_BANDS,
            earTint = AndroidColor.rgb(255, 178, 92),       // Warm golden-peach ears
        )
    }

    private fun applyStyle(source: Bitmap, style: FurStyle): Bitmap {
        val w = source.width
        val h = source.height
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        // Quantize pattern checks to chunky pixel blocks matching the sprite art scale
        val block = max(5, w / 42)

        for (y in 0 until h) {
            val ny = y.toFloat() / h
            val by = y / block
            for (x in 0 until w) {
                val idx = y * w + x
                val px = pixels[idx]
                val a = AndroidColor.alpha(px)
                if (a < 110) {
                    pixels[idx] = AndroidColor.TRANSPARENT
                    continue
                }

                val r = AndroidColor.red(px)
                val g = AndroidColor.green(px)
                val b = AndroidColor.blue(px)
                val maxC = max(r, max(g, b))
                val minC = min(r, min(g, b))
                val sat = maxC - minC
                val lum = (r * 0.299f + g * 0.587f + b * 0.114f)

                // Preserve crisp black outlines & eye pupil
                if (lum < 52f) continue

                // Preserve the white eye highlight inside the eye area
                val nx = x.toFloat() / w
                if (lum > 228f && nx in 0.15f..0.28f && ny in 0.34f..0.56f) continue

                // Detect pink areas (ears, nose, tail, paws)
                val isPink = sat > 22 && r > g + 10 && r > b + 6
                if (isPink) {
                    if (style.earTint != null && ny < 0.45f && nx in 0.20f..0.44f) {
                        val shade = (lum / 172f).coerceIn(0.65f, 1.2f)
                        pixels[idx] = scaleColor(style.earTint, shade, a)
                    }
                    continue
                }

                // Neutral gray fur pixel -> map luminance shading onto target fur color + pattern
                val isFur = sat <= 24 && lum in 52f..238f
                if (!isFur) continue

                // Preserve original 3-tone pixel shading (shadow / mid / highlight)
                val shade = (lum / 145f).coerceIn(0.62f, 1.28f)
                val bx = x / block
                val targetColor = pickPatternColor(nx, ny, bx, by, style)
                pixels[idx] = scaleColor(targetColor, shade, a)
            }
        }

        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }

    private fun pickPatternColor(
        nx: Float,
        ny: Float,
        bx: Int,
        by: Int,
        style: FurStyle,
    ): Int = when (style.pattern) {
        FurPattern.SPOTS -> {
            // Cute polka spots across the body and back
            val spot1 = distSq(nx, ny, 0.44f, 0.42f) < 0.0042f
            val spot2 = distSq(nx, ny, 0.57f, 0.58f) < 0.0036f
            val spot3 = distSq(nx, ny, 0.62f, 0.38f) < 0.0032f
            val spot4 = distSq(nx, ny, 0.35f, 0.56f) < 0.0022f
            if (spot1 || spot2 || spot3 || spot4) style.patternColor else style.baseColor
        }
        FurPattern.STRIPES -> {
            // Bold tabby stripes along the back
            val inTorso = nx in 0.30f..0.68f && ny in 0.20f..0.62f
            val stripe = ((bx + by / 2) % 4 == 0)
            if (inTorso && stripe) style.patternColor else style.baseColor
        }
        FurPattern.SADDLE -> {
            // Warm golden-orange saddle blanket over the upper back & rump
            val inSaddle = nx in 0.34f..0.69f && ny < 0.50f && (ny < 0.44f || (bx % 2 == 0))
            if (inSaddle) style.patternColor else style.baseColor
        }
        FurPattern.CALICO -> {
            // Calico bicolor patches: coral patch near shoulder, cocoa patch near back/rump
            val coralPatch = distSq(nx, ny, 0.38f, 0.40f) < 0.011f ||
                distSq(nx, ny, 0.24f, 0.22f) < 0.008f
            val cocoaPatch = distSq(nx, ny, 0.60f, 0.42f) < 0.012f ||
                distSq(nx, ny, 0.14f, 0.48f) < 0.004f
            when {
                coralPatch -> style.patternColor
                cocoaPatch -> style.secondaryPatternColor ?: style.patternColor
                else -> style.baseColor
            }
        }
        FurPattern.ROYAL_BANDS -> {
            // Diagonal royal golden bands & sparkly dots for the boss mouse
            val inBody = nx in 0.28f..0.70f && ny in 0.18f..0.72f
            val band = abs((bx + by) % 6) == 0
            val gem = distSq(nx, ny, 0.50f, 0.46f) < 0.0028f
            if ((inBody && band) || gem) style.patternColor else style.baseColor
        }
    }

    private fun distSq(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x1 - x2
        val dy = y1 - y2
        return dx * dx + dy * dy
    }

    private fun scaleColor(color: Int, shade: Float, alpha: Int): Int {
        val r = (AndroidColor.red(color) * shade).toInt().coerceIn(0, 255)
        val g = (AndroidColor.green(color) * shade).toInt().coerceIn(0, 255)
        val b = (AndroidColor.blue(color) * shade).toInt().coerceIn(0, 255)
        return AndroidColor.argb(alpha, r, g, b)
    }
}

/**
 * Renders one of the color/pattern mouse sprites with crisp nearest-neighbor pixel scaling.
 */
@Composable
fun MouseSprite(
    kind: EnemyKind,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    colorFilter: ColorFilter? = null,
) {
    val context = LocalContext.current
    val bitmap = remember(kind) { MouseSpriteFactory.getSprite(context, kind) }
    Image(
        bitmap = bitmap,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        filterQuality = FilterQuality.None,
        colorFilter = colorFilter,
        modifier = modifier,
    )
}
