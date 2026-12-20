package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.components.ReadTickIcon
import com.example.ui.components.formatDuration
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.UchqunTheme
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Counts pure emojis if the string contains 1..3 emojis and no letters/digits/punctuation.
 * Returns 0 if the message has ordinary text.
 */
private fun pureEmojiCount(raw: String): Int {
    val s = raw.trim()
    if (s.isEmpty() || s.length > 24) return 0
    var count = 0
    var i = 0
    var sawEmoji = false
    while (i < s.length) {
        val cp = s.codePointAt(i)
        val chCount = Character.charCount(cp)
        when {
            cp == 0x200D || cp == 0xFE0F || cp == 0xFE0E || cp in 0x1F3FB..0x1F3FF -> {
                // Modifier / ZWJ / variation selector
            }
            cp in 0x1F000..0x1FAFF ||
                cp in 0x2600..0x27BF ||
                cp in 0x2300..0x23FF ||
                cp in 0x2B00..0x2BFF ||
                cp in 0x203C..0x3299 -> {
                if (i == 0 || s.codePointBefore(i) != 0x200D) {
                    count++
                }
                sawEmoji = true
            }
            Character.isWhitespace(cp) -> {}
            else -> return 0
        }
        i += chCount
    }
    return if (sawEmoji && count in 1..3) count else 0
}

private val RICH_TOKEN_REGEX = Regex(
    """(https?://[^\s<>]+|www\.[^\s<>]+|t\.me/[^\s<>]+|@[a-zA-Z][a-zA-Z0-9_]{3,32}|/[a-zA-Z][a-zA-Z0-9_]{1,30})"""
)

private fun buildRichMessageText(
    text: String,
    linkColor: Color,
    onOpenUrl: (String) -> Unit,
    onMentionTap: (String) -> Unit,
    onCommandTap: (String) -> Unit,
): AnnotatedString = buildAnnotatedString {
    append(text)
    val linkStyle = TextLinkStyles(
        style = SpanStyle(
            color = linkColor,
            textDecoration = TextDecoration.Underline,
            fontWeight = FontWeight.Medium
        )
    )
    RICH_TOKEN_REGEX.findAll(text).forEach { m ->
        val token = m.value.trimEnd('.', ',', ';', ')', ']')
        val start = m.range.first
        val end = start + token.length
        if (end <= start) return@forEach
        val annotation = when {
            token.startsWith("http://", true) || token.startsWith("https://", true) ->
                LinkAnnotation.Clickable("url", linkStyle) { onOpenUrl(token) }
            token.startsWith("www.", true) || token.startsWith("t.me/", true) ->
                LinkAnnotation.Clickable("url", linkStyle) { onOpenUrl("https://$token") }
            token.startsWith("@") ->
                LinkAnnotation.Clickable("mention", TextLinkStyles(SpanStyle(color = linkColor, fontWeight = FontWeight.SemiBold))) {
                    onMentionTap(token.removePrefix("@"))
                }
            token.startsWith("/") ->
                LinkAnnotation.Clickable("cmd", TextLinkStyles(SpanStyle(color = linkColor, fontWeight = FontWeight.SemiBold))) {
                    onCommandTap(token)
                }
            else -> null
        }
        if (annotation != null) addLink(annotation, start, end)
    }
}

