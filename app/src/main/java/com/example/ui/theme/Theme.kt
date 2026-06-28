package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FitFusionColorScheme = darkColorScheme(
    primary = NeonGreen,
    secondary = AccentGreen,
    tertiary = ElectricBlue,
    background = DarkBackground,
    surface = SurfaceCard,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = PureWhite,
    onSurface = OffWhite,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextGray,
    outline = GlassBorder
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FitFusionColorScheme,
        typography = Typography,
        content = content
    )
}
