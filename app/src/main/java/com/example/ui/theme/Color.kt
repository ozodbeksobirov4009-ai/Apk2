package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Accent palette options matching Uchqun design system
enum class AccentOption(val key: String, val label: String, val color: Color, val darkColor: Color, val softLight: Color, val softDark: Color) {
    INDIGO("indigo", "Indigo", Color(0xFF4B4DED), Color(0xFF7B7EFF), Color(0xFFECEDFF), Color(0xFF1F2250)),
    SKY("sky", "Sky", Color(0xFF2481CC), Color(0xFF56B2FF), Color(0xFFE6F3FF), Color(0xFF12304D)),
    EMERALD("emerald", "Emerald", Color(0xFF16A34A), Color(0xFF4ADE80), Color(0xFFE6F9ED), Color(0xFF113822)),
    VIOLET("violet", "Violet", Color(0xFF8B5CF6), Color(0xFFB394FF), Color(0xFFF3EEFF), Color(0xFF2B1C54)),
    ROSE("rose", "Rose", Color(0xFFE11D48), Color(0xFFFF6B8A), Color(0xFFFFEBEF), Color(0xFF4A1422)),
    AMBER("amber", "Amber", Color(0xFFEA580C), Color(0xFFFF9257), Color(0xFFFFF1E8), Color(0xFF48210E));

    companion object {
        fun fromKey(key: String): AccentOption = entries.find { it.key == key } ?: INDIGO
    }
}

// Liquid-glass Light Palette Tokens
val LightBgBase = Color(0xFFEEF3FA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE4ECF6)
val LightSurfaceGlass = Color(0xCCFFFFFF)
val LightBorderGlass = Color(0xAAFFFFFF)
val LightOutline = Color(0xFFC6D2E3)
val LightOutlineVariant = Color(0xFFDCE4F0)
val LightOnBg = Color(0xFF0E1726)
val LightOnSurfaceVariant = Color(0xFF52627A)
val LightBubbleIn = Color(0xEBFFFFFF)
val LightBubbleOut = Color(0xFF4B4DED)

// Liquid-glass Dark Palette Tokens
val DarkBgBase = Color(0xFF070C17)
val DarkSurface = Color(0xFF101929)
val DarkSurfaceVariant = Color(0xFF182438)
val DarkSurfaceGlass = Color(0xB810192A)
val DarkBorderGlass = Color(0x28FFFFFF)
val DarkOutline = Color(0xFF2D3F5B)
val DarkOutlineVariant = Color(0xFF1D2A3F)
val DarkOnBg = Color(0xFFF1F5FC)
val DarkOnSurfaceVariant = Color(0xFF93A4BE)
val DarkBubbleIn = Color(0xD9152236)
val DarkBubbleOut = Color(0xFF5E60F5)

// Semantic status tokens
val StatusOnline = Color(0xFF22C55E)
val StatusDanger = Color(0xFFEF4444)
val StatusWarning = Color(0xFFF59E0B)
val StatusPremium = Color(0xFF9333EA)
val StatusGhost = Color(0xFF06B6D4)
val StatusGold = Color(0xFFEAB308)

// Avatar gradient palette
val AvatarPalettes = listOf(
    listOf(Color(0xFF4B4DED), Color(0xFF7B7EFF)),
    listOf(Color(0xFF0284C7), Color(0xFF38BDF8)),
    listOf(Color(0xFF16A34A), Color(0xFF4ADE80)),
    listOf(Color(0xFF9333EA), Color(0xFFC084FC)),
    listOf(Color(0xFFE11D48), Color(0xFFFB7185)),
    listOf(Color(0xFFEA580C), Color(0xFFFB923C)),
    listOf(Color(0xFF0D9488), Color(0xFF2DD4BF)),
    listOf(Color(0xFF4F46E5), Color(0xFFEC4899)),
)
