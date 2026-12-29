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
 * PipraPay reference design system (extracted from the provided screenshots).
 * Light-first; AMOLED retained as an override for the paired Settings screen.
 */
enum class ThemeMode(val label: String) { AUTO("Auto (device)"), AMOLED("AMOLED black"), LIGHT("White") }

// ── Tokens (reference-extracted) ─────────────────────────
val Primary        = Color(0xFF5844FB)   // screenshots: #5B49FD
val PrimaryDark    = Color(0xFF4A36E0)
val BgApp          = Color(0xFFF9F9F9)   // screen background
val SurfaceCard    = Color(0xFFFFFFFF)   // cards / top bar
val TextPrimary    = Color(0xFF111111)
val TextSecondary  = Color(0xFF7F8DA0)
val Success        = Color(0xFF22B11F)   // screenshots: #22B21F (STORED pills)
val ErrorRed       = Color(0xFFFF5A5A)
val PillGray       = Color(0xFFE9ECF2)   // neutral pill (Pending)
val UsedBlue       = Color(0xFF5844FB)   // USED pill uses primary
val OutlineIcon    = Color(0xFF9AA3B2)   // inactive nav / outline icons
val Hairline       = Color(0xFFF0F0F3)
val SwitchOff      = Color(0xFFD9DEE7)
val Scrim          = Color(0x99666666)   // bottom-sheet backdrop (screenshots: #666)

// Aliases kept for the not-yet-migrated screens (senders/totals/settings/
// logger/pair still reference the passbook token names; they will be
// redesigned after Payments approval).
val Green = Primary
val GreenBright = Success
val Ink = TextPrimary
val InkMuted = TextSecondary
val HairlineColor = Hairline
val MintSurface = Color(0xFFF4F5F9)
val MintSurfaceDeep = Color(0xFFE9ECF2)

private val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

private val AppTypography = Typography(
    displaySmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 32.sp),
    headlineSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 19.sp),
    titleMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
    bodyLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 13.sp),
    bodySmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 11.sp),
    labelLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 13.sp),
    labelMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 11.sp),
    labelSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 9.5.sp),
)

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEFEFFE),
    onPrimaryContainer = PrimaryDark,
    background = BgApp,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF4F5F9),
    onSurfaceVariant = TextSecondary,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceCard,
    outline = Hairline,
    error = ErrorRed,
    onError = Color.White,
)

private val AmoledColors = darkColorScheme(
    primary = Color(0xFF8B7CFF),
    onPrimary = Color(0xFF0E0637),
    primaryContainer = Color(0xFF231A5C),
    onPrimaryContainer = Color(0xFFD9D4FF),
    background = Color.Black,
    onBackground = Color(0xFFEDEDF2),
    surface = Color(0xFF0A0A0C),
    onSurface = Color(0xFFEDEDF2),
    surfaceVariant = Color(0xFF17171B),
    onSurfaceVariant = Color(0xFF9AA3B2),
    surfaceContainer = Color(0xFF101013),
    surfaceContainerHigh = Color(0xFF16161A),
    outline = Color(0xFF232329),
    error = Color(0xFFFF8080),
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),   // card radius — brief token
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

val SheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
val StadiumShape = RoundedCornerShape(50)

@Composable
fun PipraPayTheme(mode: ThemeMode = ThemeMode.AUTO, content: @Composable () -> Unit) {
    val colors = when (mode) {
        ThemeMode.AMOLED -> AmoledColors
        ThemeMode.LIGHT -> LightColors
        ThemeMode.AUTO -> if (isSystemInDarkTheme()) AmoledColors else LightColors
    }
    MaterialTheme(colorScheme = colors, typography = AppTypography, shapes = AppShapes, content = content)
}
