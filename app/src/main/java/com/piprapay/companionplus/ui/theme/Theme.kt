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
 * Theme system:
 *  - AUTO (default): follows the device — dark => AMOLED black, light => white mode
 *  - AMOLED: pure black, permanent
 *  - LIGHT: white mode, permanent
 * Selection persists in DataStore; UI reads it through MainViewModel.themeMode.
 */
enum class ThemeMode(val label: String) { AUTO("Auto (device)"), AMOLED("AMOLED black"), LIGHT("White") }

private val RoyalBlue = Color(0xFF2D7DFF)

private val AmoledColors = darkColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0A2A5C),
    onPrimaryContainer = Color(0xFFBAD4FF),
    secondary = Color(0xFF5AA2FF),
    background = Color.Black,
    onBackground = Color(0xFFE8EAF0),
    surface = Color.Black,
    onSurface = Color(0xFFE8EAF0),
    surfaceVariant = Color(0xFF111111),
    onSurfaceVariant = Color(0xFF9AA3B5),
    surfaceContainer = Color(0xFF0D0D0D),
    surfaceContainerHigh = Color(0xFF141414),
    outline = Color(0xFF262626),
    error = Color(0xFFFF5A6E),
)

private val NavyDark = darkColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0A2A5C),
    onPrimaryContainer = Color(0xFFBAD4FF),
    secondary = Color(0xFF5AA2FF),
    background = Color(0xFF070B14),
    onBackground = Color(0xFFE8EAF0),
    surface = Color(0xFF0A0F1A),
    onSurface = Color(0xFFE8EAF0),
    surfaceVariant = Color(0xFF101828),
    onSurfaceVariant = Color(0xFF8B95A8),
    surfaceContainer = Color(0xFF0D1524),
    surfaceContainerHigh = Color(0xFF121D33),
    outline = Color(0xFF273248),
    error = Color(0xFFFF5A6E),
)

private val LightColors = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE9FF),
    onPrimaryContainer = Color(0xFF002B66),
    secondary = Color(0xFF1B5FD0),
    background = Color(0xFFF7F9FF),
    onBackground = Color(0xFF11151E),
    surface = Color.White,
    onSurface = Color(0xFF11151E),
    surfaceVariant = Color(0xFFE4E9F4),
    onSurfaceVariant = Color(0xFF4A5568),
    surfaceContainer = Color(0xFFEEF2FA),
    surfaceContainerHigh = Color(0xFFE4E9F4),
    outline = Color(0xFFC4CCDD),
    error = Color(0xFFC62828),
)

private val CompactShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun PipraPayTheme(mode: ThemeMode = ThemeMode.AUTO, content: @Composable () -> Unit) {
    val colors = when (mode) {
        ThemeMode.AMOLED -> AmoledColors
        ThemeMode.LIGHT -> LightColors
        ThemeMode.AUTO -> if (isSystemInDarkTheme()) AmoledColors else LightColors
    }
    MaterialTheme(colorScheme = colors, shapes = CompactShapes, content = content)
}
