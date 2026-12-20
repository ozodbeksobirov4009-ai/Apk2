package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.theme.AvatarPalettes
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.UchqunTheme
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared silky motion specs for consistent Liquid Glass physics across the app.
 */
object UchqunMotion {
    val silkySpring = spring<Float>(
        dampingRatio = 0.82f,
        stiffness = Spring.StiffnessMediumLow
    )
    val bouncySpring = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
    val colorSpec = tween<Color>(durationMillis = 220, easing = FastOutSlowInEasing)
}

/**
 * Silky Liquid Glass atmospheric backdrop.
 * Renders soft, layered radial light pools so frosted glass panels genuinely refract rich tonal color.
 */
@Composable
fun AuroraBackground(
    wallpaper: String = "plain",
    customWallpaperUri: String = "",
    calmMode: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val ext = UchqunTheme.colors
    val infinite = rememberInfiniteTransition(label = "aurora")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )
    val t = if (calmMode) 0.45f else drift

    val baseBg = if (ext.isDark) {
        Brush.verticalGradient(listOf(Color(0xFF060A13), Color(0xFF0B1324), Color(0xFF070C17)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFEAF2FC), Color(0xFFF3F6FD), Color(0xFFE4EEFA)))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
            .drawBehind {
                val w = size.width
                val h = size.height
                val alphaScale = if (ext.isDark) 1f else 0.72f

                // Top-left luminous pool
                val c1 = Offset(w * (0.14f + 0.06f * sin(t)), h * (0.09f + 0.04f * cos(t)))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ext.auroraA.copy(alpha = 0.28f * alphaScale), Color.Transparent),
                        center = c1,
                        radius = w * 0.85f
                    ),
                    center = c1,
                    radius = w * 0.85f
                )

                // Mid-right cyan silk glow
                val c2 = Offset(w * (0.90f + 0.05f * cos(t * 0.8f)), h * (0.38f + 0.05f * sin(t)))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ext.auroraB.copy(alpha = 0.21f * alphaScale), Color.Transparent),
                        center = c2,
                        radius = w * 0.78f
                    ),
                    center = c2,
                    radius = w * 0.78f
                )

                // Bottom-left soft violet reflection
                val c3 = Offset(w * (0.20f + 0.06f * cos(t)), h * (0.86f + 0.04f * sin(t * 0.9f)))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ext.auroraC.copy(alpha = 0.22f * alphaScale), Color.Transparent),
                        center = c3,
                        radius = w * 0.82f
                    ),
                    center = c3,
                    radius = w * 0.82f
                )
            }
    ) {
        content()
    }
}

/**
 * Luminous glass-ready chat wallpaper used inside conversation screens.
 */
@Composable
fun ChatWallpaperBackdrop(
    wallpaper: String,
    customWallpaperUri: String,
    modifier: Modifier = Modifier,
) {
    val ext = UchqunTheme.colors
    val baseGradient = if (ext.isDark) {
        Brush.verticalGradient(listOf(Color(0xFF070C17), Color(0xFF0C1528), Color(0xFF080E1B)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFE3ECF8), Color(0xFFEEF4FC), Color(0xFFDCE8F6)))
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseGradient)
            .drawBehind {
                val w = size.width
                val h = size.height
                val a = if (ext.isDark) 0.24f else 0.16f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(ext.auroraA.copy(alpha = a), Color.Transparent),
                        center = Offset(w * 0.18f, h * 0.16f),
                        radius = w * 0.75f
                    ),
                    center = Offset(w * 0.18f, h * 0.16f),
                    radius = w * 0.75f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(ext.auroraB.copy(alpha = a * 0.85f), Color.Transparent),
                        center = Offset(w * 0.88f, h * 0.62f),
                        radius = w * 0.70f
                    ),
                    center = Offset(w * 0.88f, h * 0.62f),
                    radius = w * 0.70f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(ext.auroraC.copy(alpha = a * 0.75f), Color.Transparent),
                        center = Offset(w * 0.25f, h * 0.90f),
                        radius = w * 0.62f
                    ),
                    center = Offset(w * 0.25f, h * 0.90f),
                    radius = w * 0.62f
                )
            }
    ) {
        when (wallpaper) {
            "custom" -> {
                if (customWallpaperUri.isNotBlank()) {
                    AsyncImage(
                        model = customWallpaperUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        alpha = if (ext.isDark) 0.55f else 0.82f,
                    )
                }
            }
            "aurora" -> {
                Image(
                    painter = painterResource(
                        if (ext.isDark) R.drawable.img_wallpaper_aurora_1797702077322
                        else R.drawable.img_wallpaper_day_1797702092011
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = if (ext.isDark) 0.40f else 0.48f,
                )
            }
            "day" -> {
                Image(
                    painter = painterResource(R.drawable.img_wallpaper_day_1797702092011),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = if (ext.isDark) 0.18f else 0.60f,
                )
            }
            "suzani", "atlas", "islimi", "doppi" -> {
                UzbekPatternCanvas(
                    pattern = wallpaper,
                    isDark = ext.isDark,
                    accent = ext.accent,
                    secondary = ext.accentSecondary
                )
            }
        }
    }
}

