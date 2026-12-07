package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemePreference(val label: String) {
    SYSTEM("System"),
    DARK("Midnight"),
    LIGHT("Daylight")
}

@Immutable
data class FireflyColors(
    val isDark: Boolean,
    val boardBackgroundTop: Color,
    val boardBackgroundBottom: Color,
    val boardFrameBg: Color,
    val boardFrameBorder: Color,
    val arrowTileBg: Color,
    val arrowTileTrailBg: Color,
    val arrowTileBorder: Color,
    val arrowInk: Color,
    val arrowTrailInk: Color,
    val lockedTileBg: Color,
    val lockedTileBorder: Color,
    val lockedArrowInk: Color,
    val startTileBg: Color,
    val startAccent: Color,
    val goalTileUnlitBg: Color,
    val goalTileLitBg: Color,
    val goalBorder: Color,
    val blockedBg: Color,
    val blockedAccent: Color,
    val emptyBg: Color,
    val emptySpeck: Color,
    val fireflyGlow: Color,
    val fireflyCore: Color,
    val portalA: Color,
    val portalB: Color,
    val goldAccent: Color,
    val goldBright: Color,
    val tealAccent: Color,
    val amberAccent: Color,
    val cardBorder: Color,
    val errorAccent: Color,
    val errorContainer: Color
)

private val DarkFireflyColors = FireflyColors(
    isDark = true,
    boardBackgroundTop = DarkBackground,
    boardBackgroundBottom = DarkBackground,
    boardFrameBg = Color(0xFF141C33),
    boardFrameBorder = Color.White.copy(alpha = 0.12f),
    arrowTileBg = DarkTileBg,
    arrowTileTrailBg = DarkTileTrailBg,
    arrowTileBorder = Color.White.copy(alpha = 0.08f),
    arrowInk = Color(0xFF2DD4BF),
    arrowTrailInk = DarkPrimaryGold,
    lockedTileBg = DarkLockedTile,
    lockedTileBorder = DarkLockedBorder,
    lockedArrowInk = Color(0xFFE7C284),
    startTileBg = DarkStartTile,
    startAccent = DarkPrimaryGold,
    goalTileUnlitBg = DarkGoalUnlit,
    goalTileLitBg = DarkGoalLit,
    goalBorder = DarkPrimaryGold,
    blockedBg = DarkMossStone,
    blockedAccent = DarkMossHighlight,
    emptyBg = DarkEmptyPatch,
    emptySpeck = DarkTextMuted,
    fireflyGlow = DarkPrimaryGold,
    fireflyCore = DarkPrimaryGoldBright,
    portalA = DarkPortalA,
    portalB = DarkPortalB,
    goldAccent = DarkPrimaryGold,
    goldBright = DarkPrimaryGoldBright,
    tealAccent = DarkSecondaryTeal,
    amberAccent = DarkPrimaryGold,
    cardBorder = Color.White.copy(alpha = 0.10f),
    errorAccent = DarkCoral,
    errorContainer = DarkCoralContainer
)

private val LightFireflyColors = FireflyColors(
    isDark = false,
    boardBackgroundTop = LightBackground,
    boardBackgroundBottom = LightBackground,
    boardFrameBg = Color.White,
    boardFrameBorder = LightPrimaryTeal,
    arrowTileBg = LightTileBg,
    arrowTileTrailBg = LightTileTrailBg,
    arrowTileBorder = Color(0xFF0D9488).copy(alpha = 0.12f),
    arrowInk = LightPrimaryTeal,
    arrowTrailInk = LightSecondaryAmber,
    lockedTileBg = LightLockedTile,
    lockedTileBorder = LightLockedBorder,
    lockedArrowInk = Color(0xFF92400E),
    startTileBg = LightStartTile,
    startAccent = Color(0xFFFDE68A),
    goalTileUnlitBg = LightGoalUnlit,
    goalTileLitBg = LightGoalLit,
    goalBorder = LightSecondaryAmber,
    blockedBg = LightMossStone,
    blockedAccent = LightMossHighlight,
    emptyBg = LightEmptyPatch,
    emptySpeck = LightTextMuted,
    fireflyGlow = LightAmberBright,
    fireflyCore = Color(0xFFFEF08A),
    portalA = LightPortalA,
    portalB = LightPortalB,
    goldAccent = LightSecondaryAmber,
    goldBright = LightAmberBright,
    tealAccent = LightPrimaryTeal,
    amberAccent = LightSecondaryAmber,
    cardBorder = Color(0xFF0F172A).copy(alpha = 0.08f),
    errorAccent = LightCoral,
    errorContainer = LightCoralContainer
)

val LocalFireflyColors = staticCompositionLocalOf { DarkFireflyColors }

private val DarkM3Scheme = darkColorScheme(
    primary = DarkPrimaryGold,
    onPrimary = DarkBackground,
    primaryContainer = DarkPrimaryGold,
    onPrimaryContainer = DarkBackground,
    secondary = DarkSecondaryTeal,
    onSecondary = DarkBackground,
    secondaryContainer = DarkMossStone,
    onSecondaryContainer = DarkSecondaryTeal,
    tertiary = DarkTertiaryAmber,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkTextMuted,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkCard,
    surfaceContainer = DarkCard,
    surfaceContainerHigh = DarkElevated,
    outline = Color(0x1AFFFFFF),
    outlineVariant = DarkMossStone,
    error = DarkCoral,
    onError = DarkBackground,
    errorContainer = DarkCoralContainer,
    onErrorContainer = DarkCoral
)

private val LightM3Scheme = lightColorScheme(
    primary = LightSecondaryAmber,
    onPrimary = Color.White,
    primaryContainer = LightSecondaryAmber,
    onPrimaryContainer = Color.White,
    secondary = LightPrimaryTeal,
    onSecondary = Color.White,
    secondaryContainer = LightPrimaryTealContainer,
    onSecondaryContainer = Color(0xFF134E4A),
    tertiary = LightTertiaryOrange,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightElevated,
    onSurfaceVariant = LightTextMuted,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightBackground,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightElevated,
    outline = Color(0x140F172A),
    outlineVariant = Color(0xFFE2E8F0),
    error = LightCoral,
    onError = Color.White,
    errorContainer = LightCoralContainer,
    onErrorContainer = LightCoral
)

val FireflyShapes = Shapes(
    small = RoundedCornerShape(20.dp),
    medium = RoundedCornerShape(28.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun FireflyFlowTheme(
    themePreference: ThemePreference = ThemePreference.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
    }

    val colorScheme = if (useDark) DarkM3Scheme else LightM3Scheme
    val fireflyColors = if (useDark) DarkFireflyColors else LightFireflyColors

    CompositionLocalProvider(LocalFireflyColors provides fireflyColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FireflyTypography,
            shapes = FireflyShapes,
            content = content
        )
    }
}
