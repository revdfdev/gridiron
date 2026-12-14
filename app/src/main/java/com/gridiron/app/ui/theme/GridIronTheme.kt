package com.gridiron.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CyanNightColorScheme = darkColorScheme(
    primary = Color(0xFF22D3EE),
    onPrimary = Color(0xFF06131A),
    primaryContainer = Color(0xFF0E3A4B),
    onPrimaryContainer = Color(0xFFA5F3FC),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF06131A),
    secondaryContainer = Color(0xFF132C3E),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = Color(0xFFA5F3FC),
    onTertiary = Color(0xFF06131A),
    background = Color(0xFF0A1018),
    onBackground = Color(0xFFE0EEF8),
    surface = Color(0xFF101822),
    onSurface = Color(0xFFE0EEF8),
    surfaceVariant = Color(0xFF162230),
    onSurfaceVariant = Color(0xFF94ADC2),
    outline = Color(0xFF26384B),
    error = Color(0xFFF87171),
    onError = Color(0xFF1F0909),
    errorContainer = Color(0xFF3B151A),
    onErrorContainer = Color(0xFFFECACA),
)

private val CyanDaylightColorScheme = lightColorScheme(
    primary = Color(0xFF008DC4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6F1FC),
    onPrimaryContainer = Color(0xFF062C3E),
    secondary = Color(0xFF00B8E6),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE2F5FC),
    onSecondaryContainer = Color(0xFF0B2336),
    tertiary = Color(0xFF2563EB),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF0F8FD),
    onBackground = Color(0xFF0B2336),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0B2336),
    surfaceVariant = Color(0xFFE4F0F8),
    onSurfaceVariant = Color(0xFF476278),
    outline = Color(0xFFC2D8E8),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
)

private val GridIronShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
)

@Composable
fun GridIronTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) CyanNightColorScheme else CyanDaylightColorScheme,
        shapes = GridIronShapes,
        content = content,
    )
}
