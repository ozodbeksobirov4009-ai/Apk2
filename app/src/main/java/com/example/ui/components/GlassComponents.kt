package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import kotlin.math.sqrt

@Composable
fun AuroraBackground(
    wallpaper: String = "aurora",
    customWallpaperUri: String = "",
    calmMode: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val ext = UchqunTheme.colors
    val infinite = rememberInfiniteTransition(label = "aurora")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift"
    )

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when (wallpaper) {
            "custom" -> {
                if (customWallpaperUri.isNotBlank()) {
                    AsyncImage(
                        model = customWallpaperUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            "aurora" -> Image(
                painter = painterResource(
                    if (ext.isDark) R.drawable.img_wallpaper_aurora_1797702077322
                    else R.drawable.img_wallpaper_day_1797702092011
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = if (ext.isDark) 0.72f else 0.65f,
            )
            "day" -> Image(
                painter = painterResource(R.drawable.img_wallpaper_day_1797702092011),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = if (ext.isDark) 0.25f else 0.85f,
            )
            "suzani", "atlas", "islimi", "doppi" -> {
                UzbekPatternCanvas(pattern = wallpaper, isDark = ext.isDark, accent = ext.accent)
            }
            else -> {
                // Plain theme gradient
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            if (ext.isDark) listOf(Color(0xFF0A1222), Color(0xFF070C17))
                            else listOf(Color(0xFFF3F7FD), Color(0xFFE7EEF8))
                        )
                    )
                )
            }
        }

        // Subtle animated glowing orbs (disabled in calmMode)
        if (!calmMode && (wallpaper == "aurora" || wallpaper == "plain")) {
            val t = drift
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = ext.accent.copy(alpha = if (ext.isDark) 0.14f else 0.08f),
                    radius = size.minDimension * 0.55f,
                    center = Offset(size.width * (0.18f + t * 0.15f), size.height * (0.14f + t * 0.08f))
                )
                drawCircle(
                    color = Color(0xFF06B6D4).copy(alpha = if (ext.isDark) 0.10f else 0.06f),
                    radius = size.minDimension * 0.45f,
                    center = Offset(size.width * (0.85f - t * 0.12f), size.height * (0.78f - t * 0.10f))
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize().background(ext.wallpaperOverlay))
        content()
    }
}

@Composable
private fun UzbekPatternCanvas(pattern: String, isDark: Boolean, accent: Color) {
    val lineColor = if (isDark) accent.copy(alpha = 0.22f) else accent.copy(alpha = 0.14f)
    val altColor = if (isDark) Color(0xFF22D3EE).copy(alpha = 0.13f) else Color(0xFF0284C7).copy(alpha = 0.09f)
    Canvas(modifier = Modifier.fillMaxSize()) {
        val step = 110f
        when (pattern) {
            "atlas" -> {
                var y = 0f
                var row = 0
                while (y < size.height + step) {
                    val path = Path()
                    var x = 0f
                    path.moveTo(0f, y)
                    while (x <= size.width + step) {
                        val peak = if (((x / step).toInt() + row) % 2 == 0) -28f else 28f
                        path.lineTo(x, y + peak)
                        x += step / 2f
                    }
                    drawPath(path, color = if (row % 2 == 0) lineColor else altColor, style = Stroke(width = 3f))
                    y += step * 0.65f
                    row++
                }
            }
            "suzani" -> {
                var y = step / 2
                while (y < size.height + step) {
                    var x = step / 2
                    while (x < size.width + step) {
                        drawCircle(lineColor, radius = 34f, center = Offset(x, y), style = Stroke(width = 2.5f))
                        for (k in 0 until 8) {
                            val a = (k * PI / 4.0).toFloat()
                            drawCircle(altColor, radius = 9f, center = Offset(x + cos(a) * 20f, y + sin(a) * 20f))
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
                            moveTo(x, y - 34f)
                            lineTo(x + 26f, y)
                            lineTo(x, y + 34f)
                            lineTo(x - 26f, y)
                            close()
                        }
                        drawPath(p, color = lineColor, style = Stroke(width = 2f))
                        drawCircle(altColor, radius = 7f, center = Offset(x, y))
                        x += step
                    }
                    y += step
                }
            }
            else -> { // islimi
                var y = step / 2
                while (y < size.height + step) {
                    var x = 0f
                    val p = Path()
                    p.moveTo(x, y)
                    while (x < size.width + step) {
                        p.cubicTo(x + step * 0.25f, y - 40f, x + step * 0.75f, y + 40f, x + step, y)
                        x += step
                    }
                    drawPath(p, color = lineColor, style = Stroke(width = 2.5f, cap = StrokeCap.Round))
                    y += step * 0.9f
                }
            }
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    strong: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = UchqunTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = if (strong) ext.glassSurfaceStrong else ext.glassSurface,
        border = BorderStroke(1.dp, ext.glassBorder),
        tonalElevation = 0.dp,
        shadowElevation = if (ext.isDark) 0.dp else 4.dp,
    ) {
        Column(content = content)
    }
}

@Composable
fun UchqunAvatar(
    name: String,
    photoUrl: String?,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
    badgeColor: Color? = null,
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
                .clip(CircleShape)
                .background(Brush.linearGradient(colors)),
            contentAlignment = Alignment.Center,
        ) {
            if (isSaved) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = name,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.52f)
                )
            } else {
                Text(
                    text = initials,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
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
                    .size((size.value * 0.28f).dp.coerceAtLeast(10.dp))
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
            )
        }
    }
}

@Composable
fun ReadTickIcon(read: Boolean, tint: Color, modifier: Modifier = Modifier) {
    Icon(
        imageVector = if (read) Icons.Default.DoneAll else Icons.Default.Check,
        contentDescription = if (read) "Read" else "Sent",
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
                            shake.animateTo(18f, tween(45))
                            shake.animateTo(-18f, tween(45))
                        }
                        shake.animateTo(0f, spring(stiffness = Spring.StiffnessHigh))
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (ext.isDark) Color(0xF5070D19) else Color(0xF5EEF3FA))
            .clickable(enabled = true) {},
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 360.dp)
                .padding(horizontal = 24.dp)
                .offset(x = shake.value.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = ext.accentSoft,
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = ext.accent,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isError) wrongMessage else "• • • •",
                color = if (isError) StatusDanger else ext.subtleText,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                repeat(4) { i ->
                    val filled = i < digits.length
                    val dotColor by animateColorAsState(
                        if (isError) StatusDanger else if (filled) ext.accent else MaterialTheme.colorScheme.outline,
                        label = "dot"
                    )
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (filled || isError) dotColor else Color.Transparent)
                            .border(2.dp, dotColor, CircleShape)
                    )
                }
            }
            Spacer(Modifier.height(34.dp))
            val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "del"))
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { key ->
                        when (key) {
                            "" -> Spacer(Modifier.size(72.dp))
                            "del" -> IconButton(
                                onClick = { if (digits.isNotEmpty()) digits = digits.dropLast(1) },
                                modifier = Modifier.size(72.dp).testTag("pin_backspace")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Backspace")
                            }
                            else -> Surface(
                                onClick = { pressDigit(key) },
                                shape = CircleShape,
                                color = ext.glassSurface,
                                border = BorderStroke(1.dp, ext.glassBorder),
                                modifier = Modifier.size(72.dp).testTag("pin_key_$key")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(key, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
            if (onCancel != null) {
                TextButton(onClick = onCancel, modifier = Modifier.testTag("pin_cancel")) {
                    Text("Bekor qilish")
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
