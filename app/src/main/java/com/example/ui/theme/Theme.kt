package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode(val key: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

@Immutable
data class CodeSunExtendedColors(
    val isDark: Boolean,
    val backgroundAlt: Color,
    val surfaceTranslucent: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val borderSubtle: Color,
    val textTertiary: Color,
    val emerald: Color,
    val emeraldSoft: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val heroOverlayStart: Color,
    val heroOverlayEnd: Color,
)

private val LightExtendedColors = CodeSunExtendedColors(
    isDark = false,
    backgroundAlt = LightBgAlt,
    surfaceTranslucent = LightSurfaceTranslucent,
    glassSurface = LightGlassSurface,
    glassBorder = LightGlassBorder,
    borderSubtle = LightBorderSubtle,
    textTertiary = LightTextTertiary,
    emerald = LightEmerald,
    emeraldSoft = LightEmeraldSoft,
    shimmerBase = Color(0xFFD6DCE5),
    shimmerHighlight = Color(0xFFEDF0F5),
    heroOverlayStart = Color(0xE60A0B12),
    heroOverlayEnd = Color(0x660A0B12),
)

private val DarkExtendedColors = CodeSunExtendedColors(
    isDark = true,
    backgroundAlt = DarkBgAlt,
    surfaceTranslucent = DarkSurfaceTranslucent,
    glassSurface = DarkGlassSurface,
    glassBorder = DarkGlassBorder,
    borderSubtle = DarkBorderSubtle,
    textTertiary = DarkTextTertiary,
    emerald = DarkEmerald,
    emeraldSoft = DarkEmeraldSoft,
    shimmerBase = Color(0xFF171A2B),
    shimmerHighlight = Color(0xFF232840),
    heroOverlayStart = Color(0xF00A0B12),
    heroOverlayEnd = Color(0x590A0B12),
)

val LocalCodeSunColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = LightEmerald,
    onPrimary = LightOnEmerald,
    primaryContainer = LightEmeraldSoft,
    onPrimaryContainer = Color(0xFF034B35),
    secondary = Color(0xFF1F2937),
    onSecondary = Color.White,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightTextPrimary,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorderSubtle,
    outlineVariant = Color(0xFFDCE1E8),
    error = StatusError,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmerald,
    onPrimary = DarkOnEmerald,
    primaryContainer = DarkEmeraldSoft,
    onPrimaryContainer = Color(0xFF6EE7B7),
    secondary = Color(0xFFE5E9F0),
    onSecondary = Color(0xFF0A0B12),
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkTextPrimary,
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorderSubtle,
    outlineVariant = Color(0xFF1B1F32),
    error = StatusErrorDark,
    onError = Color.White,
)

private val HighContrastLightOverrides = LightColorScheme.copy(
    onBackground = Color(0xFF000000),
    onSurface = Color(0xFF000000),
    outline = Color(0xFF64748B),
)

private val HighContrastDarkOverrides = DarkColorScheme.copy(
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    onSurface = Color(0xFFFFFFFF),
    outline = Color(0xFF64748B),
)

val CodeSunShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

object CodeSunThemeTokens {
    val colors: CodeSunExtendedColors
        @Composable get() = LocalCodeSunColors.current
}

@Composable
fun CodeSunTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    fontScale: Float = 1f,
    highContrast: Boolean = false,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }

    val colorScheme = when {
        useDark && highContrast -> HighContrastDarkOverrides
        useDark -> DarkColorScheme
        highContrast -> HighContrastLightOverrides
        else -> LightColorScheme
    }

    val extended = if (useDark) DarkExtendedColors else LightExtendedColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !useDark
            insetsController.isAppearanceLightNavigationBars = !useDark
        }
    }

    CompositionLocalProvider(LocalCodeSunColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildCodeSunTypography(fontScale.coerceIn(0.85f, 1.3f)),
            shapes = CodeSunShapes,
            content = content,
        )
    }
}
