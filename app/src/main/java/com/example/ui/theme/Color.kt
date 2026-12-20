package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Calm, authentic messenger accent palettes
enum class AccentOption(
    val key: String,
    val label: String,
    val color: Color,
    val secondary: Color,
    val darkColor: Color,
    val darkSecondary: Color,
    val softLight: Color,
    val softDark: Color,
) {
    INDIGO(
        "indigo", "Azure",
        Color(0xFF2563EB), Color(0xFF1D4ED8),
        Color(0xFF3B82F6), Color(0xFF2563EB),
        Color(0xFFEFF6FF), Color(0xFF172554)
    ),
    SKY(
        "sky", "Teal",
        Color(0xFF0D9488), Color(0xFF0F766E),
        Color(0xFF2DD4BF), Color(0xFF14B8A6),
        Color(0xFFF0FDFA), Color(0xFF134E4A)
    ),
    EMERALD(
        "emerald", "Emerald",
        Color(0xFF059669), Color(0xFF047857),
        Color(0xFF34D399), Color(0xFF10B981),
        Color(0xFFECFDF5), Color(0xFF064E3B)
    ),
    VIOLET(
        "violet", "Indigo",
        Color(0xFF4F46E5), Color(0xFF4338CA),
        Color(0xFF818CF8), Color(0xFF6366F1),
        Color(0xFFEEF2FF), Color(0xFF1E1B4B)
    ),
    ROSE(
        "rose", "Rose",
        Color(0xFFE11D48), Color(0xFFBE123C),
        Color(0xFFFB7185), Color(0xFFF43F5E),
        Color(0xFFFFF1F2), Color(0xFF4C0519)
    ),
    AMBER(
        "amber", "Amber",
        Color(0xFFD97706), Color(0xFFB45309),
        Color(0xFFFBBF24), Color(0xFFF59E0B),
        Color(0xFFFFFBEB), Color(0xFF451A03)
    );

    companion object {
        fun fromKey(key: String): AccentOption = entries.find { it.key == key } ?: INDIGO
    }
}

// Luminous Crystal Frost Light palette (iOS 26 / Liquid Glass inspired)
val LightBgBase = Color(0xFFEAF1FA)
val LightSurface = Color(0xC2FFFFFF)
val LightSurfaceVariant = Color(0x8CDCE7F5)
val LightOnBg = Color(0xFF0C1524)
val LightOnSurfaceVariant = Color(0xFF4F6078)
val LightOutline = Color(0x558CA2BE)
val LightOutlineVariant = Color(0x337089A8)

// Deep Midnight Glass Dark palette (lush translucent depth)
val DarkBgBase = Color(0xFF070B14)
val DarkSurface = Color(0x80121B2B)
val DarkSurfaceVariant = Color(0x731C283E)
val DarkOnBg = Color(0xFFF3F6FC)
val DarkOnSurfaceVariant = Color(0xFF9EB0CA)
val DarkOutline = Color(0x3DFFFFFF)
val DarkOutlineVariant = Color(0x21FFFFFF)

// Clean semantic status colors
val StatusOnline = Color(0xFF22C55E)
val StatusDanger = Color(0xFFEF4444)
val StatusWarning = Color(0xFFF59E0B)
val StatusPremium = Color(0xFF8B5CF6)
val StatusGhost = Color(0xFF06B6D4)
val StatusGold = Color(0xFFEAB308)
val StatusAutoReply = Color(0xFF10B981)

// Tasteful, balanced avatar color pairs
val AvatarPalettes = listOf(
    listOf(Color(0xFF3B82F6), Color(0xFF2563EB)),
    listOf(Color(0xFF0EA5E9), Color(0xFF0284C7)),
    listOf(Color(0xFF10B981), Color(0xFF059669)),
    listOf(Color(0xFF8B5CF6), Color(0xFF7C3AED)),
    listOf(Color(0xFFEC4899), Color(0xFFDB2777)),
    listOf(Color(0xFFF97316), Color(0xFFEA580C)),
    listOf(Color(0xFF14B8A6), Color(0xFF0D9488)),
    listOf(Color(0xFF6366F1), Color(0xFF4F46E5)),
)
