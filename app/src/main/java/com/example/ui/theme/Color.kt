package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Rich multi-stop accent palettes for next-gen Uchqun aesthetic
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
        "indigo", "Cosmic Indigo",
        Color(0xFF4F46E5), Color(0xFF06B6D4),
        Color(0xFF7C73FF), Color(0xFF22D3EE),
        Color(0xFFECEDFF), Color(0xFF1E2252)
    ),
    SKY(
        "sky", "Neon Cyan",
        Color(0xFF0284C7), Color(0xFF6366F1),
        Color(0xFF38BDF8), Color(0xFF818CF8),
        Color(0xFFE0F2FE), Color(0xFF0E2C47)
    ),
    EMERALD(
        "emerald", "Aurora Mint",
        Color(0xFF059669), Color(0xFF06B6D4),
        Color(0xFF34D399), Color(0xFF22D3EE),
        Color(0xFFD1FAE5), Color(0xFF0D3326)
    ),
    VIOLET(
        "violet", "Royal Prism",
        Color(0xFF7C3AED), Color(0xFFEC4899),
        Color(0xFFA78BFA), Color(0xFFF472B6),
        Color(0xFFF3E8FF), Color(0xFF2E1A52)
    ),
    ROSE(
        "rose", "Sunset Ember",
        Color(0xFFE11D48), Color(0xFFF59E0B),
        Color(0xFFFB7185), Color(0xFFFBBF24),
        Color(0xFFFFE4E6), Color(0xFF471625)
    ),
    AMBER(
        "amber", "Solar Gold",
        Color(0xFFEA580C), Color(0xFFEC4899),
        Color(0xFFFB923C), Color(0xFFF472B6),
        Color(0xFFFFEDD5), Color(0xFF441F0E)
    );

    companion object {
        fun fromKey(key: String): AccentOption = entries.find { it.key == key } ?: INDIGO
    }
}

// Ultra-clean frosted Light tokens
val LightBgBase = Color(0xFFEBF0FA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE2E9F7)
val LightOnBg = Color(0xFF0A1224)
val LightOnSurfaceVariant = Color(0xFF4E5E7A)
val LightOutline = Color(0xFFC2CEE4)
val LightOutlineVariant = Color(0xFFD8E1F0)

// Deep obsidian-sapphire Dark tokens
val DarkBgBase = Color(0xFF040711)
val DarkSurface = Color(0xFF0B1120)
val DarkSurfaceVariant = Color(0xFF131D33)
val DarkOnBg = Color(0xFFF4F7FF)
val DarkOnSurfaceVariant = Color(0xFF8FA2C2)
val DarkOutline = Color(0xFF263554)
val DarkOutlineVariant = Color(0xFF18243C)

// Semantic glow status colors
val StatusOnline = Color(0xFF10F5A0)
val StatusDanger = Color(0xFFFF4D6D)
val StatusWarning = Color(0xFFFFB703)
val StatusPremium = Color(0xFFB565FF)
val StatusGhost = Color(0xFF00E5FF)
val StatusGold = Color(0xFFFFD166)
val StatusAutoReply = Color(0xFF22E58B)

// Rich luminous avatar gradients
val AvatarPalettes = listOf(
    listOf(Color(0xFF5B5FEF), Color(0xFF22D3EE)),
    listOf(Color(0xFF0EA5E9), Color(0xFF6366F1)),
    listOf(Color(0xFF10B981), Color(0xFF06B6D4)),
    listOf(Color(0xFF8B5CF6), Color(0xFFEC4899)),
    listOf(Color(0xFFF43F5E), Color(0xFFFB923C)),
    listOf(Color(0xFFEA580C), Color(0xFFEAB308)),
    listOf(Color(0xFF14B8A6), Color(0xFF3B82F6)),
    listOf(Color(0xFF6366F1), Color(0xFFD946EF)),
)
