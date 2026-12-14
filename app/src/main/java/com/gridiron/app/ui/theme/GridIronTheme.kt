package com.gridiron.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val GridIronShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
)

private fun GridIronThemeInfo.toColorScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = primary,
        onPrimary = Color(0xFF120A04),
        primaryContainer = primary.copy(alpha = 0.22f),
        onPrimaryContainer = content,
        secondary = secondary,
        onSecondary = Color(0xFF120A04),
        secondaryContainer = secondary.copy(alpha = 0.16f),
        onSecondaryContainer = content,
        tertiary = accent,
        onTertiary = Color(0xFF120A04),
        background = canvas,
        onBackground = content,
        surface = surface,
        onSurface = content,
        surfaceVariant = surface,
        onSurfaceVariant = content.copy(alpha = 0.72f),
        outline = outline,
        error = Color(0xFFF87171),
        onError = Color(0xFF1F0909),
        errorContainer = Color(0xFF3B151A),
        onErrorContainer = Color(0xFFFECACA),
    )
} else {
    lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = primary.copy(alpha = 0.15f),
        onPrimaryContainer = content,
        secondary = secondary,
        onSecondary = Color.White,
        secondaryContainer = secondary.copy(alpha = 0.12f),
        onSecondaryContainer = content,
        tertiary = accent,
        onTertiary = Color.White,
        background = canvas,
        onBackground = content,
        surface = surface,
        onSurface = content,
        surfaceVariant = canvas,
        onSurfaceVariant = content.copy(alpha = 0.72f),
        outline = outline,
        error = Color(0xFFDC2626),
        onError = Color.White,
        errorContainer = Color(0xFFFEE2E2),
        onErrorContainer = Color(0xFF7F1D1D),
    )
}

@Composable
fun GridIronTheme(
    themeId: String = ThemeCatalog.SYSTEM,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val info = ThemeCatalog.resolve(themeId, darkTheme)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !info.isDark
            controller.isAppearanceLightNavigationBars = !info.isDark
        }
    }
    MaterialTheme(
        colorScheme = info.toColorScheme(),
        shapes = GridIronShapes,
        content = content,
    )
}
