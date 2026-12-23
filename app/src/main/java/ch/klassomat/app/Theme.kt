package ch.klassomat.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ---------------------------------------------------------------------------
// Appearance options. To add an accent colour, add one line to [Accents].
// ---------------------------------------------------------------------------

/** One selectable accent colour with a variant for light and for dark backgrounds. */
data class AccentColors(val light: Color, val dark: Color)

private val AccentColorsByKey = mapOf(
    "blau" to AccentColors(Color(0xFF0A6CFF), Color(0xFF5AA2FF)),
    "indigo" to AccentColors(Color(0xFF5457D6), Color(0xFF8F91FF)),
    "violett" to AccentColors(Color(0xFF8E44D0), Color(0xFFC18CFF)),
    "rose" to AccentColors(Color(0xFFD6336C), Color(0xFFFF7FA8)),
    "orange" to AccentColors(Color(0xFFC2680A), Color(0xFFFFA24C)),
    "gruen" to AccentColors(Color(0xFF1E8A4C), Color(0xFF58D68B)),
    "petrol" to AccentColors(Color(0xFF0B7F8C), Color(0xFF4FC8D5)),
    "graphit" to AccentColors(Color(0xFF4B4B57), Color(0xFFB0B0C0)),
)

fun accentColors(key: String): AccentColors = AccentColorsByKey[key] ?: AccentColorsByKey.getValue("blau")

/** The eight wheel colours, also used for the group dots. */
val GroupPalette = listOf(
    Color(0xFFE5484D), Color(0xFF0A6CFF), Color(0xFF1E8A4C), Color(0xFFF0B400),
    Color(0xFF8E44D0), Color(0xFF0B7F8C), Color(0xFFD6336C), Color(0xFFC2680A),
)

/** Dark ink for the label on the yellow wheel field (colour 3). */
val WheelYellowInk = Color(0xFF2B2100)


/** True when the dark palette is active. Also available to composables through [LocalIsDarkTheme]. */
val LocalIsDarkTheme = compositionLocalOf { false }

// ---------------------------------------------------------------------------
// Colours. Neutrals are the same for every accent; only the accent tones change.
// ---------------------------------------------------------------------------

private val LightNeutrals = lightColorScheme(
    primary = Color(0xFF0A6CFF),
    onPrimary = Color.White,
    background = Color(0xFFF4F4F8),
    onBackground = Color(0xFF16161A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF16161A),
    surfaceVariant = Color(0xFFEBEBF1),
    onSurfaceVariant = Color(0xFF6B6B76),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFEBEBF1),
    outline = Color(0xFFC9C9D2),
    outlineVariant = Color(0xFFE5E5EC),
    error = Color(0xFFE5484D),
    onError = Color.White,
    errorContainer = Color(0xFFFDE7E7),
    onErrorContainer = Color(0xFF8E1B1E),
    scrim = Color(0x66000000),
)

private val DarkNeutrals = darkColorScheme(
    primary = Color(0xFF5AA2FF),
    onPrimary = Color(0xFF070E1A),
    background = Color(0xFF09090B),
    onBackground = Color(0xFFF4F4F6),
    surface = Color(0xFF151518),
    onSurface = Color(0xFFF4F4F6),
    surfaceVariant = Color(0xFF232329),
    onSurfaceVariant = Color(0xFF9C9CA8),
    surfaceContainerLowest = Color(0xFF101013),
    surfaceContainerLow = Color(0xFF151518),
    surfaceContainer = Color(0xFF151518),
    surfaceContainerHigh = Color(0xFF1B1B1F),
    surfaceContainerHighest = Color(0xFF232329),
    outline = Color(0xFF4A4A55),
    outlineVariant = Color(0xFF2C2C34),
    error = Color(0xFFFF6369),
    onError = Color(0xFF2B0608),
    errorContainer = Color(0xFF3A1416),
    onErrorContainer = Color(0xFFFFD5D6),
    scrim = Color(0x99000000),
)

/** Full colour scheme for the chosen brightness and accent. */
fun klassomatColors(dark: Boolean, accent: AccentColors): ColorScheme =
    if (dark) {
        val p = accent.dark
        DarkNeutrals.copy(
            primary = p,
            onPrimary = Color(0xFF070E1A),
            primaryContainer = lerp(DarkNeutrals.surface, p, 0.22f),
            onPrimaryContainer = lerp(p, Color.White, 0.72f),
            secondary = p,
            onSecondary = Color(0xFF070E1A),
            secondaryContainer = lerp(DarkNeutrals.surface, p, 0.17f),
            onSecondaryContainer = lerp(p, Color.White, 0.62f),
        )
    } else {
        val p = accent.light
        LightNeutrals.copy(
            primary = p,
            onPrimary = Color.White,
            primaryContainer = lerp(Color.White, p, 0.12f),
            onPrimaryContainer = lerp(p, Color.Black, 0.30f),
            secondary = p,
            onSecondary = Color.White,
            secondaryContainer = lerp(Color.White, p, 0.09f),
            onSecondaryContainer = lerp(p, Color.Black, 0.22f),
        )
    }

// ---------------------------------------------------------------------------
// Type scale
// ---------------------------------------------------------------------------

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    titleLarge = TextStyle(fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.1).sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium),
)

// ---------------------------------------------------------------------------
// Theme entry point
// ---------------------------------------------------------------------------

@Composable
fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.System -> isSystemInDarkTheme()
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
}

@Composable
fun KlassomatTheme(mode: ThemeMode, accent: AccentColors, content: @Composable () -> Unit) {
    val dark = mode.isDark()
    CompositionLocalProvider(LocalIsDarkTheme provides dark) {
        MaterialTheme(
            colorScheme = klassomatColors(dark, accent),
            typography = AppTypography,
            content = content,
        )
    }
}
