package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val DhakaDarkColorScheme = darkColorScheme(
    primary = EmeraldBright,
    onPrimary = AsphaltBg,
    primaryContainer = EmeraldPrimary,
    onPrimaryContainer = TextPrimary,
    secondary = CoinGold,
    onSecondary = AsphaltBg,
    secondaryContainer = ColorTokens.GoldContainer,
    onSecondaryContainer = CoinGoldLight,
    tertiary = SignalRed,
    onTertiary = TextPrimary,
    background = AsphaltBg,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceOutline,
    error = SignalRed,
    onError = TextPrimary,
)

private object ColorTokens {
    val GoldContainer = androidx.compose.ui.graphics.Color(0xFF3E3000)
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DhakaDarkColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content,
    )
}
