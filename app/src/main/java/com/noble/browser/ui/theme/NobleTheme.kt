package com.noble.browser.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.noble.browser.model.ThemeMode

val LocalIsDarkTheme = compositionLocalOf { true }

/**
 * Noble Browser Color System — Royal Blue & Obsidian Canvas (Astryx UI Kit tokens)
 */
object NobleColors {
    // Core Brand Palette
    val RoyalCobalt = Color(0xFF1252B1)      // RGB 18, 82, 177
    val SignalAzure = Color(0xFF1E69D9)      // RGB 30, 105, 217
    val LightSky = Color(0xFF5C9DFF)         // RGB 92, 157, 255
    val IceMist = Color(0xFF9BC3FF)          // RGB 155, 195, 255
    val ObsidianCanvas = Color(0xFF0D0E11)   // RGB 13, 14, 17
    val PureWhite = Color(0xFFFFFFFF)        // RGB 255, 255, 255

    // Astryx Surface Elevation Ladder (Dark)
    val ObsidianSurface = Color(0xFF13151B)
    val ObsidianCard = Color(0xFF191C24)
    val ObsidianElevated = Color(0xFF20242F)
    val ObsidianHairline = Color(0xFF262B38)
    val ObsidianMutedText = Color(0xFF8C96A8)

    // Astryx Surface Elevation Ladder (Zen Light — high-contrast Apple porcelain)
    val ZenLightBg = Color(0xFFF4F7FC)
    val ZenLightSurface = Color(0xFFFFFFFF)
    val ZenLightCard = Color(0xFFEAF0FA)
    val ZenLightHairline = Color(0xFFD2DCEB)
    val ZenLightText = Color(0xFF0D0E11)
    val ZenLightMuted = Color(0xFF4B5870)

    // Semantic Accents
    val PrivateIndigo = Color(0xFF5B6CFA)
    val ShieldEmerald = Color(0xFF059669)
    val ShieldEmeraldLight = Color(0xFF10B981)
    val WarningAmber = Color(0xFFF59E0B)
    val DangerRose = Color(0xFFDC2626)

    @Composable
    fun accentInk(): Color = if (LocalIsDarkTheme.current) IceMist else RoyalCobalt

    @Composable
    fun accentHighlight(): Color = if (LocalIsDarkTheme.current) LightSky else SignalAzure

    @Composable
    fun shieldTint(): Color = if (LocalIsDarkTheme.current) ShieldEmeraldLight else ShieldEmerald
}

val NobleTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.15).sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp,
    ),
)

private val NobleDarkColorScheme = darkColorScheme(
    primary = NobleColors.SignalAzure,
    onPrimary = NobleColors.PureWhite,
    primaryContainer = NobleColors.RoyalCobalt,
    onPrimaryContainer = NobleColors.IceMist,
    secondary = NobleColors.LightSky,
    onSecondary = NobleColors.ObsidianCanvas,
    background = NobleColors.ObsidianCanvas,
    onBackground = NobleColors.PureWhite,
    surface = NobleColors.ObsidianSurface,
    onSurface = NobleColors.PureWhite,
    surfaceVariant = NobleColors.ObsidianCard,
    onSurfaceVariant = NobleColors.ObsidianMutedText,
    outline = NobleColors.ObsidianHairline,
)

private val NobleLightColorScheme = lightColorScheme(
    primary = NobleColors.RoyalCobalt,
    onPrimary = NobleColors.PureWhite,
    primaryContainer = NobleColors.ZenLightCard,
    onPrimaryContainer = NobleColors.RoyalCobalt,
    secondary = NobleColors.SignalAzure,
    onSecondary = NobleColors.PureWhite,
    background = NobleColors.ZenLightBg,
    onBackground = NobleColors.ZenLightText,
    surface = NobleColors.ZenLightSurface,
    onSurface = NobleColors.ZenLightText,
    surfaceVariant = NobleColors.ZenLightCard,
    onSurfaceVariant = NobleColors.ZenLightMuted,
    outline = NobleColors.ZenLightHairline,
)

@Composable
fun NobleTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) NobleDarkColorScheme else NobleLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = colorScheme.background.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = colorScheme.background.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NobleTypography,
            content = content,
        )
    }
}
