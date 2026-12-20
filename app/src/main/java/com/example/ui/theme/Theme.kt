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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class UchqunExtendedColors(
    val isDark: Boolean,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassBorder: Color,
    val bubbleIn: Color,
    val bubbleOut: Color,
    val bubbleOutContent: Color,
    val bubbleInContent: Color,
    val subtleText: Color,
    val accent: Color,
    val accentSoft: Color,
    val wallpaperOverlay: Color,
    val shimmer: Color,
)

val LocalUchqunColors = staticCompositionLocalOf {
    UchqunExtendedColors(
        isDark = true,
        glassSurface = DarkSurfaceGlass,
        glassSurfaceStrong = Color(0xE010192A),
        glassBorder = DarkBorderGlass,
        bubbleIn = DarkBubbleIn,
        bubbleOut = DarkBubbleOut,
        bubbleOutContent = Color.White,
        bubbleInContent = DarkOnBg,
        subtleText = DarkOnSurfaceVariant,
        accent = AccentOption.INDIGO.darkColor,
        accentSoft = AccentOption.INDIGO.softDark,
        wallpaperOverlay = Color(0x66060B16),
        shimmer = Color(0x1FFFFFFF),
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
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun UchqunAppTheme(
    themeMode: String = "dark", // "system", "light", "dark"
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
            secondary = StatusGhost,
            onSecondary = Color(0xFF03232A),
            secondaryContainer = Color(0xFF10313D),
            onSecondaryContainer = Color(0xFFBDF5FF),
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
            onPrimaryContainer = Color(0xFF0E1726),
            secondary = Color(0xFF0284C7),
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
            glassSurface = Color(0xB8111B2E),
            glassSurfaceStrong = Color(0xEB0E1728),
            glassBorder = Color(0x28FFFFFF),
            bubbleIn = Color(0xDB17253C),
            bubbleOut = accent.color,
            bubbleOutContent = Color.White,
            bubbleInContent = DarkOnBg,
            subtleText = DarkOnSurfaceVariant,
            accent = accent.darkColor,
            accentSoft = accent.softDark,
            wallpaperOverlay = Color(0x55060B16),
            shimmer = Color(0x20FFFFFF),
        )
    } else {
        UchqunExtendedColors(
            isDark = false,
            glassSurface = Color(0xCCFFFFFF),
            glassSurfaceStrong = Color(0xF0FFFFFF),
            glassBorder = Color(0xCCFFFFFF),
            bubbleIn = Color(0xF2FFFFFF),
            bubbleOut = accent.color,
            bubbleOutContent = Color.White,
            bubbleInContent = LightOnBg,
            subtleText = LightOnSurfaceVariant,
            accent = accent.color,
            accentSoft = accent.softLight,
            wallpaperOverlay = Color(0x33EEF4FC),
            shimmer = Color(0x33FFFFFF),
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
