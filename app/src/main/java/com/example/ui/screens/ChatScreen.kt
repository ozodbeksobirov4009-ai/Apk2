package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.MainUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.UchqunAvatar
import com.example.ui.components.formatDuration
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.UchqunTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    dialog: DialogItem,
    state: MainUiState,
    strings: I18n.Strings,
    api: UchqunApiClient,
    playerState: PlayerState,
    recordingState: RecordingState,
    templates: List<QuickTemplate>,
    crmInfo: ChatCrmInfo?,
    chatTasks: List<ChatTaskCard>,
    initialDraft: String,
    onDraftChange: (String) -> Unit,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenTemplates: () -> Unit,
    onSaveCrm: (String, String) -> Unit,
    onAddTask: (Int, String) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onSendMessage: (String, Long) -> Unit,
    onReply: (ChatMessage?) -> Unit,
    onEdit: (ChatMessage?) -> Unit,
    onDelete: (Int, Boolean) -> Unit,
    onReact: (Int, String) -> Unit,
    onPin: (Int, Boolean) -> Unit,
    onForward: (Int, String, Boolean) -> Unit,
    onSave: (Int) -> Unit,
    onTranscribe: (Int) -> Unit,
    onLoadStickers: () -> Unit,
    onSelectStickerSet: (String?) -> Unit,
    onSendSticker: (String) -> Unit,
    onPickPhoto: () -> Unit,
    onPickFile: () -> Unit,
    onStartVoice: () -> Unit,
    onStopVoice: () -> Unit,
    onCancelVoice: () -> Unit,
    onCancelUpload: () -> Unit,
    onSearchInChat: (String) -> Unit,
    onJumpFirst: () -> Unit,
    onManageScheduled: (Int, Boolean) -> Unit,
    onPlayTrack: (MusicTrack, List<MusicTrack>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onOpenMusicPlayer: () -> Unit,
) {
    val ext = UchqunTheme.colors
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var text by remember(dialog.id) { mutableStateOf(initialDraft) }
    var showStickers by remember { mutableStateOf(false) }
    var showStyler by remember { mutableStateOf(false) }
    var showTemplates by remember { mutableStateOf(false) }
    var selectedStyle by remember { mutableStateOf(FancyStyle.NORMAL) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showPinsSheet by remember { mutableStateOf(false) }
    var showScheduledSheet by remember { mutableStateOf(false) }
    var showSchedulePicker by remember { mutableStateOf(false) }
    var showCrmSheet by remember { mutableStateOf(false) }
    var selectedMsg by remember { mutableStateOf<ChatMessage?>(null) }
    var forwardMsg by remember { mutableStateOf<ChatMessage?>(null) }
    var commentsMsg by remember { mutableStateOf<ChatMessage?>(null) }
    var lightboxUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.editingMessage?.id) {
        state.editingMessage?.let { text = it.text }
    }

    LaunchedEffect(state.activeMessages.size) {
        if (state.activeMessages.isNotEmpty()) {
            listState.animateScrollToItem(state.activeMessages.lastIndex)
        }
    }

    val messagesById = remember(state.activeMessages) { state.activeMessages.associateBy { it.id } }
    val channelAd = remember(state.ads, dialog.kind) {
        if (dialog.kind == "channel") state.ads.firstOrNull { it.type == "ad" } else null
    }
    val smartReplies = remember(dialog.kind) {
        if (dialog.kind == "channel") emptyList()
        else listOf("👍 Yaxshi", "Rahmat! 🙏", "Hozir yozaman", "Keyinroq gaplashamiz")
    }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        // Sleek Obsidian Header
        Surface(
            color = ext.glassSurfaceStrong,
            border = BorderStroke(1.dp, ext.specularBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                }
                Row(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).clickable { onOpenProfile() }.padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UchqunAvatar(
                        name = dialog.name,
                        photoUrl = api.photoUrl(dialog.id),
                        size = 42.dp,
                        isSaved = dialog.id == "me" || dialog.name == "Saqlangan xabarlar"
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(dialog.name, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = when (dialog.kind) {
                                "channel" -> strings.folderChannels
                                "group" -> strings.folderGroups
                                "bot" -> "Bot"
                                else -> if (state.ghostMode) strings.ghostOn else strings.online
                            },
                            fontSize = 11.sp,
                            color = ext.accent
                        )
                    }
                }
                IconButton(onClick = { showCrmSheet = true }, modifier = Modifier.testTag("chat_crm_btn")) {
                    val activeTag = crmInfo?.let { CrmTag.fromKey(it.tagKey) }
                    val pendingTasks = chatTasks.count { !it.done }
                    Icon(
                        if (activeTag != null || pendingTasks > 0) Icons.Default.TaskAlt else Icons.Default.Label,
                        contentDescription = "CRM va vazifalar",
                        tint = if (activeTag != null) Color(activeTag.colorHex) else if (pendingTasks > 0) ext.accent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { showSearch = !showSearch }, modifier = Modifier.testTag("chat_search_btn")) {
                    Icon(Icons.Default.Search, contentDescription = strings.search)
                }
                if (state.scheduledMessages.isNotEmpty()) {
                    IconButton(onClick = { showScheduledSheet = true }, modifier = Modifier.testTag("chat_scheduled_btn")) {
                        Icon(Icons.Default.Schedule, contentDescription = strings.scheduledMsgs, tint = ext.accent)
                    }
                }
                IconButton(onClick = onJumpFirst, modifier = Modifier.testTag("chat_first_btn")) {
                    Icon(Icons.Default.VerticalAlignTop, contentDescription = strings.firstMessage)
                }
            }
        }

        // Compact CRM Tag & Tasks Strip
        val headerCrmTag = crmInfo?.let { CrmTag.fromKey(it.tagKey) }
        val openTaskCount = chatTasks.count { !it.done }
        if (headerCrmTag != null || !crmInfo?.note.isNullOrBlank() || chatTasks.isNotEmpty()) {
            Surface(
                onClick = { showCrmSheet = true },
                color = ext.glassSurfaceStrong,
                border = BorderStroke(0.5.dp, ext.glassBorder),
                modifier = Modifier.fillMaxWidth().testTag("chat_crm_strip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (headerCrmTag != null) {
                        val tagColor = Color(headerCrmTag.colorHex)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = tagColor.copy(alpha = 0.2f),
                            border = BorderStroke(0.8.dp, tagColor.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = headerCrmTag.label,
                                color = tagColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    val summaryText = when {
                        !crmInfo?.note.isNullOrBlank() -> crmInfo!!.note
                        openTaskCount > 0 -> "$openTaskCount ta ochiq vazifa"
                        chatTasks.isNotEmpty() -> "Barcha vazifalar bajarildi ✓"
                        else -> ""
                    }
                    Text(
                        text = summaryText,
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.subtleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (chatTasks.isNotEmpty()) {
                        Surface(
                            shape = CircleShape,
                            color = ext.accentSoft
                        ) {
                            Text(
                                text = "${chatTasks.count { it.done }}/${chatTasks.size}",
                                color = ext.accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // In-Chat Search
        AnimatedVisibility(visible = showSearch) {
            GlassCard(cornerRadius = 16.dp, strong = true, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it; onSearchInChat(it) },
                            placeholder = { Text(strings.search) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showSearch = false; searchQuery = ""; onSearchInChat("") }) {
                            Icon(Icons.Default.Close, contentDescription = strings.close)
                        }
                    }
                    state.chatSearchHits.take(4).forEach { hit ->
                        Text(
                            text = "${hit.who}: ${hit.text}",
                            maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth().clickable {
                                val idx = state.activeMessages.indexOfFirst { it.id == hit.id }
                                if (idx >= 0) scope.launch { listState.animateScrollToItem(idx) }
                                showSearch = false
                            }.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Music Mini Bar
        AnimatedVisibility(visible = playerState.isActive && state.prefs.showMusicBar) {
            Surface(onClick = onOpenMusicPlayer, color = ext.accentSoft, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = ext.accent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${playerState.current?.title.orEmpty()} — ${playerState.current?.artist.orEmpty()}", maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = onTogglePlayPause) {
                        Icon(if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null, tint = ext.accent)
                    }
                }
            }
        }

        // Pinned Message Bar
        if (state.pinnedMessages.isNotEmpty() && state.prefs.showPinBar) {
            val topPin = state.pinnedMessages.first()
            Surface(onClick = { showPinsSheet = true }, color = ext.glassSurfaceStrong, border = BorderStroke(0.5.dp, ext.glassBorder), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(3.dp).height(26.dp).background(ext.accentGradient, RoundedCornerShape(2.dp)))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.pinnedMessages, fontSize = 11.sp, color = ext.accent, fontWeight = FontWeight.ExtraBold)
                        Text(topPin.text.ifBlank { topPin.info }, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.Default.PushPin, contentDescription = null, tint = ext.accent, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Messages
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (state.messagesLoading && state.activeMessages.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.activeMessages.isEmpty()) {
                GlassCard(modifier = Modifier.align(Alignment.Center).padding(28.dp), glow = true) {
                    Text(strings.noMessages, modifier = Modifier.padding(22.dp), color = ext.subtleText, fontWeight = FontWeight.Medium)
                }
            } else {
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 8.dp)) {
                    items(state.activeMessages, key = { "m_${it.id}" }) { msg ->
                        val replyText = if (msg.reply > 0) messagesById[msg.reply]?.let { it.text.ifBlank { it.info } } else null
                        MessageBubbleCard(
                            msg = msg, chatId = dialog.id, api = api, strings = strings,
                            showEdited = state.prefs.showEdited, showDeleted = state.prefs.showDeleted,
                            isGroupOrChannel = dialog.kind == "group" || dialog.kind == "channel",
                            replySnippet = replyText, transcription = state.transcriptions[msg.id],
                            isPlayingThis = playerState.isPlaying && playerState.current?.chat == dialog.id && playerState.current?.msg == msg.id,
                            onLongPress = { selectedMsg = msg },
                            onReactTap = { emoji -> onReact(msg.id, emoji) },
                            onOpenImage = { url -> lightboxUrl = url },
                            onPlayAudio = { track -> onPlayTrack(track, listOf(track)) },
                            onTranscribe = { onTranscribe(msg.id) },
                            onOpenComments = { commentsMsg = msg },
                            onDownloadFile = { url -> runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } },
                        )
                    }
                    if (channelAd != null) {
                        item(key = "channel_ad") {
                            LaunchedEffect(channelAd.id) { api.trackAdEvent(channelAd.id, "v") }
                            GlassCard(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                                borderBrush = ext.accentGradient,
                                onClick = {
                                    if (channelAd.url.isNotBlank()) {
                                        scope.launch { api.trackAdEvent(channelAd.id, "c") }
                                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(channelAd.url))) }
                                    }
                                }
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(strings.sponsored.uppercase(), fontSize = 10.sp, color = ext.accent, fontWeight = FontWeight.ExtraBold)
                                    if (channelAd.title.isNotBlank()) Text(channelAd.title, fontWeight = FontWeight.Bold)
                                    Text(channelAd.text, style = MaterialTheme.typography.bodySmall, color = ext.subtleText)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Upload Progress
        AnimatedVisibility(visible = state.uploadProgress.active) {
            GlassCard(cornerRadius = 16.dp, strong = true, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${state.uploadProgress.fileName} (${state.uploadProgress.percent}%)", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(progress = { state.uploadProgress.percent / 100f }, modifier = Modifier.fillMaxWidth())
                    }
                    IconButton(onClick = onCancelUpload) { Icon(Icons.Default.Close, contentDescription = strings.cancel) }
                }
            }
        }

        // Reply / Edit Bar
        AnimatedVisibility(visible = state.replyingTo != null || state.editingMessage != null) {
            val target = state.editingMessage ?: state.replyingTo
            Surface(color = ext.glassSurfaceStrong, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (state.editingMessage != null) Icons.Default.Edit else Icons.Default.Reply, contentDescription = null, tint = ext.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (state.editingMessage != null) strings.edit else strings.reply, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = ext.accent)
                        Text(target?.text.orEmpty().ifBlank { target?.info.orEmpty() }, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { onReply(null); onEdit(null); if (state.editingMessage != null) text = "" }) {
                        Icon(Icons.Default.Close, contentDescription = strings.close)
                    }
                }
            }
        }

        // Fancy Unicode Text Styler Bar
        AnimatedVisibility(visible = showStyler && !dialog.readOnly) {
            Surface(color = ext.glassSurfaceStrong, border = BorderStroke(0.5.dp, ext.glassBorder), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FancyStyle.entries.forEach { st ->
                        val sel = selectedStyle == st
                        Surface(
                            onClick = {
                                selectedStyle = st
                                if (text.isNotBlank() && st != FancyStyle.NORMAL) {
                                    text = TextStyler.apply(text, st)
                                    onDraftChange(text)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (sel) ext.accentSoft else ext.glassSurface,
                            border = BorderStroke(1.dp, if (sel) ext.accent else ext.glassBorder),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(st.sample, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(st.label, fontSize = 9.sp, color = ext.subtleText)
                            }
                        }
                    }
                }
            }
        }

        // Quick Reply Templates Panel
        AnimatedVisibility(visible = showTemplates && !dialog.readOnly) {
            Surface(color = ext.glassSurfaceStrong, border = BorderStroke(0.5.dp, ext.glassBorder), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Tez javob shablonlari", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = ext.accent, modifier = Modifier.weight(1f))
                        TextButton(onClick = { showTemplates = false; onOpenTemplates() }) { Text("Tahrirlash", fontSize = 11.sp) }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        templates.forEach { tpl ->
                            Surface(
                                onClick = {
                                    text = if (text.isBlank()) tpl.text else "$text ${tpl.text}"
                                    onDraftChange(text)
                                    showTemplates = false
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = ext.accentSoft,
                                border = BorderStroke(1.dp, ext.accent.copy(alpha = 0.35f)),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(tpl.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                    }
                }
            }
        }

        // Smart Reply Quick Chips
        if (!dialog.readOnly && text.isBlank() && !showStickers && !showStyler && !showTemplates && smartReplies.isNotEmpty() && !recordingState.isRecording) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                smartReplies.forEach { chip ->
                    Surface(
                        onClick = { onSendMessage(chip, 0L) },
                        shape = RoundedCornerShape(16.dp),
                        color = ext.glassSurfaceElevated,
                        border = BorderStroke(1.dp, ext.specularBorder),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(chip, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp))
                    }
                }
            }
        }

        // Stickers Picker
        AnimatedVisibility(visible = showStickers) {
            Surface(color = ext.glassSurfaceStrong, border = BorderStroke(1.dp, ext.glassBorder), modifier = Modifier.fillMaxWidth().height(250.dp)) {
                Column {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = true, onClick = { onSelectStickerSet(null) }, label = { Text("Recent", fontSize = 11.sp) })
                        state.stickerSets.take(3).forEach { set ->
                            FilterChip(selected = false, onClick = { onSelectStickerSet(set.id) }, label = { Text(set.title.take(10), fontSize = 11.sp) })
                        }
                    }
                    LazyVerticalGrid(columns = GridCells.Fixed(4), contentPadding = PaddingValues(8.dp)) {
                        items(state.activeStickerSet, key = { it.id }) { st ->
                            Box(
                                modifier = Modifier.aspectRatio(1f).padding(4.dp).clip(RoundedCornerShape(10.dp))
                                    .clickable { onSendSticker(st.id); showStickers = false },
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(model = api.stickerUrl(st.id), contentDescription = st.alt, modifier = Modifier.fillMaxSize())
                            }
                        }
                    }
                }
            }
        }

        // Composer OR Read-only
        if (dialog.readOnly) {
            Surface(color = ext.glassSurfaceStrong, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.Center) {
                    Text(strings.readOnlyHint, color = ext.subtleText, fontWeight = FontWeight.SemiBold)
                }
            }
        } else if (recordingState.isRecording) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = StatusDanger.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FiberManualRecord, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.recording} ${formatDuration(recordingState.elapsedSec)}", fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onCancelVoice) { Text(strings.cancel, color = StatusDanger) }
                    Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(ext.accentGradient).clickable { onStopVoice() }, contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.send, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = ext.glassSurfaceStrong,
                border = BorderStroke(1.dp, ext.specularBorder),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)
                    .shadow(14.dp, RoundedCornerShape(30.dp), ambientColor = ext.cardGlow, spotColor = ext.cardGlow)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) {
                    IconButton(onClick = { showStickers = !showStickers; showStyler = false; showTemplates = false; if (showStickers) onLoadStickers() }, modifier = Modifier.testTag("chat_stickers_btn")) {
                        Icon(Icons.Default.EmojiEmotions, contentDescription = strings.stickers, tint = if (showStickers) ext.accent else ext.subtleText)
                    }
                    IconButton(onClick = { showStyler = !showStyler; showStickers = false; showTemplates = false }, modifier = Modifier.testTag("chat_styler_btn")) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Fonts", tint = if (showStyler) ext.accent else ext.subtleText)
                    }
                    TextField(
                        value = text,
                        onValueChange = { text = it; onDraftChange(it) },
                        placeholder = { Text(strings.messageHint, color = ext.subtleText) },
                        maxLines = 4,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                        ),
                        modifier = Modifier.weight(1f).testTag("chat_message_input")
                    )
                    IconButton(onClick = { showTemplates = !showTemplates; showStickers = false; showStyler = false }, modifier = Modifier.testTag("chat_templates_btn")) {
                        Icon(Icons.Default.Bolt, contentDescription = "Templates", tint = if (showTemplates) ext.accent else ext.subtleText)
                    }
                    IconButton(onClick = onPickPhoto, modifier = Modifier.testTag("chat_photo_btn")) {
                        Icon(Icons.Default.Photo, contentDescription = strings.photo, tint = ext.subtleText)
                    }
                    IconButton(onClick = onPickFile, modifier = Modifier.testTag("chat_file_btn")) {
                        Icon(Icons.Default.AttachFile, contentDescription = strings.file, tint = ext.subtleText)
                    }
                    if (text.isBlank()) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(ext.accentSoft).clickable { onStartVoice() }.testTag("chat_mic_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = strings.recording, tint = ext.accent)
                        }
                    } else {
                        IconButton(onClick = { showSchedulePicker = true }, modifier = Modifier.testTag("chat_schedule_send_btn")) {
                            Icon(Icons.Default.ScheduleSend, contentDescription = strings.schedule, tint = ext.subtleText)
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .shadow(8.dp, CircleShape, ambientColor = ext.accent, spotColor = ext.accentSecondary)
                                .clip(CircleShape)
                                .background(ext.accentGradient)
                                .clickable {
                                    val toSend = text
                                    text = ""
                                    onSendMessage(toSend, 0L)
                                }
                                .testTag("chat_send_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.send, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }

    // Message Action Dialog
    selectedMsg?.let { msg ->
        AlertDialog(
            onDismissRequest = { selectedMsg = null },
            title = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("👍", "❤️", "🔥", "😂", "👏", "😮").forEach { emoji ->
                        Text(emoji, fontSize = 24.sp, modifier = Modifier.clickable { onReact(msg.id, emoji); selectedMsg = null }.padding(4.dp))
                    }
                }
            },
            text = {
                Column {
                    listOf(
                        Triple(strings.reply, Icons.Default.Reply) { onReply(msg) },
                        Triple(strings.copy, Icons.Default.ContentCopy) { clipboard.setText(AnnotatedString(msg.text)); Toast.makeText(ctx, "✓", Toast.LENGTH_SHORT).show() },
                        Triple(strings.forward, Icons.Default.Forward) { forwardMsg = msg },
                        Triple(strings.saveToSaved, Icons.Default.Bookmark) { onSave(msg.id) },
                        Triple("Vazifa qilish", Icons.Default.CheckCircleOutline) {
                            val taskText = msg.text.ifBlank { msg.info }.ifBlank { "Xabar #${msg.id}" }
                            onAddTask(msg.id, taskText)
                            Toast.makeText(ctx, "Vazifaga qo‘shildi ✓", Toast.LENGTH_SHORT).show()
                        },
                        Triple(if (msg.pinned) strings.unpin else strings.pin, Icons.Default.PushPin) { onPin(msg.id, !msg.pinned) },
                    ).forEach { (label, icon, act) ->
                        ListItem(headlineContent = { Text(label) }, leadingContent = { Icon(icon, contentDescription = null) }, modifier = Modifier.clickable { act(); selectedMsg = null })
                    }
                    if (msg.out && msg.text.isNotBlank()) {
                        ListItem(headlineContent = { Text(strings.edit) }, leadingContent = { Icon(Icons.Default.Edit, contentDescription = null) }, modifier = Modifier.clickable { onEdit(msg); selectedMsg = null })
                    }
                    ListItem(headlineContent = { Text(strings.delete, color = StatusDanger) }, leadingContent = { Icon(Icons.Default.Delete, contentDescription = null, tint = StatusDanger) }, modifier = Modifier.clickable { onDelete(msg.id, msg.out); selectedMsg = null })
                }
            },
            confirmButton = { TextButton(onClick = { selectedMsg = null }) { Text(strings.close) } }
        )
    }

    forwardMsg?.let { msg ->
        var anon by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { forwardMsg = null },
            title = { Text(strings.forward) },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = anon, onCheckedChange = { anon = it })
                        Text(strings.forwardAnon, style = MaterialTheme.typography.bodySmall)
                    }
                    LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                        items(state.dialogs.take(25)) { target ->
                            ListItem(
                                headlineContent = { Text(target.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                leadingContent = { UchqunAvatar(target.name, api.photoUrl(target.id), size = 34.dp) },
                                modifier = Modifier.clickable { onForward(msg.id, target.id, anon); forwardMsg = null }
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { forwardMsg = null }) { Text(strings.cancel) } }
        )
    }

    if (showSchedulePicker) {
        val now = System.currentTimeMillis() / 1000L
        AlertDialog(
            onDismissRequest = { showSchedulePicker = false },
            title = { Text(strings.schedule) },
            text = {
                Column {
                    listOf("+10 min" to 600L, "+1 hour" to 3600L, "+3 hours" to 10800L, "+1 day" to 86400L).forEach { (label, delta) ->
                        ListItem(
                            headlineContent = { Text(label) },
                            leadingContent = { Icon(Icons.Default.Schedule, contentDescription = null) },
                            modifier = Modifier.clickable {
                                val t = text; text = ""; onSendMessage(t, now + delta); showSchedulePicker = false
                            }
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSchedulePicker = false }) { Text(strings.cancel) } }
        )
    }

    if (showPinsSheet) {
        ModalBottomSheet(onDismissRequest = { showPinsSheet = false }) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(strings.pinnedMessages, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                state.pinnedMessages.forEach { p ->
                    ListItem(
                        headlineContent = { Text(p.text.ifBlank { p.info }, maxLines = 2) },
                        supportingContent = { Text(formatTimeShort(p.date)) },
                        trailingContent = { IconButton(onClick = { onPin(p.id, false) }) { Icon(Icons.Default.Close, contentDescription = strings.unpin) } }
                    )
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showScheduledSheet) {
        ModalBottomSheet(onDismissRequest = { showScheduledSheet = false }) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(strings.scheduledMsgs, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                state.scheduledMessages.forEach { sc ->
                    ListItem(
                        headlineContent = { Text(sc.text, maxLines = 2) },
                        supportingContent = { Text(formatTimeShort(sc.date)) },
                        trailingContent = {
                            Row {
                                TextButton(onClick = { onManageScheduled(sc.id, true) }) { Text(strings.sendNow) }
                                IconButton(onClick = { onManageScheduled(sc.id, false) }) { Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = StatusDanger) }
                            }
                        }
                    )
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showCrmSheet) {
        CrmAndTasksSheet(
            dialogName = dialog.name,
            crmInfo = crmInfo,
            tasks = chatTasks,
            onSaveCrm = onSaveCrm,
            onAddTask = { txt -> onAddTask(0, txt) },
            onToggleTask = onToggleTask,
            onDeleteTask = onDeleteTask,
            onDismiss = { showCrmSheet = false },
        )
    }

    commentsMsg?.let { cm ->
        CommentsSheet(chatId = dialog.id, msgId = cm.id, api = api, strings = strings, onDismiss = { commentsMsg = null })
    }

    lightboxUrl?.let { url ->
        var scale by remember { mutableStateOf(1f) }
        var offsetX by remember { mutableStateOf(0f) }
        var offsetY by remember { mutableStateOf(0f) }
        Dialog(onDismissRequest = { lightboxUrl = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black).pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 4f)
                        if (scale > 1f) { offsetX += pan.x; offsetY += pan.y } else { offsetX = 0f; offsetY = 0f }
                    }
                }
            ) {
                AsyncImage(
                    model = url, contentDescription = strings.photo, contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().graphicsLayer(scaleX = scale, scaleY = scale, translationX = offsetX, translationY = offsetY)
                )
                IconButton(onClick = { lightboxUrl = null }, modifier = Modifier.align(Alignment.TopEnd).safeDrawingPadding().padding(12.dp)) {
                    Icon(Icons.Default.Close, contentDescription = strings.close, tint = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentsSheet(
    chatId: String,
    msgId: Int,
    api: UchqunApiClient,
    strings: I18n.Strings,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(strings.comments) }
    var comments by remember { mutableStateOf<List<ThreadComment>>(emptyList()) }
    var input by remember { mutableStateOf("") }

    LaunchedEffect(chatId, msgId) {
        runCatching { api.getThread(chatId, msgId) }.onSuccess { (n, list) -> if (n.isNotBlank()) title = n; comments = list }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp).imePadding()) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            LazyColumn(modifier = Modifier.weight(1f, fill = false).heightIn(max = 320.dp)) {
                items(comments) { c ->
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text(c.who.ifBlank { "User" }, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = UchqunTheme.colors.accent)
                        Text(c.text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                OutlinedTextField(value = input, onValueChange = { input = it }, placeholder = { Text(strings.messageHint) }, singleLine = true, shape = RoundedCornerShape(18.dp), modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    val t = input.trim()
                    if (t.isNotEmpty()) {
                        input = ""
                        scope.launch {
                            runCatching { api.postThreadComment(chatId, msgId, t) }.onSuccess {
                                runCatching { api.getThread(chatId, msgId) }.onSuccess { (_, list) -> comments = list }
                            }
                        }
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.send, tint = UchqunTheme.colors.accent)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CrmAndTasksSheet(
    dialogName: String,
    crmInfo: ChatCrmInfo?,
    tasks: List<ChatTaskCard>,
    onSaveCrm: (String, String) -> Unit,
    onAddTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = UchqunTheme.colors
    var selectedTag by remember(crmInfo) { mutableStateOf(crmInfo?.tagKey.orEmpty()) }
    var note by remember(crmInfo) { mutableStateOf(crmInfo?.note.orEmpty()) }
    var newTask by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 24.dp).imePadding()) {
            Text(dialogName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("CRM teg, izoh va chat vazifalari", style = MaterialTheme.typography.bodySmall, color = ext.subtleText)
            Spacer(Modifier.height(14.dp))

            Text("Holat tegi", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CrmTag.entries.forEach { tag ->
                    val tagColor = Color(tag.colorHex)
                    val selected = selectedTag == tag.key
                    Surface(
                        onClick = { selectedTag = if (selected) "" else tag.key },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) tagColor.copy(alpha = 0.25f) else ext.glassSurface,
                        border = BorderStroke(1.dp, if (selected) tagColor else ext.glassBorder),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = tag.label,
                            color = if (selected) tagColor else MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Shaxsiy izoh (faqat sizga ko‘rinadi)") },
                placeholder = { Text("Masalan: Buyurtma 250 000 so‘m, payshanba kuni") },
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { onSaveCrm(selectedTag, note) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("CRM ma’lumotini saqlash", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(18.dp))
            Text("Chat vazifalari (${tasks.count { it.done }}/${tasks.size})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newTask,
                    onValueChange = { newTask = it },
                    placeholder = { Text("Yangi vazifa qo‘shish...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                FilledIconButton(
                    onClick = {
                        if (newTask.isNotBlank()) {
                            onAddTask(newTask.trim())
                            newTask = ""
                        }
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Qo‘shish")
                }
            }
            Spacer(Modifier.height(8.dp))
            if (tasks.isEmpty()) {
                Text("Hali vazifa yo‘q. Xabarni bosib turib «Vazifa qilish» ni tanlashingiz mumkin.", style = MaterialTheme.typography.bodySmall, color = ext.subtleText, modifier = Modifier.padding(vertical = 8.dp))
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 220.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(tasks, key = { it.id }) { task ->
                        GlassCard(cornerRadius = 14.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = task.done, onCheckedChange = { onToggleTask(task.id) })
                                Text(
                                    text = task.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (task.done) ext.subtleText else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onDeleteTask(task.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "O‘chirish", tint = StatusDanger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
