package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FortressDarkColors = darkColorScheme(
    primary = GoldAmber,
    onPrimary = FortressDeepNavy,
    primaryContainer = GoldDeep,
    onPrimaryContainer = GoldBright,
    secondary = DiamondCyan,
    onSecondary = FortressDeepNavy,
    secondaryContainer = DiamondDeep,
    onSecondaryContainer = SlateText,
    tertiary = EmeraldLawn,
    onTertiary = FortressDeepNavy,
    background = FortressBgDark,
    onBackground = SlateText,
    surface = FortressPanelBg,
    onSurface = SlateText,
    surfaceVariant = FortressPanelElevated,
    onSurfaceVariant = MutedSlate,
    outline = FortressBorderSteel,
    outlineVariant = FortressBorderLight,
    error = DangerRed,
    onError = SlateText
)

val FortressShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun LastFortressTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FortressDarkColors,
        typography = AppTypography,
        shapes = FortressShapes,
        content = content
    )
}
