package com.piprapay.companionplus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.piprapay.companionplus.R

/**
 * Merchant-passbook design language.
 * Green-tinted money surfaces, ledger rows with hairline dividers,
 * right-aligned tabular amounts. One type family: Plus Jakarta Sans.
 */
enum class ThemeMode(val label: String) { AUTO("Auto (device)"), AMOLED("AMOLED black"), LIGHT("White") }

// ── Palette ─────────────────────────────────────────────
val Green = Color(0xFF005F3D)            // bottle green — primary actions, active states
val GreenBright = Color(0xFF00B85C)      // signal green — success, synced badges
val MintSurface = Color(0xFFF0F5F2)      // green-tinted paper for cards
val MintSurfaceDeep = Color(0xFFE3EDE7)  // pressed/segmented container
val Ink = Color(0xFF1A2E24)             // primary text — green-cast near-black
val InkMuted = Color(0xFF5C6F64)        // secondary text, timestamps
val HairlineColor = Color(0xFFD8E2DC)    // ledger dividers
val FailRed = Color(0xFFD92D20)         // failed status only
val Paper = Color(0xFFFFFFFF)           // screen background

private val AppFont = FontFamily(Font(R.font.plus_jakarta_sans))

private val AppTypography = Typography(
    displaySmall = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 34.sp),
    headlineSmall = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 24.sp),
    titleLarge = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    bodyLarge = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Medium, fontSize = 10.5.sp),
)

private val LightColors = lightColorScheme(
    primary = Green,
    onPrimary = Color.White,
    primaryContainer = MintSurface,
    onPrimaryContainer = Green,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = MintSurface,
    onSurfaceVariant = InkMuted,
    surfaceContainer = MintSurface,
    surfaceContainerHigh = MintSurfaceDeep,
    outline = HairlineColor,
    error = FailRed,
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6FDCA0),
    onPrimary = Color(0xFF00291A),
    primaryContainer = Color(0xFF0B3B28),
    onPrimaryContainer = Color(0xFFB8F2D0),
    background = Color(0xFF050807),
    onBackground = Color(0xFFE4EDE8),
    surface = Color(0xFF0A0F0C),
    onSurface = Color(0xFFE4EDE8),
    surfaceVariant = Color(0xFF15201A),
    onSurfaceVariant = Color(0xFF93A69B),
    surfaceContainer = Color(0xFF101913),
    surfaceContainerHigh = Color(0xFF18241D),
    outline = Color(0xFF24332B),
    error = Color(0xFFFF8A80),
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

val StadiumShape = RoundedCornerShape(50)

@Composable
fun PipraPayTheme(mode: ThemeMode = ThemeMode.AUTO, content: @Composable () -> Unit) {
    val colors = when (mode) {
        ThemeMode.AMOLED -> DarkColors
        ThemeMode.LIGHT -> LightColors
        ThemeMode.AUTO -> if (isSystemInDarkTheme()) DarkColors else LightColors
    }
    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
