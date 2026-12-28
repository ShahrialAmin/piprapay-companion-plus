package com.piprapay.companionplus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Design tokens: pure AMOLED black, permanent by design (no light/dynamic theme).
 * All screens consume MaterialTheme colorScheme/typography — never hardcode colors.
 */
private val AmoledColors = darkColorScheme(
    primary = Color(0xFF4ADE80),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF0E2A1D),
    onPrimaryContainer = Color(0xFF9CF2C3),
    secondary = Color(0xFF86EFAC),
    onSecondary = Color.Black,
    background = Color.Black,
    onBackground = Color(0xFFE6E6E6),
    surface = Color.Black,
    onSurface = Color(0xFFE6E6E6),
    surfaceVariant = Color(0xFF111111),
    onSurfaceVariant = Color(0xFF9E9E9E),
    outline = Color(0xFF2E2E2E),
    error = Color(0xFFFF6B6B),
    onError = Color.Black,
)

@Composable
fun PipraPayTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = AmoledColors, content = content)
