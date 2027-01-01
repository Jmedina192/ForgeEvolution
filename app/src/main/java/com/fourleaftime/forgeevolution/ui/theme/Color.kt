package com.fourleaftime.forgeevolution.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.fourleaftime.forgeevolution.shared.domain.engine.VolumeZone

// Static raw accent constants (safe for non-composable contexts like Canvas/enums)
val AccentElectricEmerald = Color(0xFF10B981)
val AccentDeepEmerald = Color(0xFF059669)
val AccentMintGlow = Color(0xFF34D399)
val AccentGlacialCyan = Color(0xFF22D3EE)
val AccentDeepCyan = Color(0xFF0891B2)
val AccentCoralRose = Color(0xFFFB7185)
val AccentDeepRose = Color(0xFFE11D48)

enum class AppThemeMode(
    val displayName: String,
    val subtitle: String
) {
    SYSTEM("Phone Auto", "Matches your phone's Light & Dark mode"),
    DAY_NIGHT("Day / Night", "Light 6 AM–6 PM, Dark in the evening"),
    LIGHT("Daylight", "Always use crisp Light mode"),
    DARK("Midnight", "Always use Dark mode");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.name == key } ?: SYSTEM
    }
}

@Immutable
data class ForgeColors(
    val isDark: Boolean,
    val background: Color,
    val cardBackground: Color,
    val iconTileBackground: Color,
    val borderSubtle: Color,
    val topHighlight: Color,
    val buttonSurface: Color,
    val buttonBorder: Color,
    val primaryAccent: Color,
    val iconTintActive: Color,
    val cyanAccent: Color,
    val emerald: Color,
    val primaryContainer: Color,
    val cyanContainer: Color,
    val emeraldContainer: Color,
    val selectedCardBackground: Color,
    val heroSessionTop: Color,
    val heroCoachTop: Color,
    val heroMomentumTop: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val iconTintInactive: Color,
    val onPrimaryAccent: Color,
    val dangerBorder: Color
)

val DarkForgeColors = ForgeColors(
    isDark = true,
    background = Color(0xFF070B12),
    cardBackground = Color(0xFF0F1724),
    iconTileBackground = Color(0xFF162235),
    borderSubtle = Color(0xFF1E2D44),
    topHighlight = Color(0xFF2A4060),
    buttonSurface = Color(0xFF162336),
    buttonBorder = Color(0xFF2F4463),
    primaryAccent = AccentElectricEmerald,
    iconTintActive = AccentMintGlow,
    cyanAccent = AccentGlacialCyan,
    emerald = AccentMintGlow,
    primaryContainer = AccentElectricEmerald.copy(alpha = 0.14f).compositeOver(Color(0xFF0F1724)),
    cyanContainer = Color(0xFF0B2532),
    emeraldContainer = Color(0xFF0B2B23),
    selectedCardBackground = AccentElectricEmerald.copy(alpha = 0.10f).compositeOver(Color(0xFF0F1724)),
    heroSessionTop = Color(0xFF0E2528),
    heroCoachTop = Color(0xFF0A2434),
    heroMomentumTop = Color(0xFF0E212E),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8),
    textMuted = Color(0xFF64748B),
    iconTintInactive = Color(0xFF8FA3BF),
    onPrimaryAccent = Color(0xFF070B12),
    dangerBorder = AccentCoralRose.copy(alpha = 0.68f)
)

val LightForgeColors = ForgeColors(
    isDark = false,
    background = Color(0xFFF3F6FA),
    cardBackground = Color(0xFFFFFFFF),
    iconTileBackground = Color(0xFFEBF1F7),
    borderSubtle = Color(0xFFD6E0EC),
    topHighlight = Color(0xFFC2D1E2),
    buttonSurface = Color(0xFFE8EFF7),
    buttonBorder = Color(0xFFB4C5D8),
    primaryAccent = AccentDeepEmerald,
    iconTintActive = Color(0xFF047857),
    cyanAccent = AccentDeepCyan,
    emerald = AccentDeepEmerald,
    primaryContainer = Color(0xFFDCFCE7),
    cyanContainer = Color(0xFFE0F2FE),
    emeraldContainer = Color(0xFFD1FAE5),
    selectedCardBackground = Color(0xFFECFDF5),
    heroSessionTop = Color(0xFFDCFCE7),
    heroCoachTop = Color(0xFFE0F2FE),
    heroMomentumTop = Color(0xFFE6F7F5),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    textMuted = Color(0xFF64748B),
    iconTintInactive = Color(0xFF64748B),
    onPrimaryAccent = Color(0xFFFFFFFF),
    dangerBorder = AccentDeepRose.copy(alpha = 0.60f)
)