@Composable
fun DateSeparatorPill(label: String) {
    val ext = UchqunTheme.colors
    Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ext.glassSurfaceStrong.copy(alpha = if (ext.isDark) 0.72f else 0.78f),
            border = BorderStroke(0.7.dp, ext.specularBorder),
            shadowElevation = 2.dp
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ext.subtleText,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 4.5.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubbleCard(
    msg: ChatMessage,
    chatId: String,
    api: UchqunApiClient,
    strings: I18n.Strings,
    showEdited: Boolean,
    showDeleted: Boolean,
    isGroupOrChannel: Boolean,
    showSenderName: Boolean = true,
    isLastInGroup: Boolean = true,
    replySnippet: String?,
    transcription: String?,
    isPlayingThis: Boolean,
    onLongPress: () -> Unit,
    onReactTap: (String) -> Unit,
    onOpenImage: (String) -> Unit,
    onPlayAudio: (MusicTrack) -> Unit,
    onTranscribe: () -> Unit,
    onOpenComments: () -> Unit,
    onDownloadFile: (String) -> Unit,
    onBotButtonTap: (String) -> Unit = {},
    onMentionTap: (String) -> Unit = {},
) {
    val ext = UchqunTheme.colors
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    if (msg.media == "service") {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ext.glassSurfaceStrong.copy(alpha = if (ext.isDark) 0.72f else 0.78f),
                border = BorderStroke(0.7.dp, ext.specularBorder),
            ) {
                Text(
                    text = msg.info.ifBlank { msg.text },
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.subtleText,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 4.5.dp)
                )
            }
        }
        return
    }

    val fg = if (msg.out && !msg.deleted) ext.bubbleOutContent else ext.bubbleInContent
    val subFg = if (msg.out && !msg.deleted) Color.White.copy(alpha = 0.78f) else ext.subtleText

    val shape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = if (msg.out) 18.dp else if (isLastInGroup) 5.dp else 12.dp,
        bottomEnd = if (msg.out) if (isLastInGroup) 5.dp else 12.dp else 18.dp,
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = if (msg.out) 56.dp else 12.dp,
                end = if (msg.out) 12.dp else 56.dp,
                top = 1.5.dp,
                bottom = if (isLastInGroup) 5.dp else 1.5.dp,
            ),
        horizontalAlignment = if (msg.out) Alignment.End else Alignment.Start
    ) {
        val isSticker = msg.media == "sticker" || msg.media == "vsticker" || msg.media == "tgs"
        val emojiCount = remember(msg.text, msg.media, msg.deleted, msg.btns.size) {
            if (msg.media.isBlank() && !msg.deleted && msg.btns.isEmpty()) pureEmojiCount(msg.text) else 0
        }
        if (isSticker) {
            var stickerFailed by remember(msg.id) { mutableStateOf(false) }
            Box(
                modifier = Modifier.size(164.dp).combinedClickable(onClick = {}, onLongClick = onLongPress),
                contentAlignment = Alignment.Center
            ) {
                if (stickerFailed) {
                    Text(msg.alt.ifBlank { "🎭" }, fontSize = 86.sp)
                } else {
                    AsyncImage(
                        model = api.mediaUrl(chatId, msg.id),
                        contentDescription = msg.alt.ifBlank { strings.stickers },
                        contentScale = ContentScale.Fit,
                        onError = { stickerFailed = true },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else if (emojiCount in 1..3) {
            // Animated jumbo emoji bubble (like Telegram)
            val pop = remember(msg.id) { Animatable(0.68f) }
            LaunchedEffect(msg.id) {
                pop.animateTo(
                    1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            Column(
                horizontalAlignment = if (msg.out) Alignment.End else Alignment.Start,
                modifier = Modifier.combinedClickable(
                    onClick = {
                        scope.launch {
                            pop.snapTo(1.22f)
                            pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                        }
                    },
                    onLongClick = onLongPress
                )
            ) {
                if (!msg.out && isGroupOrChannel && showSenderName && msg.who.isNotBlank()) {
                    Text(
                        text = msg.who,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.accent,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
                Text(
                    text = msg.text.trim(),
                    fontSize = when (emojiCount) { 1 -> 62.sp; 2 -> 46.sp; else -> 36.sp },
                    lineHeight = when (emojiCount) { 1 -> 70.sp; 2 -> 54.sp; else -> 44.sp },
                    modifier = Modifier.graphicsLayer(scaleX = pop.value, scaleY = pop.value)
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (ext.isDark) Color(0xAA1E2530) else Color(0xCCFFFFFF),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(formatTimeShort(msg.date), color = ext.subtleText, fontSize = 10.sp)
                        if (msg.out && !msg.deleted) {
                            ReadTickIcon(msg.read, tint = if (msg.sending) ext.subtleText else ext.accent, modifier = Modifier.size(13.dp))
                        }
                    }
                }
            }
        } else {
            val bubbleBrush = when {
                msg.deleted -> Brush.verticalGradient(listOf(StatusDanger.copy(alpha = 0.22f), StatusDanger.copy(alpha = 0.14f)))
                msg.out -> ext.bubbleOutGradient
                else -> Brush.verticalGradient(
                    listOf(
                        ext.bubbleIn.copy(alpha = if (ext.isDark) 0.78f else 0.86f),
                        ext.bubbleIn.copy(alpha = if (ext.isDark) 0.62f else 0.74f),
                    )
                )
            }
            val borderBrush = when {
                msg.deleted -> Brush.verticalGradient(listOf(StatusDanger.copy(alpha = 0.55f), StatusDanger.copy(alpha = 0.25f)))
                msg.out -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.10f)))
                else -> ext.specularBorder
            }
            val shadowTint = if (ext.isDark) Color.Black.copy(alpha = 0.28f) else Color(0x181E3A5F)

            Box(
                modifier = Modifier
                    .shadow(elevation = 4.dp, shape = shape, ambientColor = shadowTint, spotColor = shadowTint)
                    .clip(shape)
                    .background(bubbleBrush)
                    .border(BorderStroke(0.8.dp, borderBrush), shape)
                    .combinedClickable(onClick = {}, onLongClick = onLongPress)
            ) {
                Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.5.dp)) {
                    if (!msg.out && isGroupOrChannel && showSenderName && msg.who.isNotBlank()) {
                        Text(
                            text = msg.who,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                    if (msg.via.isNotBlank()) {
                        Text(
                            text = "@${msg.via}",
                            style = MaterialTheme.typography.labelSmall,
                            color = subFg,
                            fontStyle = FontStyle.Italic
                        )
                    }
                    if (msg.deleted && showDeleted) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 3.dp)) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.deleted, fontSize = 11.sp, color = StatusDanger, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (msg.reply > 0 && !replySnippet.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (msg.out) Color.White.copy(alpha = 0.16f) else ext.accentSoft,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier.width(2.5.dp).height(18.dp)
                                        .background(if (msg.out) Color.White else ext.accent, RoundedCornerShape(2.dp))
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = replySnippet,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg
                                )
                            }
                        }
                    }

                    when (msg.media) {
                        "photo", "image" -> {
                            val imgUrl = api.mediaUrl(chatId, msg.id)
                            AsyncImage(
                                model = imgUrl,
                                contentDescription = strings.photo,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 128.dp, max = 270.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenImage(imgUrl) }
                            )
                            if (msg.text.isNotBlank()) Spacer(Modifier.height(5.dp))
                        }
                        "video", "round", "gif" -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(184.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.7f))
                                    .clickable {
                                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(api.mediaUrl(chatId, msg.id)))) }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = api.thumbUrl(chatId, msg.id),
                                    contentDescription = msg.media,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.55f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Ijro", tint = Color.White, modifier = Modifier.size(28.dp))
                                }
                                if (msg.dur > 0) {
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                                    ) {
                                        Text(
                                            formatDuration(msg.dur),
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            if (msg.text.isNotBlank()) Spacer(Modifier.height(5.dp))
                        }
                        "audio" -> {
                            val track = MusicTrack(
                                chat = chatId, msg = msg.id,
                                title = msg.title.ifBlank { msg.file.ifBlank { "Audio" } },
                                artist = msg.artist.ifBlank { "Musiqa" },
                                dur = msg.dur,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(if (msg.out) Color.White.copy(alpha = 0.22f) else ext.accent)
                                        .clickable { onPlayAudio(track) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Ijro", tint = Color.White)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(track.title, color = fg, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
                                    Text("${track.artist} • ${formatDuration(track.dur)}", color = subFg, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                        }
                        "voice" -> {
                            val track = MusicTrack(chat = chatId, msg = msg.id, title = "Ovozli xabar", artist = formatDuration(msg.dur), dur = msg.dur)
                            val seed = abs(msg.id)
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(if (msg.out) Color.White.copy(alpha = 0.22f) else ext.accent)
                                            .clickable { onPlayAudio(track) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Ovozli xabar", tint = Color.White, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Row(
                                        modifier = Modifier.weight(1f).height(24.dp),
                                        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        repeat(18) { i ->
                                            val h = (5 + ((seed * 31 + i * 17) % 18)).dp
                                            Box(
                                                modifier = Modifier
                                                    .width(2.5.dp)
                                                    .height(h)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(
                                                        if (msg.out) Color.White.copy(alpha = if (isPlayingThis) 0.95f else 0.65f)
                                                        else ext.accent.copy(alpha = if (isPlayingThis) 1f else 0.6f)
                                                    )
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(formatDuration(msg.dur), color = subFg, fontSize = 11.sp)
                                    Spacer(Modifier.width(4.dp))
                                    Surface(
                                        onClick = onTranscribe,
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (msg.out) Color.White.copy(alpha = 0.18f) else ext.accentSoft,
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("Aa", color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                                    }
                                }
                                if (!transcription.isNullOrBlank()) {
                                    Text(transcription, color = fg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                        }
                        "file" -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onDownloadFile(api.fileUrl(chatId, msg.id)) }
                                    .padding(vertical = 2.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
                                        .background(if (msg.out) Color.White.copy(alpha = 0.2f) else ext.accentSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.InsertDriveFile, contentDescription = null, tint = if (msg.out) Color.White else ext.accent)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(msg.file.ifBlank { strings.file }, color = fg, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (msg.size > 0) Text("${msg.size / 1024} KB", color = subFg, fontSize = 11.sp)
                                }
                            }
                        }
                        "geo", "web", "other" -> {
                            if (msg.info.isNotBlank()) {
                                Text(
                                    text = msg.info,
                                    color = fg,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.clickable(enabled = msg.url.isNotBlank()) {
                                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(msg.url))) }
                                    }
                                )
                            }
                        }
                    }

                    if (msg.text.isNotBlank()) {
                        val linkColor = if (msg.out && !msg.deleted) Color(0xFFE0F2FE) else ext.accent
                        val annotated = remember(msg.text, linkColor) {
                            buildRichMessageText(
                                text = msg.text,
                                linkColor = linkColor,
                                onOpenUrl = { u -> runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u))) } },
                                onMentionTap = onMentionTap,
                                onCommandTap = onBotButtonTap,
                            )
                        }
                        Text(
                            text = annotated,
                            color = fg,
                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 21.5.sp),
                            textDecoration = if (msg.deleted) TextDecoration.LineThrough else null,
                        )
                    }

                    if (msg.btns.isNotEmpty()) {
                        Spacer(Modifier.height(7.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            msg.btns.chunked(2).forEach { rowBtns ->
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                    rowBtns.forEach { btn ->
                                        val isLink = btn.url.isNotBlank()
                                        Surface(
                                            onClick = {
                                                if (isLink) {
                                                    val targetUrl = if (btn.url.startsWith("http", true)) btn.url else "https://${btn.url}"
                                                    runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))) }
                                                } else {
                                                    onBotButtonTap(btn.text)
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (msg.out) Color.White.copy(alpha = 0.24f) else ext.accentSoft.copy(alpha = 0.9f),
                                            border = BorderStroke(
                                                0.8.dp,
                                                if (msg.out) Color.White.copy(alpha = 0.35f) else ext.accent.copy(alpha = 0.28f)
                                            ),
                                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    btn.text,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (msg.out) Color.White else ext.accent,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (isLink) {
                                                    Spacer(Modifier.width(5.dp))
                                                    Icon(
                                                        Icons.Default.OpenInNew,
                                                        contentDescription = "Ochish",
                                                        tint = if (msg.out) Color.White else ext.accent,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.align(Alignment.End).padding(top = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (msg.views != null) {
                            Icon(Icons.Default.Visibility, contentDescription = null, tint = subFg, modifier = Modifier.size(12.dp))
                            Text("${msg.views}", color = subFg, fontSize = 10.sp)
                        }
                        if (msg.edited && showEdited && !msg.deleted) {
                            Text(strings.edited, color = subFg, fontSize = 10.sp, fontStyle = FontStyle.Italic)
                        }
                        Text(formatTimeShort(msg.date), color = subFg, fontSize = 10.5.sp)
                        if (msg.out && !msg.deleted) {
                            ReadTickIcon(msg.read, tint = if (msg.sending) subFg else Color.White.copy(alpha = 0.92f), modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        if (msg.reacts.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.padding(top = 3.dp)) {
                msg.reacts.forEach { rc ->
                    Surface(
                        onClick = { onReactTap(rc.emoji) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (rc.me) ext.accentSoft else ext.glassSurfaceStrong.copy(alpha = if (ext.isDark) 0.68f else 0.80f),
                        border = BorderStroke(
                            0.8.dp,
                            if (rc.me) ext.accent.copy(alpha = 0.7f) else ext.glassBorderTop
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("${rc.emoji} ${rc.count}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp))
                    }
                }
            }
        }

        if (msg.comments != null) {
            TextButton(
                onClick = onOpenComments,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.heightIn(min = 36.dp)
            ) {
                Icon(Icons.Default.Forum, contentDescription = null, modifier = Modifier.size(14.dp), tint = ext.accent)
                Spacer(Modifier.width(4.dp))
                Text("${msg.comments} ${strings.comments}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = ext.accent)
            }
        }
    }
}
