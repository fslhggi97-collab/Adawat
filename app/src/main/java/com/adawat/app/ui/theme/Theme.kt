package com.adawat.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.adawat.app.settings.ThemeMode

val LocalMonochrome = staticCompositionLocalOf { false }

private val LightColors = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF04302C),
    secondary = Color(0xFFB45309),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF4A2A05),
    tertiary = Color(0xFF1D4ED8),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDBEAFE),
    onTertiaryContainer = Color(0xFF172554),
    background = Color(0xFFF6F9F8),
    onBackground = Color(0xFF10201E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF10201E),
    surfaceVariant = Color(0xFFEAF1EF),
    onSurfaceVariant = Color(0xFF44534F),
    outline = Color(0xFF8AA09B),
    outlineVariant = Color(0xFFD3DEDB),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF5EEAD4),
    onPrimary = Color(0xFF003733),
    primaryContainer = Color(0xFF115E59),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF422006),
    secondaryContainer = Color(0xFF5C3B0A),
    onSecondaryContainer = Color(0xFFFEF3C7),
    tertiary = Color(0xFF93C5FD),
    onTertiary = Color(0xFF172554),
    tertiaryContainer = Color(0xFF1E3A8A),
    onTertiaryContainer = Color(0xFFDBEAFE),
    background = Color(0xFF0B1312),
    onBackground = Color(0xFFE3ECE9),
    surface = Color(0xFF101A18),
    onSurface = Color(0xFFE3ECE9),
    surfaceVariant = Color(0xFF1B2927),
    onSurfaceVariant = Color(0xFFB6C7C2),
    outline = Color(0xFF7C918C),
    outlineVariant = Color(0xFF33433F),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
)

/** Pure black & white theme (high contrast, AMOLED friendly). */
private val MonoColors = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF0A0A0A),
    primaryContainer = Color(0xFF262626),
    onPrimaryContainer = Color(0xFFFAFAFA),
    secondary = Color(0xFFD4D4D4),
    onSecondary = Color(0xFF0A0A0A),
    secondaryContainer = Color(0xFF2E2E2E),
    onSecondaryContainer = Color(0xFFF5F5F5),
    tertiary = Color(0xFFE5E5E5),
    onTertiary = Color(0xFF0A0A0A),
    tertiaryContainer = Color(0xFF262626),
    onTertiaryContainer = Color(0xFFFAFAFA),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF0D0D0D),
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF1A1A1A),
    onSurfaceVariant = Color(0xFFC7C7C7),
    outline = Color(0xFF8A8A8A),
    outlineVariant = Color(0xFF333333),
    error = Color(0xFFE5E5E5),
    onError = Color(0xFF0A0A0A),
    errorContainer = Color(0xFF3A3A3A),
    onErrorContainer = Color(0xFFFAFAFA),
)

@Composable
fun AdawatTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val monochrome = themeMode == ThemeMode.MONO
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.MONO -> true
    }
    val colors = when {
        monochrome -> MonoColors
        darkTheme -> DarkColors
        else -> LightColors
    }
    CompositionLocalProvider(LocalMonochrome provides monochrome) {
        MaterialTheme(
            colorScheme = colors,
            content = content,
        )
    }
}
