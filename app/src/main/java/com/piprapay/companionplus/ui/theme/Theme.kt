package com.piprapay.companionplus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Design system: clean minimalist soft-surface fintech light mode.
 *  - Background pure white; cards flat tonal #F4F5F7 (no shadows, no borders)
 *  - Indigo #4F46E5 primary; stadium buttons (50% radius)
 *  - Emerald #22C55E status badges; slate text hierarchy (#111827 / #6B7280)
 *  - AMOLED / White overrides available in Settings.
 */
enum class ThemeMode(val label: String) { AUTO("Auto (device)"), AMOLED("AMOLED black"), LIGHT("White") }

// Core palette
val Indigo = Color(0xFF4F46E5)
val IndigoDark = Color(0xFF3730A3)
val Emerald = Color(0xFF22C55E)
val Charcoal = Color(0xFF111827)
val Slate = Color(0xFF6B7280)
val SurfaceSoft = Color(0xFFF4F5F7)
val SurfaceSoftAlt = Color(0xFFF3F4F6)
val Hairline = Color(0xFFE5E7EB)
val ChipGray = Color(0xFFE5E7EB)
val SwitchOff = Color(0xFFD1D5DB)

private val LightColors = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEF0FF),
    onPrimaryContainer = IndigoDark,
    secondary = Indigo,
    onSecondary = Color.White,
    background = Color.White,
    onBackground = Charcoal,
    surface = Color.White,
    onSurface = Charcoal,
    surfaceVariant = SurfaceSoft,
    onSurfaceVariant = Slate,
    surfaceContainer = SurfaceSoft,
    surfaceContainerHigh = SurfaceSoftAlt,
    surfaceContainerHighest = Color(0xFFEBECF0),
    outline = Hairline,
    outlineVariant = Hairline,
    error = Color(0xFFE11D48),
    onError = Color.White,
)

private val AmoledColors = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF1E1B4B),
    onPrimaryContainer = Color(0xFFC7D2FE),
    background = Color.Black,
    onBackground = Color(0xFFF3F4F6),
    surface = Color.Black,
    onSurface = Color(0xFFF3F4F6),
    surfaceVariant = Color(0xFF121212),
    onSurfaceVariant = Color(0xFF9CA3AF),
    surfaceContainer = Color(0xFF0E0E0E),
    surfaceContainerHigh = Color(0xFF161616),
    outline = Color(0xFF262626),
    error = Color(0xFFF87171),
)

/** Fintech shapes: 16dp cards, 12dp segmented bars, stadium buttons. */
val FintechShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/** Stadium/pill shape for primary buttons (50% corner radius). */
val StadiumShape = RoundedCornerShape(50)

@Composable
fun PipraPayTheme(mode: ThemeMode = ThemeMode.AUTO, content: @Composable () -> Unit) {
    val colors = when (mode) {
        ThemeMode.AMOLED -> AmoledColors
        ThemeMode.LIGHT -> LightColors
        ThemeMode.AUTO -> if (isSystemInDarkTheme()) AmoledColors else LightColors
    }
    MaterialTheme(colorScheme = colors, shapes = FintechShapes, content = content)
}
