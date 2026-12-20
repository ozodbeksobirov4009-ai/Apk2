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
    val auroraA: Color = Color(0xFF2563EB),
    val auroraB: Color = Color(0xFF06B6D4),
    val auroraC: Color = Color(0xFF7C3AED),
    val glassDivider: Color = Color(0x1EFFFFFF),
) {
    val accentGradient: Brush get() = Brush.linearGradient(listOf(accent, accentSecondary))
    val bubbleOutGradient: Brush get() = Brush.linearGradient(
        listOf(bubbleOut.copy(alpha = 0.90f), bubbleOutEnd.copy(alpha = 0.84f))
    )
    val specularBorder: Brush get() = Brush.verticalGradient(listOf(glassBorderTop, glassBorder))
    val glassFillBrush: Brush get() = Brush.verticalGradient(
        listOf(
            glassSurfaceElevated.copy(alpha = if (isDark) 0.70f else 0.86f),
            glassSurface.copy(alpha = if (isDark) 0.56f else 0.72f),
        )
    )
    val glassBarBrush: Brush get() = Brush.verticalGradient(
        listOf(
            glassSurfaceStrong.copy(alpha = if (isDark) 0.82f else 0.88f),
            glassSurfaceStrong.copy(alpha = if (isDark) 0.70f else 0.78f),
        )
    )
    val glassHighlightBrush: Brush get() = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (isDark) 0.10f else 0.52f),
            Color.Transparent,
        )
    )
}

val LocalUchqunColors = staticCompositionLocalOf {
    UchqunExtendedColors(
        isDark = true,
        glassSurface = Color(0x6E131D2E),
        glassSurfaceStrong = Color(0xB8101827),
        glassSurfaceElevated = Color(0x881D2B42),
        glassBorder = Color(0x1CFFFFFF),
        glassBorderTop = Color(0x4DFFFFFF),
        bubbleIn = Color(0x9E192437),
        bubbleOut = Color(0xFF2563EB),
        bubbleOutEnd = Color(0xFF1D4ED8),
        bubbleOutContent = Color.White,
        bubbleInContent = DarkOnBg,
        subtleText = DarkOnSurfaceVariant,
        accent = AccentOption.INDIGO.darkColor,
        accentSecondary = AccentOption.INDIGO.darkSecondary,
        accentSoft = Color(0x3D3B82F6),
        wallpaperOverlay = Color(0x2E070B14),
        shimmer = Color(0x24FFFFFF),
        cardGlow = Color(0x283B82F6),
        auroraA = Color(0xFF2563EB),
        auroraB = Color(0xFF06B6D4),
        auroraC = Color(0xFF6366F1),
        glassDivider = Color(0x1CFFFFFF),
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
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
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
            surface = Color(0xA6111928),
            onSurface = DarkOnBg,
            surfaceVariant = Color(0x8A1C283E),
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
            surface = Color(0xC8FFFFFF),
            onSurface = LightOnBg,
            surfaceVariant = Color(0x8FDCE7F5),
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
            glassSurface = Color(0x70121B2B),
            glassSurfaceStrong = Color(0xC20E1624),
            glassSurfaceElevated = Color(0x8F1C2940),
            glassBorder = Color(0x1CFFFFFF),
            glassBorderTop = Color(0x4AFFFFFF),
            bubbleIn = Color(0xA3182336),
            bubbleOut = accent.darkColor,
            bubbleOutEnd = accent.color,
            bubbleOutContent = Color.White,
            bubbleInContent = DarkOnBg,
            subtleText = DarkOnSurfaceVariant,
            accent = accent.darkColor,
            accentSecondary = accent.darkSecondary,
            accentSoft = accent.darkColor.copy(alpha = 0.22f),
            wallpaperOverlay = Color(0x36070B14),
            shimmer = Color(0x22FFFFFF),
            cardGlow = accent.darkColor.copy(alpha = 0.16f),
            auroraA = accent.darkColor,
            auroraB = StatusGhost,
            auroraC = StatusPremium,
            glassDivider = Color(0x1EFFFFFF),
        )
    } else {
        UchqunExtendedColors(
            isDark = false,
            glassSurface = Color(0xA6FFFFFF),
            glassSurfaceStrong = Color(0xDBFFFFFF),
            glassSurfaceElevated = Color(0xCCFFFFFF),
            glassBorder = Color(0x3364748B),
            glassBorderTop = Color(0xEBFFFFFF),
            bubbleIn = Color(0xCCFFFFFF),
            bubbleOut = accent.color,
            bubbleOutEnd = accent.secondary,
            bubbleOutContent = Color.White,
            bubbleInContent = LightOnBg,
            subtleText = LightOnSurfaceVariant,
            accent = accent.color,
            accentSecondary = accent.secondary,
            accentSoft = accent.color.copy(alpha = 0.13f),
            wallpaperOverlay = Color(0x26FFFFFF),
            shimmer = Color(0x18FFFFFF),
            cardGlow = accent.color.copy(alpha = 0.10f),
            auroraA = accent.color,
            auroraB = Color(0xFF38BDF8),
            auroraC = Color(0xFFA78BFA),
            glassDivider = Color(0x2464748B),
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
