package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KukuLightColorScheme = lightColorScheme(
    primary = HeroBlue,
    onPrimary = CardWhite,
    primaryContainer = SoftSky,
    onPrimaryContainer = InkNavy,
    secondary = BurstOrange,
    onSecondary = CardWhite,
    secondaryContainer = SoftGold,
    onSecondaryContainer = InkNavy,
    tertiary = MintGreen,
    onTertiary = CardWhite,
    tertiaryContainer = SoftMint,
    onTertiaryContainer = InkNavy,
    background = DeckCream,
    onBackground = InkNavy,
    surface = CardWhite,
    onSurface = InkNavy,
    surfaceVariant = GaugeTrack,
    onSurfaceVariant = InkMuted,
    error = CoralRed,
    onError = CardWhite,
    errorContainer = SoftPeach,
    onErrorContainer = CoralRedDark,
    outline = CardBorder,
)

private val KukuShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun KukuBurstTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KukuLightColorScheme,
        typography = KukuTypography,
        shapes = KukuShapes,
        content = content,
    )
}