val LocalForgeColors = staticCompositionLocalOf { DarkForgeColors }

// =========================================================================
// THEME-AWARE ADAPTIVE TOKENS (Automatically switch between Daylight & Midnight)
// =========================================================================
val ForgePrimaryAccent: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.primaryAccent
val ForgeIconTintActive: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.iconTintActive
val ForgeCyanAccent: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.cyanAccent
val ForgeOnPrimary: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.onPrimaryAccent

val ForgeObsidian: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.background
val ForgeSurface: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.background
val ForgeCardBackground: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.cardBackground
val ForgeSurfaceContainer: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.cardBackground
val ForgeIconTileBackground: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.iconTileBackground
val ForgeSurfaceHigh: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.iconTileBackground
val ForgeBorderSubtle: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.borderSubtle
val ForgeTopHighlight: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.topHighlight
val ForgeSurfaceHighest: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.borderSubtle
val ForgeOutline: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.borderSubtle
val ForgeOutlineSubtle: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.borderSubtle

val ForgeButtonSurface: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.buttonSurface
val ForgeButtonBorder: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.buttonBorder
val ForgeButtonBorderAccent: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.primaryAccent.copy(alpha = 0.72f)
val ForgeButtonBorderCyan: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.cyanAccent.copy(alpha = 0.65f)
val ForgeButtonBorderDanger: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.dangerBorder

val ForgeSelectedCardBackground: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.selectedCardBackground

val ForgeAmber: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.primaryAccent
val ForgeAmberBright: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.iconTintActive
val ForgeAmberContainer: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.primaryContainer
val ForgeSteelBlue: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.cyanAccent
val ForgeSteelContainer: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.cyanContainer
val ForgeEmerald: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.emerald
val ForgeEmeraldContainer: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.emeraldContainer

val ForgeHeroSessionTop: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.heroSessionTop
val ForgeHeroCoachTop: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.heroCoachTop
val ForgeHeroMomentumTop: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.heroMomentumTop

val ForgeIconTintInactive: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.iconTintInactive
val ForgeTextPrimary: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.textPrimary
val ForgeTextSecondary: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.textSecondary
val ForgeTextMuted: Color @Composable @ReadOnlyComposable get() = LocalForgeColors.current.textMuted

// Semantic RIR Pill Colors (high-contrast on both Light and Dark surfaces)
val Rir0Color = Color(0xFFE11D48) // Rose (Failure)
val Rir1Color = Color(0xFFD97706) // Deep Gold
val Rir2Color = Color(0xFF10B981) // Electric Emerald
val Rir3Color = Color(0xFF0891B2) // Ocean Cyan
val Rir4Color = Color(0xFF0284C7) // Sky Blue
val Rir5Color = Color(0xFF6366F1) // Indigo
val Rir6PlusColor = Color(0xFF64748B)

fun rirPillColor(rir: Int): Color = when {
    rir <= 0 -> Rir0Color
    rir == 1 -> Rir1Color
    rir == 2 -> Rir2Color
    rir == 3 -> Rir3Color
    rir == 4 -> Rir4Color
    rir == 5 -> Rir5Color
    else -> Rir6PlusColor
}

fun volumeZoneColor(zone: VolumeZone): Color = when (zone) {
    VolumeZone.UNDER -> Color(0xFF64748B)
    VolumeZone.MAINTENANCE -> AccentDeepCyan
    VolumeZone.OPTIMAL -> AccentElectricEmerald
    VolumeZone.HIGH -> AccentCoralRose
}
