package com.mcland.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = MCLandColors.Crimson,
    onPrimary = MCLandColors.TextPrimary,
    secondary = MCLandColors.HighlightRed,
    onSecondary = MCLandColors.TextPrimary,
    background = MCLandColors.ObsidianBg,
    onBackground = MCLandColors.TextPrimary,
    surface = MCLandColors.CarbonCard,
    onSurface = MCLandColors.TextPrimary,
    surfaceVariant = MCLandColors.DeepSurface,
    onSurfaceVariant = MCLandColors.TextSecondary,
    error = MCLandColors.ErrorRed,
    outline = MCLandColors.CrimsonBorder
)

@Composable
fun MCLandLauncherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = MCLandTypography,
        content = content
    )
}
