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
) {
    val ext = UchqunTheme.colors
    val ctx = LocalContext.current

    if (msg.media == "service") {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ext.glassSurface,
                border = BorderStroke(1.dp, ext.glassBorder)
            ) {
                Text(
                    text = msg.info.ifBlank { msg.text },
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.subtleText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }
        return
    }

    val bubbleBg = when {
        msg.deleted -> StatusDanger.copy(alpha = 0.14f)
        msg.out -> ext.bubbleOut
        else -> ext.bubbleIn
    }
    val fg = if (msg.out && !msg.deleted) ext.bubbleOutContent else ext.bubbleInContent
    val subFg = if (msg.out && !msg.deleted) Color.White.copy(alpha = 0.78f) else ext.subtleText
    val shape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (msg.out) 20.dp else 6.dp,
        bottomEnd = if (msg.out) 6.dp else 20.dp,
    )

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp),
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
            Surface(
                shape = shape,
                color = bubbleBg,
                border = if (msg.out && !msg.deleted) null else BorderStroke(1.dp, if (msg.deleted) StatusDanger.copy(alpha = 0.45f) else ext.glassBorder),
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .combinedClickable(onClick = {}, onLongClick = onLongPress)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    // Sender name in groups
                    if (!msg.out && isGroupOrChannel && msg.who.isNotBlank()) {
                        Text(
                            text = msg.who,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = ext.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    // Via bot tag
                    if (msg.via.isNotBlank()) {
                        Text(
                            text = "@${msg.via}",
                            style = MaterialTheme.typography.labelSmall,
                            color = subFg,
                            fontStyle = FontStyle.Italic
                        )
                    }
                    // Deleted badge (anti-delete)
                    if (msg.deleted && showDeleted) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 2.dp)) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.deleted, fontSize = 11.sp, color = StatusDanger, fontWeight = FontWeight.Bold)
                        }
                    }
                    // Reply quote
                    if (msg.reply > 0 && !replySnippet.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (msg.out) Color.White.copy(alpha = 0.16f) else ext.accentSoft,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                Box(Modifier.width(3.dp).height(18.dp).background(if (msg.out) Color.White else ext.accent, RoundedCornerShape(2.dp)))
                                Spacer(Modifier.width(6.dp))
                                Text(replySnippet, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall, color = fg)
                            }
                        }
                    }

                    // Media content
                    when (msg.media) {
                        "photo", "image" -> {
                            val imgUrl = api.mediaUrl(chatId, msg.id)
                            AsyncImage(
                                model = imgUrl,
                                contentDescription = strings.photo,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 120.dp, max = 260.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenImage(imgUrl) }
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                        "video", "round", "gif" -> {
                            val thumb = api.thumbUrl(chatId, msg.id)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .clickable {
                                        runCatching {
                                            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(api.mediaUrl(chatId, msg.id))))
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = thumb,
                                    contentDescription = msg.media,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.55f), modifier = Modifier.size(48.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(28.dp))
                                    }
                                }
                                if (msg.dur > 0) {
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                                    ) {
                                        Text(formatDuration(msg.dur), color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                        "audio" -> {
                            val track = MusicTrack(
                                chat = chatId,
                                msg = msg.id,
                                title = msg.title.ifBlank { msg.file.ifBlank { "Audio" } },
                                artist = msg.artist.ifBlank { "Uchqun Music" },
                                dur = msg.dur,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Surface(
                                    onClick = { onPlayAudio(track) },
                                    shape = CircleShape,
                                    color = if (msg.out) Color.White.copy(alpha = 0.25f) else ext.accent,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Play audio",
                                            tint = Color.White
                                        )
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(track.title, color = fg, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
                                    Text("${track.artist} • ${formatDuration(track.dur)}", color = subFg, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                        }
                        "voice" -> {
                            val track = MusicTrack(
                                chat = chatId, msg = msg.id,
                                title = "Voice", artist = formatDuration(msg.dur), dur = msg.dur
                            )
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                                    Surface(
                                        onClick = { onPlayAudio(track) },
                                        shape = CircleShape,
                                        color = if (msg.out) Color.White.copy(alpha = 0.25f) else ext.accent,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                if (isPlayingThis) Icons.Default.Pause else Icons.Default.Mic,
                                                contentDescription = "Voice", tint = Color.White, modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Box(
                                        modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp))
                                            .background(if (msg.out) Color.White.copy(alpha = 0.35f) else ext.accent.copy(alpha = 0.25f))
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(formatDuration(msg.dur), color = subFg, fontSize = 12.sp)
                                    Spacer(Modifier.width(4.dp))
                                    Surface(
                                        onClick = onTranscribe,
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (msg.out) Color.White.copy(alpha = 0.2f) else ext.accentSoft,
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("Aa", color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp))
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
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onDownloadFile(api.fileUrl(chatId, msg.id)) }
                                    .padding(vertical = 4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (msg.out) Color.White.copy(alpha = 0.22f) else ext.accentSoft,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.InsertDriveFile, contentDescription = null, tint = if (msg.out) Color.White else ext.accent)
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(msg.file.ifBlank { strings.file }, color = fg, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.clickable(enabled = msg.url.isNotBlank()) {
                                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(msg.url))) }
                                    }
                                )
                            }
                        }
                    }

                    // Body text
                    if (msg.text.isNotBlank()) {
                        Text(
                            text = msg.text,
                            color = fg,
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = if (msg.deleted) TextDecoration.LineThrough else null,
                        )
                    }

                    // Inline Bot Buttons
                    if (msg.btns.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            msg.btns.chunked(2).forEach { rowBtns ->
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                    rowBtns.forEach { btn ->
                                        Surface(
                                            onClick = {
                                                if (btn.url.isNotBlank()) {
                                                    runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(btn.url))) }
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (msg.out) Color.White.copy(alpha = 0.2f) else ext.accentSoft,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                btn.text,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = fg,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Footer: views, edited, time, read tick
                    Row(
                        modifier = Modifier.align(Alignment.End).padding(top = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (msg.views != null) {
                            Icon(Icons.Default.Visibility, contentDescription = null, tint = subFg, modifier = Modifier.size(12.dp))
                            Text("${msg.views}", color = subFg, fontSize = 10.sp)
                        }
                        if (msg.edited && showEdited && !msg.deleted) {
                            Text(strings.edited, color = subFg, fontSize = 10.sp, fontStyle = FontStyle.Italic)
                        }
                        Text(formatTimeShort(msg.date), color = subFg, fontSize = 10.sp)
                        if (msg.out && !msg.deleted) {
                            ReadTickIcon(msg.read, tint = if (msg.sending) subFg else Color.White)
                        }
                    }
                }
            }
        }

        // Reaction Chips
        if (msg.reacts.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 3.dp)
            ) {
                msg.reacts.forEach { rc ->
                    Surface(
                        onClick = { onReactTap(rc.emoji) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (rc.me) ext.accentSoft else ext.glassSurface,
                        border = BorderStroke(1.dp, if (rc.me) ext.accent else ext.glassBorder),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = "${rc.emoji} ${rc.count}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Channel Comments link
        if (msg.comments != null) {
            TextButton(
                onClick = onOpenComments,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Icon(Icons.Default.Forum, contentDescription = null, modifier = Modifier.size(14.dp), tint = ext.accent)
                Spacer(Modifier.width(4.dp))
                Text("${msg.comments} ${strings.comments}", fontSize = 12.sp, color = ext.accent)
            }
        }
    }
}
