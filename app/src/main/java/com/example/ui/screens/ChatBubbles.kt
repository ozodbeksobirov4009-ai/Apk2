package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import kotlin.math.abs

@Composable
fun DateSeparatorPill(label: String) {
    val ext = UchqunTheme.colors
    Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (ext.isDark) Color(0xBF1E2530) else Color(0xBFFFFFFF),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ext.subtleText,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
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
) {
    val ext = UchqunTheme.colors
    val ctx = LocalContext.current

    if (msg.media == "service") {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (ext.isDark) Color(0xBF1E2530) else Color(0xBFFFFFFF),
            ) {
                Text(
                    text = msg.info.ifBlank { msg.text },
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.subtleText,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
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
        if (isSticker) {
            Box(
                modifier = Modifier.size(164.dp).combinedClickable(onClick = {}, onLongClick = onLongPress),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = api.mediaUrl(chatId, msg.id),
                    contentDescription = msg.alt.ifBlank { strings.stickers },
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            val bubbleBg = when {
                msg.deleted -> StatusDanger.copy(alpha = 0.14f)
                msg.out -> ext.bubbleOut
                else -> ext.bubbleIn
            }
            val border = when {
                msg.deleted -> BorderStroke(0.8.dp, StatusDanger.copy(alpha = 0.45f))
                !msg.out && !ext.isDark -> BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                else -> null
            }

            Surface(
                shape = shape,
                color = bubbleBg,
                border = border,
                shadowElevation = if (!ext.isDark && !msg.out) 0.5.dp else 0.dp,
                modifier = Modifier.combinedClickable(onClick = {}, onLongClick = onLongPress)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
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
                        Text(
                            text = msg.text,
                            color = fg,
                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 21.sp),
                            textDecoration = if (msg.deleted) TextDecoration.LineThrough else null,
                        )
                    }

                    if (msg.btns.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            msg.btns.chunked(2).forEach { rowBtns ->
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                    rowBtns.forEach { btn ->
                                        val isLink = btn.url.isNotBlank()
                                        Surface(
                                            onClick = {
                                                if (isLink) runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(btn.url))) }
                                                else onBotButtonTap(btn.text)
                                            },
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (msg.out) Color.White.copy(alpha = 0.22f) else ext.accentSoft,
                                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    btn.text,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (msg.out) Color.White else ext.accent,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (isLink) {
                                                    Spacer(Modifier.width(4.dp))
                                                    Icon(
                                                        Icons.Default.OpenInNew,
                                                        contentDescription = "Ochish",
                                                        tint = if (msg.out) Color.White.copy(alpha = 0.85f) else ext.accent,
                                                        modifier = Modifier.size(12.dp)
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
                        shape = RoundedCornerShape(12.dp),
                        color = if (rc.me) ext.accentSoft else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            0.8.dp,
                            if (rc.me) ext.accent else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("${rc.emoji} ${rc.count}", fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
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
