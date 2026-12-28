package com.piprapay.companionplus.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Design tokens: deep navy-black surfaces, royal blue accents, subtle elevation
 * via blue-tinted cards. Permanent dark by design — all screens read colors
 * from MaterialTheme.colorScheme only.
 */
private val RoyalBlue = Color(0xFF2D7DFF)
private val RoyalBlueBright = Color(0xFF5AA2FF)

private val NavyColors = darkColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0A2A5C),
    onPrimaryContainer = Color(0xFFBAD4FF),
    secondary = RoyalBlueBright,
    onSecondary = Color.Black,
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
    onError = Color.White,
)

private val CompactShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun PipraPayTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = NavyColors, shapes = CompactShapes, content = content)
