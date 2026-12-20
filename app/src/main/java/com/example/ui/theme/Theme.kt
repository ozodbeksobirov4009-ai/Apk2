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
        glassSurface = DarkSurface,
        glassSurfaceStrong = DarkSurface,
        glassSurfaceElevated = DarkSurfaceVariant,
        glassBorder = DarkOutlineVariant,
        glassBorderTop = DarkOutlineVariant,
        bubbleIn = Color(0xFF1D232C),
        bubbleOut = Color(0xFF2563EB),
        bubbleOutEnd = Color(0xFF2563EB),
        bubbleOutContent = Color.White,
        bubbleInContent = DarkOnBg,
        subtleText = DarkOnSurfaceVariant,
        accent = AccentOption.INDIGO.darkColor,
        accentSecondary = AccentOption.INDIGO.darkSecondary,
        accentSoft = AccentOption.INDIGO.softDark,
        wallpaperOverlay = Color.Transparent,
        shimmer = Color(0x14FFFFFF),
        cardGlow = Color.Transparent,
    )
}

object UchqunTheme {
    val colors: UchqunExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalUchqunColors.current
}

private val UchqunShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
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
            onPrimaryContainer = Color(0xFFEFF6FF),
            secondary = accent.darkSecondary,
            onSecondary = Color.White,
            secondaryContainer = DarkSurfaceVariant,
            onSecondaryContainer = DarkOnBg,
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
            onPrimaryContainer = LightOnBg,
            secondary = accent.secondary,
            onSecondary = Color.White,
            secondaryContainer = LightSurfaceVariant,
            onSecondaryContainer = LightOnBg,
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
            glassSurface = DarkSurface,
            glassSurfaceStrong = DarkSurface,
            glassSurfaceElevated = DarkSurfaceVariant,
            glassBorder = DarkOutlineVariant,
            glassBorderTop = DarkOutlineVariant,
            bubbleIn = Color(0xFF1C222B),
            bubbleOut = accent.color,
            bubbleOutEnd = accent.secondary,
            bubbleOutContent = Color.White,
            bubbleInContent = DarkOnBg,
            subtleText = DarkOnSurfaceVariant,
            accent = accent.darkColor,
            accentSecondary = accent.darkSecondary,
            accentSoft = accent.softDark,
            wallpaperOverlay = Color.Transparent,
            shimmer = Color(0x14FFFFFF),
            cardGlow = Color.Transparent,
        )
    } else {
        UchqunExtendedColors(
            isDark = false,
            glassSurface = LightSurface,
            glassSurfaceStrong = LightSurface,
            glassSurfaceElevated = LightSurfaceVariant,
            glassBorder = LightOutlineVariant,
            glassBorderTop = LightOutlineVariant,
            bubbleIn = Color(0xFFFFFFFF),
            bubbleOut = accent.color,
            bubbleOutEnd = accent.secondary,
            bubbleOutContent = Color.White,
            bubbleInContent = LightOnBg,
            subtleText = LightOnSurfaceVariant,
            accent = accent.color,
            accentSecondary = accent.secondary,
            accentSoft = accent.softLight,
            wallpaperOverlay = Color.Transparent,
            shimmer = Color(0x14000000),
            cardGlow = Color.Transparent,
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