@Composable
private fun UzbekPatternCanvas(pattern: String, isDark: Boolean, accent: Color, secondary: Color) {
    val lineColor = if (isDark) accent.copy(alpha = 0.14f) else accent.copy(alpha = 0.11f)
    val altColor = if (isDark) secondary.copy(alpha = 0.10f) else secondary.copy(alpha = 0.08f)
    Canvas(modifier = Modifier.fillMaxSize()) {
        val step = 118f
        when (pattern) {
            "atlas" -> {
                var y = 0f; var row = 0
                while (y < size.height + step) {
                    val path = Path(); var x = 0f; path.moveTo(0f, y)
                    while (x <= size.width + step) {
                        val peak = if (((x / step).toInt() + row) % 2 == 0) -26f else 26f
                        path.lineTo(x, y + peak); x += step / 2f
                    }
                    drawPath(path, color = if (row % 2 == 0) lineColor else altColor, style = Stroke(width = 2.4f))
                    y += step * 0.64f; row++
                }
            }
            "suzani" -> {
                var y = step / 2
                while (y < size.height + step) {
                    var x = step / 2
                    while (x < size.width + step) {
                        drawCircle(lineColor, radius = 32f, center = Offset(x, y), style = Stroke(width = 2f))
                        for (k in 0 until 8) {
                            val a = (k * PI / 4.0).toFloat()
                            drawCircle(altColor, radius = 7f, center = Offset(x + cos(a) * 19f, y + sin(a) * 19f))
                        }
                        x += step * 1.4f
                    }
                    y += step * 1.4f
                }
            }
            "doppi" -> {
                var y = 0f
                while (y < size.height + step) {
                    var x = 0f
                    while (x < size.width + step) {
                        val p = Path().apply {
                            moveTo(x, y - 30f); lineTo(x + 22f, y); lineTo(x, y + 30f); lineTo(x - 22f, y); close()
                        }
                        drawPath(p, color = lineColor, style = Stroke(width = 2f))
                        drawCircle(altColor, radius = 6f, center = Offset(x, y))
                        x += step
                    }
                    y += step
                }
            }
            else -> {
                var y = step / 2
                while (y < size.height + step) {
                    var x = 0f; val p = Path(); p.moveTo(x, y)
                    while (x < size.width + step) {
                        p.cubicTo(x + step * 0.25f, y - 36f, x + step * 0.75f, y + 36f, x + step, y)
                        x += step
                    }
                    drawPath(p, color = lineColor, style = Stroke(width = 2.2f, cap = StrokeCap.Round))
                    y += step * 0.9f
                }
            }
        }
    }
}

