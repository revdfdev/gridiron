package com.gridiron.app.ui.theme

import androidx.compose.ui.graphics.Color

data class GridIronThemeInfo(
    val id: String,
    val name: String,
    val group: String,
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
        GridIronThemeInfo("gridiron-orange", "GridIron Orange", "GridIron Originals", true, Color(0xFF171412), Color(0xFF0D0B0A), Color(0xFFF97316), Color(0xFFFB923C), Color(0xFFFDBA74), Color(0xFFF5EFEA), Color(0xFF332922)),
        GridIronThemeInfo("gridiron-orange-light", "GridIron Daylight", "GridIron Originals", false, Color(0xFFFFFFFF), Color(0xFFFFF7ED), Color(0xFFEA580C), Color(0xFFF97316), Color(0xFFC2410C), Color(0xFF1F1610), Color(0xFFFED7AA)),
        GridIronThemeInfo("mk-cyan-night", "Cyan Night", "mkodekar Originals", true, Color(0xFF101822), Color(0xFF0A1018), Color(0xFF22D3EE), Color(0xFF38BDF8), Color(0xFFA5F3FC), Color(0xFFE0EEF8), Color(0xFF26384B)),
        GridIronThemeInfo("mk-paranoid-black", "Paranoid Black", "mkodekar Originals", true, Color(0xFF050505), Color(0xFF000000), Color(0xFF00E5FF), Color(0xFF18FFFF), Color(0xFF80F4FF), Color(0xFFE8FBFF), Color(0xFF1F2937)),
        GridIronThemeInfo("mk-holo-blue", "Holo Blue", "mkodekar Originals", true, Color(0xFF1D2125), Color(0xFF121417), Color(0xFF33B5E5), Color(0xFF00D2FF), Color(0xFF8ADCF5), Color(0xFFE9EEF1), Color(0xFF2F363D)),
        GridIronThemeInfo("mk-cyan-daylight", "Cyan Daylight", "mkodekar Originals", false, Color(0xFFFFFFFF), Color(0xFFF0F8FD), Color(0xFF008DC4), Color(0xFF00B8E6), Color(0xFF2563EB), Color(0xFF0B2336), Color(0xFFC2D8E8)),
        GridIronThemeInfo("modern-light", "Modern Light", "Light Themes", false, Color(0xFFFFFFFF), Color(0xFFF7FAF9), Color(0xFFF03A47), Color(0xFF1F01B9), Color(0xFF00AFB5), Color(0xFF363636), Color(0xFFD9E2EC)),
        GridIronThemeInfo("solarized-light", "Solarized Light", "Light Themes", false, Color(0xFFFDF6E3), Color(0xFFEEE8D5), Color(0xFF268BD2), Color(0xFF2AA198), Color(0xFFD33682), Color(0xFF657B83), Color(0xFFD5CEBE)),
        GridIronThemeInfo("paper", "Paper", "Light Themes", false, Color(0xFFFDFBF7), Color(0xFFF6F1E9), Color(0xFFB45309), Color(0xFF6B7F5B), Color(0xFF6B7F5B), Color(0xFF2B2620), Color(0xFFE2D8C8)),
        GridIronThemeInfo("modern-dark", "Modern Dark", "Dark Themes", true, Color(0xFF18181B), Color(0xFF27272A), Color(0xFFF03A47), Color(0xFF543CF7), Color(0xFF00AFB5), Color(0xFFF8FAFC), Color(0xFF3F3F46)),
        GridIronThemeInfo("solarized-dark", "Solarized Dark", "Dark Themes", true, Color(0xFF002B36), Color(0xFF073642), Color(0xFF268BD2), Color(0xFF2AA198), Color(0xFFD33682), Color(0xFF839496), Color(0xFF174A57)),
        GridIronThemeInfo("midnight-rose", "Midnight Rose", "Dark Themes", true, Color(0xFF1A1523), Color(0xFF231D2F), Color(0xFFFF7EB6), Color(0xFFBE95FF), Color(0xFF33B1FF), Color(0xFFE0D4EB), Color(0xFF362C47)),
        GridIronThemeInfo("charcoal", "Charcoal", "Dark Themes", true, Color(0xFF121110), Color(0xFF1A1817), Color(0xFFC65A1E), Color(0xFF8A7352), Color(0xFF5F6B74), Color(0xFFE6DFD4), Color(0xFF2C2724)),
        GridIronThemeInfo("terminal", "Terminal", "Dark Themes", true, Color(0xFF0A0E0A), Color(0xFF0D130D), Color(0xFF39FF14), Color(0xFF00FFFF), Color(0xFFFF8800), Color(0xFF39FF14), Color(0xFF1D331D)),
        GridIronThemeInfo("glass-light", "Glass Light", "Design & Morphism", false, Color(0xFFFFFFFF), Color(0xFFF5F7F8), Color(0xFF007AFF), Color(0xFFAF52DE), Color(0xFFFF375F), Color(0xFF1D1D1F), Color(0xFFD1D5DB)),
        GridIronThemeInfo("glass-dark", "Glass Dark", "Design & Morphism", true, Color(0xFF1E1E1E), Color(0xFF2A2A2A), Color(0xFF0A84FF), Color(0xFFBF5AF2), Color(0xFFFF375F), Color(0xFFF5F5F7), Color(0xFF3A3A3C)),
        GridIronThemeInfo("one-dark-pro", "One Dark Pro", "Brands & Ecosystem", true, Color(0xFF282C34), Color(0xFF21252B), Color(0xFF61AFEF), Color(0xFF98C379), Color(0xFFC678DD), Color(0xFFABB2BF), Color(0xFF3B4048)),
        GridIronThemeInfo("dracula", "Dracula", "Brands & Ecosystem", true, Color(0xFF282A36), Color(0xFF21222C), Color(0xFFFF79C6), Color(0xFFBD93F9), Color(0xFFFFB86C), Color(0xFFF8F8F2), Color(0xFF44475A)),
        GridIronThemeInfo("monokai", "Monokai", "Brands & Ecosystem", true, Color(0xFF272822), Color(0xFF1E1F1C), Color(0xFFF92672), Color(0xFFAE81FF), Color(0xFFA6E22E), Color(0xFFF8F8F2), Color(0xFF3E3D32)),
        GridIronThemeInfo("abyssal-monarch", "Abyssal Monarch", "Atmospheric", true, Color(0xFF030712), Color(0xFF060D1F), Color(0xFFC084FC), Color(0xFF9333EA), Color(0xFFD8B4FE), Color(0xFFFAF5FF), Color(0xFF2E1065)),
        GridIronThemeInfo("desert-alchemy", "Desert Alchemy", "Atmospheric", true, Color(0xFF030A05), Color(0xFF06150B), Color(0xFF10B981), Color(0xFF059669), Color(0xFFF59E0B), Color(0xFFFFFFFF), Color(0xFF064E3B)),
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
