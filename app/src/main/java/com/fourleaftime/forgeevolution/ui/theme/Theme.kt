package com.fourleaftime.forgeevolution.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val ForgeDarkColorScheme = darkColorScheme(
    primary = DarkForgeColors.primaryAccent,
    onPrimary = DarkForgeColors.onPrimaryAccent,
    primaryContainer = DarkForgeColors.primaryContainer,
    onPrimaryContainer = DarkForgeColors.iconTintActive,
    secondary = DarkForgeColors.cyanAccent,
    onSecondary = Color(0xFF061B26),
    secondaryContainer = DarkForgeColors.cyanContainer,
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = DarkForgeColors.emerald,
    onTertiary = Color(0xFF042210),
    tertiaryContainer = DarkForgeColors.emeraldContainer,
    onTertiaryContainer = Color(0xFF86EFAC),
    background = DarkForgeColors.background,
    onBackground = DarkForgeColors.textPrimary,
    surface = DarkForgeColors.background,
    onSurface = DarkForgeColors.textPrimary,
    surfaceVariant = DarkForgeColors.cardBackground,
    onSurfaceVariant = DarkForgeColors.textSecondary,
    surfaceContainerLowest = DarkForgeColors.background,
    surfaceContainerLow = DarkForgeColors.background,
    surfaceContainer = DarkForgeColors.cardBackground,
    surfaceContainerHigh = DarkForgeColors.iconTileBackground,
    surfaceContainerHighest = DarkForgeColors.borderSubtle,
    outline = DarkForgeColors.borderSubtle,
    outlineVariant = DarkForgeColors.borderSubtle,
    error = AccentCoralRose,
    onError = Color(0xFF1F060B)
)

private val ForgeLightColorScheme = lightColorScheme(
    primary = LightForgeColors.primaryAccent,
    onPrimary = LightForgeColors.onPrimaryAccent,
    primaryContainer = LightForgeColors.primaryContainer,
    onPrimaryContainer = LightForgeColors.iconTintActive,
    secondary = LightForgeColors.cyanAccent,
    onSecondary = Color.White,
    secondaryContainer = LightForgeColors.cyanContainer,
    onSecondaryContainer = Color(0xFF0E7490),
    tertiary = LightForgeColors.emerald,
    onTertiary = Color.White,
    tertiaryContainer = LightForgeColors.emeraldContainer,
    onTertiaryContainer = Color(0xFF065F46),
    background = LightForgeColors.background,
    onBackground = LightForgeColors.textPrimary,
    surface = LightForgeColors.background,
    onSurface = LightForgeColors.textPrimary,
    surfaceVariant = LightForgeColors.cardBackground,
    onSurfaceVariant = LightForgeColors.textSecondary,
    surfaceContainerLowest = LightForgeColors.background,
    surfaceContainerLow = LightForgeColors.background,
    surfaceContainer = LightForgeColors.cardBackground,
    surfaceContainerHigh = LightForgeColors.iconTileBackground,
    surfaceContainerHighest = LightForgeColors.borderSubtle,
    outline = LightForgeColors.borderSubtle,
    outlineVariant = LightForgeColors.borderSubtle,
    error = AccentDeepRose,
    onError = Color.White
)

@Composable
fun ForgeEvolutionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val forgeColors = if (darkTheme) DarkForgeColors else LightForgeColors
    val colorScheme = if (darkTheme) ForgeDarkColorScheme else ForgeLightColorScheme

    CompositionLocalProvider(LocalForgeColors provides forgeColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
