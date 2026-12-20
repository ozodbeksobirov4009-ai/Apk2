package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class UchqunExtendedColors(
    val isDark: Boolean,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassSurfaceElevated: Color,
    val glassBorder: Color,
    val glassBorderTop: Color,
    val bubbleIn: Color,
    val bubbleOut: Color,
    val bubbleOutEnd: Color,
    val bubbleOutContent: Color,
    val bubbleInContent: Color,
    val subtleText: Color,
    val accent: Color,
    val accentSecondary: Color,
    val accentSoft: Color,
    val wallpaperOverlay: Color,
    val shimmer: Color,
    val cardGlow: Color,
) {
    val accentGradient: Brush get() = Brush.linearGradient(listOf(accent, accentSecondary))
    val bubbleOutGradient: Brush get() = Brush.linearGradient(listOf(bubbleOut, bubbleOutEnd))
    val specularBorder: Brush get() = Brush.verticalGradient(listOf(glassBorderTop, glassBorder))
}

val LocalUchqunColors = staticCompositionLocalOf {
    UchqunExtendedColors(
        isDark = true,
        glassSurface = Color(0xAD0D1529),
        glassSurfaceStrong = Color(0xE80A1020),
        glassSurfaceElevated = Color(0xCC131F3A),
        glassBorder = Color(0x1CFFFFFF),
        glassBorderTop = Color(0x45FFFFFF),
        bubbleIn = Color(0xD9111C33),
        bubbleOut = Color(0xFF4F46E5),
        bubbleOutEnd = Color(0xFF7C3AED),
        bubbleOutContent = Color.White,
        bubbleInContent = DarkOnBg,
        subtleText = DarkOnSurfaceVariant,
        accent = AccentOption.INDIGO.darkColor,
        accentSecondary = AccentOption.INDIGO.darkSecondary,
        accentSoft = AccentOption.INDIGO.softDark,
        wallpaperOverlay = Color(0x66030610),
        shimmer = Color(0x28FFFFFF),
        cardGlow = Color(0x337C73FF),
    )
}

object UchqunTheme {
    val colors: UchqunExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalUchqunColors.current
}

private val UchqunShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun UchqunAppTheme(
    themeMode: String = "dark",
    accentKey: String = "indigo",
    fontKey: String = "jakarta",
    fontSizeSp: Float = 15.5f,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val accent = AccentOption.fromKey(accentKey)
    val fontOption = FontOption.fromKey(fontKey)

    val colorScheme: ColorScheme = if (isDark) {
        darkColorScheme(
            primary = accent.darkColor,
            onPrimary = Color.White,
            primaryContainer = accent.softDark,
            onPrimaryContainer = Color(0xFFF3F6FF),
            secondary = accent.darkSecondary,
            onSecondary = Color(0xFF031B24),
            secondaryContainer = Color(0xFF102A3D),
            onSecondaryContainer = Color(0xFFC7F6FF),
            tertiary = StatusPremium,
            onTertiary = Color.White,
            background = DarkBgBase,
            onBackground = DarkOnBg,
            surface = DarkSurface,
            onSurface = DarkOnBg,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkOnSurfaceVariant,
            outline = DarkOutline,
            outlineVariant = DarkOutlineVariant,
            error = StatusDanger,
            onError = Color.White,
        )
    } else {
        lightColorScheme(
            primary = accent.color,
            onPrimary = Color.White,
            primaryContainer = accent.softLight,
            onPrimaryContainer = Color(0xFF0A1224),
            secondary = accent.secondary,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE0F2FE),
            onSecondaryContainer = Color(0xFF082F49),
            tertiary = StatusPremium,
            onTertiary = Color.White,
            background = LightBgBase,
            onBackground = LightOnBg,
            surface = LightSurface,
            onSurface = LightOnBg,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightOnSurfaceVariant,
            outline = LightOutline,
            outlineVariant = LightOutlineVariant,
            error = StatusDanger,
            onError = Color.White,
        )
    }

    val extended = if (isDark) {
        UchqunExtendedColors(
            isDark = true,
            glassSurface = Color(0xB30C1427),
            glassSurfaceStrong = Color(0xEB080E1C),
            glassSurfaceElevated = Color(0xD414213B),
            glassBorder = Color(0x1CFFFFFF),
            glassBorderTop = Color(0x4AFFFFFF),
            bubbleIn = Color(0xDB121E36),
            bubbleOut = accent.color,
            bubbleOutEnd = accent.secondary,
            bubbleOutContent = Color.White,
            bubbleInContent = DarkOnBg,
            subtleText = DarkOnSurfaceVariant,
            accent = accent.darkColor,
            accentSecondary = accent.darkSecondary,
            accentSoft = accent.softDark,
            wallpaperOverlay = Color(0x5203060F),
            shimmer = Color(0x28FFFFFF),
            cardGlow = accent.darkColor.copy(alpha = 0.24f),
        )
    } else {
        UchqunExtendedColors(
            isDark = false,
            glassSurface = Color(0xD9FFFFFF),
            glassSurfaceStrong = Color(0xF5FFFFFF),
            glassSurfaceElevated = Color(0xF2FFFFFF),
            glassBorder = Color(0x88CFD8EB),
            glassBorderTop = Color(0xFFFFFFFF),
            bubbleIn = Color(0xF5FFFFFF),
            bubbleOut = accent.color,
            bubbleOutEnd = accent.secondary,
            bubbleOutContent = Color.White,
            bubbleInContent = LightOnBg,
            subtleText = LightOnSurfaceVariant,
            accent = accent.color,
            accentSecondary = accent.secondary,
            accentSoft = accent.softLight,
            wallpaperOverlay = Color(0x2EEAF1FC),
            shimmer = Color(0x44FFFFFF),
            cardGlow = accent.color.copy(alpha = 0.18f),
        )
    }

    CompositionLocalProvider(LocalUchqunColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildUchqunTypography(fontOption.family, fontSizeSp),
            shapes = UchqunShapes,
            content = content,
        )
    }
}
