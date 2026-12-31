package com.piprapay.companionplus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.piprapay.companionplus.R

/**
 * MIUIX / HyperOS inspired design system, tuned to the PipraPay brand purple.
 *
 * Big rounded flat cards, capsule buttons, large titles, soft-tinted status pills
 * and a clean black/white dark mode. Every screen reads from these tokens.
 */
enum class ThemeMode(val label: String) { AUTO("Auto"), AMOLED("Black"), LIGHT("White") }

/** Extra tokens that Material's ColorScheme has no slot for. */
@Immutable
data class MiuixExtras(
    val success: Color,
    val onSuccess: Color,
    val warning: Color,
    val switchOff: Color,
    val switchThumb: Color,
    val segmentSelected: Color,
    val segmentTrack: Color,
    val cardShadow: Color,
    val inputFill: Color,
    val sheetScrim: Color,
)

private val LightExtras = MiuixExtras(
    success = Color(0xFF21B123),
    onSuccess = Color.White,
    warning = Color(0xFFFF9500),
    switchOff = Color(0xFFE3E3EA),
    switchThumb = Color.White,
    segmentSelected = Color(0xFFFFFFFF),
    segmentTrack = Color(0xFFEDEDF4),
    cardShadow = Color(0x0F1B1B2F),
    inputFill = Color(0xFFF1F1F7),
    sheetScrim = Color(0x99000000),
)

private val DarkExtras = MiuixExtras(
    success = Color(0xFF30D158),
    onSuccess = Color(0xFF06280E),
    warning = Color(0xFFFF9F0A),
    switchOff = Color(0xFF3A3A3C),
    switchThumb = Color.White,
    segmentSelected = Color(0xFF4A4A4E),
    segmentTrack = Color(0xFF2C2C2E),
    cardShadow = Color(0x00000000),
    inputFill = Color(0xFF2C2C2E),
    sheetScrim = Color(0xB3000000),
)

val LocalMiuixExtras = staticCompositionLocalOf { LightExtras }

private val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

val MiuixFontFamily = Poppins

/** HyperOS-style type scale: heavy large titles, calm body text. */
private val MiuixTypography = Typography(
    displayLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 44.sp, lineHeight = 50.sp, letterSpacing = (-1).sp),
    displayMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 42.sp, letterSpacing = (-0.8).sp),
    displaySmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.6).sp),
    headlineMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 25.sp),
    titleMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp),
)

// ── Brand + neutral tokens ────────────────────────────────
val Primary = Color(0xFF5844FB)
val PrimaryDark = Color(0xFF4433D9)
val PrimarySoft = Color(0xFFE9E5FF)

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = PrimarySoft,
    onPrimaryContainer = Color(0xFF2A1A9E),
    secondary = Color(0xFF6E6A8F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDEDF4),
    onSecondaryContainer = Color(0xFF1B1B2F),
    tertiary = Color(0xFF21B123),
    onTertiary = Color.White,
    background = Color(0xFFF3F3F8),
    onBackground = Color(0xFF0E0E12),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0E0E12),
    surfaceVariant = Color(0xFFF1F1F7),
    onSurfaceVariant = Color(0xFF8A8A9C),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF7F7FB),
    surfaceContainerHighest = Color(0xFFEDEDF4),
    inverseSurface = Color(0xFF1C1C1E),
    inverseOnSurface = Color(0xFFF2F2F7),
    outline = Color(0xFFE4E4EC),
    outlineVariant = Color(0xFFD9D9E3),
    error = Color(0xFFFF3B30),
    onError = Color.White,
    errorContainer = Color(0xFFFFE5E3),
    onErrorContainer = Color(0xFF8F140D),
    scrim = Color(0x80000000),
)

private val DarkColors = darkColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2B2366),
    onPrimaryContainer = Color(0xFFDAD5FF),
    secondary = Color(0xFFB9B5D6),
    onSecondary = Color(0xFF1C1B2A),
    secondaryContainer = Color(0xFF2C2C2E),
    onSecondaryContainer = Color(0xFFEDEDF2),
    tertiary = Color(0xFF30D158),
    onTertiary = Color(0xFF06280E),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1C1C1E),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = Color(0xFF98989F),
    surfaceContainerLowest = Color(0xFF101012),
    surfaceContainerLow = Color(0xFF1C1C1E),
    surfaceContainer = Color(0xFF1C1C1E),
    surfaceContainerHigh = Color(0xFF242426),
    surfaceContainerHighest = Color(0xFF2C2C2E),
    inverseSurface = Color(0xFFF2F2F7),
    inverseOnSurface = Color(0xFF1C1C1E),
    outline = Color(0xFF2E2E32),
    outlineVariant = Color(0xFF3A3A3F),
    error = Color(0xFFFF453A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF4A1210),
    onErrorContainer = Color(0xFFFFD5D1),
    scrim = Color(0xCC000000),
)

/** MIUIX geometry: soft, generous corner radii. */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

val CardShape = RoundedCornerShape(20.dp)
val InnerShape = RoundedCornerShape(14.dp)
val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
val DialogShape = RoundedCornerShape(28.dp)
val StadiumShape = RoundedCornerShape(50)

@Composable
fun MiuixTheme(mode: ThemeMode = ThemeMode.AUTO, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.AMOLED -> true
        ThemeMode.LIGHT -> false
        ThemeMode.AUTO -> isSystemInDarkTheme()
    }
    val colors = if (dark) DarkColors else LightColors
    val extras = if (dark) DarkExtras else LightExtras
    MaterialTheme(colorScheme = colors, typography = MiuixTypography, shapes = AppShapes) {
        CompositionLocalProvider(LocalMiuixExtras provides extras, content = content)
    }
}

