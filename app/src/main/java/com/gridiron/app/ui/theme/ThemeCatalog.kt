package com.gridiron.app.ui.theme

import androidx.compose.ui.graphics.Color

data class GridIronThemeInfo(
    val id: String,
    val name: String,
    val isDark: Boolean,
    val surface: Color,
    val canvas: Color,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val content: Color,
    val outline: Color,
)

object ThemeCatalog {
    const val SYSTEM = "system"
    const val DARK_DEFAULT = "gridiron-orange"
    const val LIGHT_DEFAULT = "gridiron-orange-light"

    val all: List<GridIronThemeInfo> = listOf(
        GridIronThemeInfo(
            id = "gridiron-orange",
            name = "GridIron Orange",
            isDark = true,
            surface = Color(0xFF171412),
            canvas = Color(0xFF0D0B0A),
            primary = Color(0xFFF97316),
            secondary = Color(0xFFFB923C),
            accent = Color(0xFFFDBA74),
            content = Color(0xFFF5EFEA),
            outline = Color(0xFF332922),
        ),
        GridIronThemeInfo(
            id = "gridiron-orange-light",
            name = "GridIron Daylight",
            isDark = false,
            surface = Color(0xFFFFFFFF),
            canvas = Color(0xFFFFF7ED),
            primary = Color(0xFFEA580C),
            secondary = Color(0xFFF97316),
            accent = Color(0xFFC2410C),
            content = Color(0xFF1F1610),
            outline = Color(0xFFFED7AA),
        ),
        GridIronThemeInfo(
            id = "mk-cyan-night",
            name = "Cyan Night",
            isDark = true,
            surface = Color(0xFF101822),
            canvas = Color(0xFF0A1018),
            primary = Color(0xFF22D3EE),
            secondary = Color(0xFF38BDF8),
            accent = Color(0xFFA5F3FC),
            content = Color(0xFFE0EEF8),
            outline = Color(0xFF26384B),
        ),
        GridIronThemeInfo(
            id = "mk-cyan-daylight",
            name = "Cyan Daylight",
            isDark = false,
            surface = Color(0xFFFFFFFF),
            canvas = Color(0xFFF0F8FD),
            primary = Color(0xFF008DC4),
            secondary = Color(0xFF00B8E6),
            accent = Color(0xFF2563EB),
            content = Color(0xFF0B2336),
            outline = Color(0xFFC2D8E8),
        ),
        GridIronThemeInfo(
            id = "mk-paranoid-black",
            name = "Paranoid Black",
            isDark = true,
            surface = Color(0xFF050505),
            canvas = Color(0xFF000000),
            primary = Color(0xFFF97316),
            secondary = Color(0xFF00E5FF),
            accent = Color(0xFFFDBA74),
            content = Color(0xFFF4F4F5),
            outline = Color(0xFF27272A),
        ),
        GridIronThemeInfo(
            id = "charcoal",
            name = "Charcoal",
            isDark = true,
            surface = Color(0xFF161413),
            canvas = Color(0xFF100F0E),
            primary = Color(0xFFC65A1E),
            secondary = Color(0xFF8A7352),
            accent = Color(0xFF5F6B74),
            content = Color(0xFFE6DFD4),
            outline = Color(0xFF2C2724),
        ),
        GridIronThemeInfo(
            id = "terminal",
            name = "Terminal",
            isDark = true,
            surface = Color(0xFF0A0E0A),
            canvas = Color(0xFF060906),
            primary = Color(0xFF39FF14),
            secondary = Color(0xFF00FFFF),
            accent = Color(0xFFFF8800),
            content = Color(0xFF39FF14),
            outline = Color(0xFF1D331D),
        ),
        GridIronThemeInfo(
            id = "solarized-dark",
            name = "Solarized Dark",
            isDark = true,
            surface = Color(0xFF073642),
            canvas = Color(0xFF002B36),
            primary = Color(0xFFCB4B16),
            secondary = Color(0xFF268BD2),
            accent = Color(0xFF2AA198),
            content = Color(0xFF93A1A1),
            outline = Color(0xFF174A57),
        ),
    )

    fun resolve(themeId: String, systemDark: Boolean): GridIronThemeInfo {
        if (themeId == SYSTEM || themeId.isBlank()) {
            val fallbackId = if (systemDark) DARK_DEFAULT else LIGHT_DEFAULT
            return all.first { it.id == fallbackId }
        }
        return all.firstOrNull { it.id == themeId }
            ?: all.first { it.id == if (systemDark) DARK_DEFAULT else LIGHT_DEFAULT }
    }
}