/**
 * True multi-layered Liquid Glass card with translucent gradient fill, luminous top highlight,
 * specular hairline border, subtle shadow, and silky press bounce animation.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    strong: Boolean = false,
    glow: Boolean = false,
    borderBrush: Brush? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = UchqunTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.985f else 1f,
        animationSpec = UchqunMotion.silkySpring,
        label = "glassScale"
    )
    val fill = if (strong) {
        Brush.verticalGradient(
            listOf(
                ext.glassSurfaceStrong.copy(alpha = if (ext.isDark) 0.88f else 0.92f),
                ext.glassSurfaceStrong.copy(alpha = if (ext.isDark) 0.74f else 0.82f),
            )
        )
    } else {
        ext.glassFillBrush
    }
    val border = borderBrush ?: Brush.verticalGradient(
        listOf(
            if (glow) ext.accent.copy(alpha = 0.55f) else ext.glassBorderTop,
            if (glow) ext.accentSecondary.copy(alpha = 0.20f) else ext.glassBorder,
        )
    )
    val shadowColor = if (ext.isDark) Color.Black.copy(alpha = 0.34f) else Color(0x1A1E3A5F)

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(
                elevation = if (strong) 10.dp else 6.dp,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = if (glow) ext.cardGlow else shadowColor,
            )
            .clip(shape)
            .background(fill)
            .border(BorderStroke(0.9.dp, border), shape)
            .then(
                if (onClick != null) Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick
                ) else Modifier
            )
    ) {
        // Subtle top glass specular reflection sheen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .background(ext.glassHighlightBrush)
        )
        Column(content = content)
    }
}

/**
 * Reusable frosted glass container for floating navigation bars, search capsules, headers, and docks.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    strong: Boolean = true,
    elevation: Dp = 10.dp,
    borderWidth: Dp = 0.9.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val ext = UchqunTheme.colors
    val shadowColor = if (ext.isDark) Color.Black.copy(alpha = 0.42f) else Color(0x221E3A5F)
    val bg = if (strong) ext.glassBarBrush else ext.glassFillBrush

    Box(
        modifier = modifier
            .shadow(elevation, shape, ambientColor = shadowColor, spotColor = shadowColor)
            .clip(shape)
            .background(bg)
            .border(BorderStroke(borderWidth, ext.specularBorder), shape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .background(ext.glassHighlightBrush)
        )
        content()
    }
}

@Composable
fun UchqunAvatar(
    name: String,
    photoUrl: String?,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
    badgeColor: Color? = null,
    badgeIcon: ImageVector? = null,
    ringBrush: Brush? = null,
    isSaved: Boolean = false,
) {
    val paletteIdx = abs(name.hashCode()) % AvatarPalettes.size
    val colors = AvatarPalettes[paletteIdx]
    val initials = remember(name) {
        name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.take(2)
            .joinToString("") { it.take(1).uppercase() }.ifEmpty { "U" }
    }
    var imgFailed by remember(photoUrl) { mutableStateOf(false) }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (ringBrush != null) Modifier.border(2.2.dp, ringBrush, CircleShape).padding(2.5.dp) else Modifier)
                .clip(CircleShape)
                .background(
                    if (isSaved) Brush.linearGradient(listOf(UchqunTheme.colors.accent, UchqunTheme.colors.accentSecondary))
                    else Brush.linearGradient(colors)
                )
                .border(0.6.dp, Color.White.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (isSaved) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = name,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.48f)
                )
            } else {
                Text(
                    text = initials,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (size.value * 0.36f).sp,
                )
            }
            if (!isSaved && !photoUrl.isNullOrBlank() && !imgFailed) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(photoUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    onError = { imgFailed = true },
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            }
        }
        if (badgeColor != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.33f).dp.coerceIn(14.dp, 19.dp))
                    .clip(CircleShape)
                    .background(UchqunTheme.colors.glassSurfaceStrong)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                if (badgeIcon != null) {
                    Icon(badgeIcon, contentDescription = null, tint = Color.White, modifier = Modifier.size(9.dp))
                }
            }
        }
    }
}

@Composable
fun ReadTickIcon(read: Boolean, tint: Color, modifier: Modifier = Modifier) {
    Icon(
        imageVector = if (read) Icons.Default.DoneAll else Icons.Default.Check,
        contentDescription = if (read) "O‘qildi" else "Yuborildi",
        tint = tint,
        modifier = modifier.size(15.dp)
    )
}

@Composable
fun PinLockOverlay(
    title: String,
    wrongMessage: String,
    onVerify: (String) -> Boolean,
    onCancel: (() -> Unit)? = null,
    modeSet: Boolean = false,
    onSetPin: ((String) -> Unit)? = null,
) {
    var digits by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val ext = UchqunTheme.colors

    fun pressDigit(d: String) {
        if (digits.length >= 4) return
        isError = false
        digits += d
        if (digits.length == 4) {
            if (modeSet && onSetPin != null) {
                onSetPin(digits)
                digits = ""
            } else {
                val ok = onVerify(digits)
                if (!ok) {
                    isError = true
                    digits = ""
                    scope.launch {
                        repeat(3) {
                            shake.animateTo(14f, tween(45))
                            shake.animateTo(-14f, tween(45))
                        }
                        shake.animateTo(0f, spring(stiffness = Spring.StiffnessHigh))
                    }
                }
            }
        }
    }

    AuroraBackground(calmMode = false) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (ext.isDark) Color(0x99050912) else Color(0x88EDF3FC))
                .clickable(enabled = true) {},
            contentAlignment = Alignment.Center,
        ) {
            GlassCard(
                cornerRadius = 32.dp,
                strong = true,
                modifier = Modifier
                    .widthIn(max = 356.dp)
                    .padding(horizontal = 20.dp)
                    .offset(x = shake.value.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(ext.accentSoft)
                            .border(1.dp, ext.accent.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = ext.accent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isError) wrongMessage else "4 xonali PIN kodni kiriting",
                        color = if (isError) StatusDanger else ext.subtleText,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(22.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        repeat(4) { i ->
                            val filled = i < digits.length
                            val dotColor by animateColorAsState(
                                if (isError) StatusDanger else if (filled) ext.accent else MaterialTheme.colorScheme.outline,
                                animationSpec = UchqunMotion.colorSpec,
                                label = "dot"
                            )
                            val dotScale by animateFloatAsState(
                                if (filled) 1.18f else 1f,
                                animationSpec = UchqunMotion.bouncySpring,
                                label = "dotScale"
                            )
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .graphicsLayer { scaleX = dotScale; scaleY = dotScale }
                                    .clip(CircleShape)
                                    .background(if (filled || isError) dotColor else Color.Transparent)
                                    .border(1.8.dp, dotColor, CircleShape)
                            )
                        }
                    }
                    Spacer(Modifier.height(30.dp))
                    val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "del"))
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            row.forEach { key ->
                                when (key) {
                                    "" -> Spacer(Modifier.size(68.dp))
                                    "del" -> IconButton(
                                        onClick = { if (digits.isNotEmpty()) digits = digits.dropLast(1) },
                                        modifier = Modifier.size(68.dp).testTag("pin_backspace")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "O‘chirish")
                                    }
                                    else -> {
                                        val keyInteraction = remember { MutableInteractionSource() }
                                        val keyPressed by keyInteraction.collectIsPressedAsState()
                                        val keyScale by animateFloatAsState(
                                            if (keyPressed) 0.90f else 1f,
                                            animationSpec = UchqunMotion.bouncySpring,
                                            label = "k$key"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(68.dp)
                                                .graphicsLayer { scaleX = keyScale; scaleY = keyScale }
                                                .clip(CircleShape)
                                                .background(ext.glassFillBrush)
                                                .border(BorderStroke(0.9.dp, ext.specularBorder), CircleShape)
                                                .clickable(
                                                    interactionSource = keyInteraction,
                                                    indication = ripple(bounded = true),
                                                    onClick = { pressDigit(key) }
                                                )
                                                .testTag("pin_key_$key"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(key, fontSize = 24.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    if (onCancel != null) {
                        TextButton(onClick = onCancel, modifier = Modifier.testTag("pin_cancel")) {
                            Text("Bekor qilish")
                        }
                    }
                }
            }
        }
    }
}

fun formatTimeShort(epochSec: Long): String {
    if (epochSec <= 0L) return ""
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = epochSec * 1000L }
    val now = java.util.Calendar.getInstance()
    return if (cal.get(java.util.Calendar.YEAR) == now.get(java.util.Calendar.YEAR) &&
        cal.get(java.util.Calendar.DAY_OF_YEAR) == now.get(java.util.Calendar.DAY_OF_YEAR)
    ) {
        String.format("%02d:%02d", cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))
    } else {
        String.format("%02d.%02d", cal.get(java.util.Calendar.DAY_OF_MONTH), cal.get(java.util.Calendar.MONTH) + 1)
    }
}

fun formatDateHeader(epochSec: Long): String {
    if (epochSec <= 0L) return ""
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = epochSec * 1000L }
    val now = java.util.Calendar.getInstance()
    val sameYear = cal.get(java.util.Calendar.YEAR) == now.get(java.util.Calendar.YEAR)
    val dayDiff = now.get(java.util.Calendar.DAY_OF_YEAR) - cal.get(java.util.Calendar.DAY_OF_YEAR)
    return when {
        sameYear && dayDiff == 0 -> "Bugun"
        sameYear && dayDiff == 1 -> "Kecha"
        else -> {
            val months = arrayOf("yanvar", "fevral", "mart", "aprel", "may", "iyun", "iyul", "avgust", "sentyabr", "oktyabr", "noyabr", "dekabr")
            val m = cal.get(java.util.Calendar.MONTH).coerceIn(0, 11)
            "${cal.get(java.util.Calendar.DAY_OF_MONTH)} ${months[m]}"
        }
    }
}

fun formatDuration(sec: Int): String {
    val s = sec.coerceAtLeast(0)
    return String.format("%d:%02d", s / 60, s % 60)
}

fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format("%.1f KB", kb)
    val mb = kb / 1024.0
    return if (mb < 1024) String.format("%.1f MB", mb) else String.format("%.2f GB", mb / 1024.0)
}
