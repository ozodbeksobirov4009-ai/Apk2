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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.components.ChatWallpaperBackdrop
import com.example.ui.components.GlassSurface
import com.example.ui.components.UchqunAvatar
import com.example.ui.components.formatDateHeader
import com.example.ui.components.formatDuration
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusGhost
import com.example.ui.theme.UchqunTheme
import kotlinx.coroutines.launch
import java.util.Calendar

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
    initialDraft: String,
    onDraftChange: (String) -> Unit,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenAutoReply: () -> Unit,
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
    onSendGif: (fromChatId: String, msgId: Int) -> Unit = { _, _ -> },
    onOpenMention: (String) -> Unit = {},
) {
    val ext = UchqunTheme.colors
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var text by remember(dialog.id) { mutableStateOf(initialDraft) }
    var showStickers by remember { mutableStateOf(false) }
    var showReplyKeyboard by remember { mutableStateOf(true) }
    var showTemplates by remember { mutableStateOf(false) }
    var showBotCommands by remember { mutableStateOf(false) }
    var showAttachMenu by remember { mutableStateOf(false) }
    var showHeaderMenu by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showPinsSheet by remember { mutableStateOf(false) }
    var showScheduledSheet by remember { mutableStateOf(false) }
    var showSchedulePicker by remember { mutableStateOf(false) }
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
    val botCommands = remember(state.activeMessages, dialog.kind) {
        val defaults = listOf("/start", "/help", "/menu", "/settings", "/cancel")
        val found = state.activeMessages
            .flatMap { m -> Regex("/[a-zA-Z][a-zA-Z0-9_]{1,28}").findAll(m.text).map { it.value.lowercase() }.toList() }
        (found + defaults).distinct().take(12)
    }
    // Latest incoming message's non-URL buttons double as a Telegram-style ReplyKeyboard dock
    val replyKeyboardButtons = remember(state.activeMessages) {
        state.activeMessages
            .lastOrNull { !it.out && it.btns.any { b -> b.url.isBlank() } }
            ?.btns
            ?.filter { it.url.isBlank() }
            ?.take(6)
            .orEmpty()
    }

    fun dayKey(sec: Long): Int {
        if (sec <= 0L) return -1
        val cal = Calendar.getInstance().apply { timeInMillis = sec * 1000L }
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed luminous wallpaper shines behind floating glass header & composer dock
        ChatWallpaperBackdrop(
            wallpaper = state.prefs.wallpaper,
            customWallpaperUri = state.prefs.customWallpaperUri
        )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .safeDrawingPadding()
            .imePadding()
    ) {
        // Floating Frosted Liquid Glass Header
        GlassSurface(
            shape = RoundedCornerShape(24.dp),
            strong = true,
            elevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenProfile() }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UchqunAvatar(
                        name = dialog.name,
                        photoUrl = api.photoUrl(dialog.id),
                        size = 40.dp,
                        isSaved = dialog.id == "me" || dialog.name == "Saqlangan xabarlar"
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = dialog.name,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.5.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when (dialog.kind) {
                                "channel" -> strings.folderChannels
                                "group" -> strings.folderGroups
                                "bot" -> "Bot"
                                else -> if (state.ghostMode) strings.ghostOn else strings.online
                            },
                            fontSize = 12.sp,
                            color = if (state.ghostMode && dialog.kind == "user") StatusGhost else ext.subtleText
                        )
                    }
                }
                IconButton(onClick = { showSearch = !showSearch }, modifier = Modifier.testTag("chat_search_btn")) {
                    Icon(Icons.Default.Search, contentDescription = strings.search)
                }
                Box {
                    IconButton(onClick = { showHeaderMenu = true }, modifier = Modifier.testTag("chat_menu_btn")) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menyu")
                    }
                    DropdownMenu(expanded = showHeaderMenu, onDismissRequest = { showHeaderMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Profil") },
                            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                            onClick = { showHeaderMenu = false; onOpenProfile() }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.firstMessage) },
                            leadingIcon = { Icon(Icons.Default.VerticalAlignTop, contentDescription = null) },
                            onClick = { showHeaderMenu = false; onJumpFirst() }
                        )
                        if (state.scheduledMessages.isNotEmpty()) {
                            DropdownMenuItem(
                                text = { Text("${strings.scheduledMsgs} (${state.scheduledMessages.size})") },
                                leadingIcon = { Icon(Icons.Outlined.Schedule, contentDescription = null) },
                                onClick = { showHeaderMenu = false; showScheduledSheet = true }
                            )
                        }
                        if (!dialog.readOnly) {
                            DropdownMenuItem(
                                text = { Text("Tez javoblar") },
                                leadingIcon = { Icon(Icons.Outlined.Bolt, contentDescription = null) },
                                onClick = { showHeaderMenu = false; showTemplates = !showTemplates; showStickers = false }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Avtojavob sozlamalari") },
                            leadingIcon = { Icon(Icons.Outlined.SmartToy, contentDescription = null) },
                            onClick = { showHeaderMenu = false; onOpenAutoReply() }
                        )
                    }
                }
            }
        }

        // In-Chat Search
        AnimatedVisibility(visible = showSearch) {
            GlassSurface(
                shape = RoundedCornerShape(18.dp),
                strong = true,
                elevation = 6.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it; onSearchInChat(it) },
                        placeholder = { Text(strings.search, color = ext.subtleText) },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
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
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val idx = state.activeMessages.indexOfFirst { it.id == hit.id }
                                if (idx >= 0) scope.launch { listState.animateScrollToItem(idx) }
                                showSearch = false
                            }
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
            }
        }

        // Music Mini Bar
        AnimatedVisibility(visible = playerState.isActive && state.prefs.showMusicBar) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ext.accentSoft.copy(alpha = 0.55f))
                    .clickable { onOpenMusicPlayer() }
                    .padding(horizontal = 14.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = ext.accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "${playerState.current?.title.orEmpty()} — ${playerState.current?.artist.orEmpty()}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onTogglePlayPause) {
                    Icon(if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null, tint = ext.accent)
                }
            }
        }

        // Pinned Message Bar (Frosted Glass Pill)
        if (state.pinnedMessages.isNotEmpty() && state.prefs.showPinBar) {
            val topPin = state.pinnedMessages.first()
            GlassSurface(
                shape = RoundedCornerShape(16.dp),
                strong = false,
                elevation = 4.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPinsSheet = true }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(3.dp).height(26.dp).background(ext.accent, RoundedCornerShape(2.dp)))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.pinnedMessages, fontSize = 11.sp, color = ext.accent, fontWeight = FontWeight.SemiBold)
                        Text(topPin.text.ifBlank { topPin.info }, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.Outlined.PushPin, contentDescription = null, tint = ext.subtleText, modifier = Modifier.size(17.dp))
                }
            }
        }

        // Chat Conversation Area (wallpaper already fills screen edge-to-edge)
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {

            if (state.messagesLoading && state.activeMessages.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.activeMessages.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = ext.glassSurfaceStrong.copy(alpha = if (ext.isDark) 0.78f else 0.85f),
                    border = BorderStroke(0.9.dp, ext.specularBorder),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(28.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(enabled = !dialog.readOnly && dialog.kind != "bot") {
                            onSendMessage("👋", 0L)
                        }
                        .testTag("empty_chat_greeting")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when {
                            dialog.kind == "bot" -> {
                                Text("🤖", fontSize = 54.sp)
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    dialog.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Botni ishga tushirish uchun bosing",
                                    color = ext.subtleText,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Spacer(Modifier.height(14.dp))
                                Button(
                                    onClick = { onSendMessage("/start", 0L) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("bot_start_btn")
                                ) {
                                    Text("BOSHLASH (/start)", fontWeight = FontWeight.Bold)
                                }
                            }
                            !dialog.readOnly -> {
                                Text("👋", fontSize = 64.sp)
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    "Hali xabarlar yo‘q",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Salomlashish uchun bosing",
                                    color = ext.accent,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            else -> {
                                Text(strings.noMessages, color = ext.subtleText)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    itemsIndexed(state.activeMessages, key = { _, it -> "m_${it.id}" }) { index, msg ->
                        val prev = state.activeMessages.getOrNull(index - 1)
                        val next = state.activeMessages.getOrNull(index + 1)

                        val showDate = prev == null || dayKey(prev.date) != dayKey(msg.date)
                        if (showDate && msg.date > 0L) {
                            DateSeparatorPill(formatDateHeader(msg.date))
                        }

                        val sameSenderAsPrev = prev != null && !showDate && prev.media != "service" && prev.out == msg.out && prev.uid == msg.uid
                        val sameSenderAsNext = next != null && dayKey(next.date) == dayKey(msg.date) && next.media != "service" && next.out == msg.out && next.uid == msg.uid

                        val replyText = if (msg.reply > 0) messagesById[msg.reply]?.let { it.text.ifBlank { it.info } } else null
                        MessageBubbleCard(
                            msg = msg,
                            chatId = dialog.id,
                            api = api,
                            strings = strings,
                            showEdited = state.prefs.showEdited,
                            showDeleted = state.prefs.showDeleted,
                            isGroupOrChannel = dialog.kind == "group" || dialog.kind == "channel",
                            showSenderName = !sameSenderAsPrev,
                            isLastInGroup = !sameSenderAsNext,
                            replySnippet = replyText,
                            transcription = state.transcriptions[msg.id],
                            isPlayingThis = playerState.isPlaying && playerState.current?.chat == dialog.id && playerState.current?.msg == msg.id,
                            onLongPress = { selectedMsg = msg },
                            onReactTap = { emoji -> onReact(msg.id, emoji) },
                            onOpenImage = { url -> lightboxUrl = url },
                            onPlayAudio = { track -> onPlayTrack(track, listOf(track)) },
                            onTranscribe = { onTranscribe(msg.id) },
                            onOpenComments = { commentsMsg = msg },
                            onDownloadFile = { url -> runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } },
                            onBotButtonTap = { btnText -> onSendMessage(btnText, 0L) },
                            onMentionTap = onOpenMention,
                        )
                    }
                    if (channelAd != null) {
                        item(key = "channel_ad") {
                            LaunchedEffect(channelAd.id) { api.trackAdEvent(channelAd.id, "v") }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ext.glassSurfaceStrong.copy(alpha = if (ext.isDark) 0.78f else 0.85f),
                                border = BorderStroke(0.8.dp, ext.specularBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                                    .clickable {
                                        if (channelAd.url.isNotBlank()) {
                                            scope.launch { api.trackAdEvent(channelAd.id, "c") }
                                            runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(channelAd.url))) }
                                        }
                                    }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(strings.sponsored.uppercase(), fontSize = 10.sp, color = ext.accent, fontWeight = FontWeight.Bold)
                                    if (channelAd.title.isNotBlank()) Text(channelAd.title, fontWeight = FontWeight.SemiBold)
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
            GlassSurface(
                shape = RoundedCornerShape(16.dp),
                strong = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
            GlassSurface(
                shape = RoundedCornerShape(18.dp),
                strong = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(if (state.editingMessage != null) Icons.Default.Edit else Icons.Default.Reply, contentDescription = null, tint = ext.accent, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (state.editingMessage != null) strings.edit else strings.reply, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ext.accent)
                        Text(target?.text.orEmpty().ifBlank { target?.info.orEmpty() }, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = ext.subtleText)
                    }
                    IconButton(onClick = { onReply(null); onEdit(null); if (state.editingMessage != null) text = "" }) {
                        Icon(Icons.Default.Close, contentDescription = strings.close)
                    }
                }
            }
        }

        // Optional Quick Templates Strip (opened from attach or header menu)
        AnimatedVisibility(visible = showTemplates && !dialog.readOnly) {
            GlassSurface(
                shape = RoundedCornerShape(18.dp),
                strong = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tez javoblar", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = ext.accent, modifier = Modifier.weight(1f))
                    TextButton(onClick = { showTemplates = false; onOpenTemplates() }) { Text("Boshqarish", fontSize = 12.sp) }
                    IconButton(onClick = { showTemplates = false }) { Icon(Icons.Default.Close, contentDescription = strings.close, modifier = Modifier.size(18.dp)) }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp).padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    templates.forEach { tpl ->
                        Surface(
                            onClick = {
                                text = if (text.isBlank()) tpl.text else "$text ${tpl.text}"
                                onDraftChange(text)
                                showTemplates = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = ext.accentSoft,
                            border = BorderStroke(0.7.dp, ext.accent.copy(alpha = 0.35f)),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(tpl.title, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = ext.accent, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                        }
                    }
                }
            }
            }
        }

        // Bot Slash Commands Panel (shown on '/' tap or when typing '/')
        AnimatedVisibility(visible = (showBotCommands || (text.startsWith("/") && !text.contains(" "))) && !dialog.readOnly && (dialog.kind == "bot" || text.startsWith("/"))) {
            val filteredCmds = remember(botCommands, text) {
                if (text.startsWith("/")) botCommands.filter { it.startsWith(text.trim().lowercase()) }.ifEmpty { botCommands }
                else botCommands
            }
            GlassSurface(
                shape = RoundedCornerShape(18.dp),
                strong = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filteredCmds.forEach { cmd ->
                        Surface(
                            onClick = {
                                showBotCommands = false
                                text = ""
                                onDraftChange("")
                                onSendMessage(cmd, 0L)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = ext.accentSoft,
                            border = BorderStroke(0.7.dp, ext.accent.copy(alpha = 0.35f)),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = cmd,
                                color = ext.accent,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Persistent Toggleable ReplyKeyboard Dock (Telegram-style frosted glass bot keyboard)
        AnimatedVisibility(visible = showReplyKeyboard && replyKeyboardButtons.isNotEmpty() && !showStickers && !dialog.readOnly) {
            GlassSurface(
                shape = RoundedCornerShape(20.dp),
                strong = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    replyKeyboardButtons.chunked(2).forEach { rowBtns ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            rowBtns.forEach { btn ->
                                Surface(
                                    onClick = { onSendMessage(btn.text, 0L) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = ext.glassSurfaceElevated.copy(alpha = if (ext.isDark) 0.72f else 0.85f),
                                    border = BorderStroke(0.7.dp, ext.specularBorder),
                                    modifier = Modifier.weight(1f).heightIn(min = 44.dp).testTag("reply_kb_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                        Text(
                                            btn.text,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Unified Emoji / GIF / Sticker Picker
        AnimatedVisibility(visible = showStickers) {
            EmojiGifStickerPanel(
                chatId = dialog.id,
                api = api,
                stickerRecent = state.stickerRecent,
                stickerSets = state.stickerSets,
                activeStickerSet = state.activeStickerSet,
                onSelectStickerSet = onSelectStickerSet,
                onInsertEmoji = { em ->
                    text += em
                    onDraftChange(text)
                },
                onSendEmojiNow = { em ->
                    onSendMessage(em, 0L)
                    showStickers = false
                },
                onBackspace = {
                    if (text.isNotEmpty()) {
                        val lastCp = text.codePointBefore(text.length)
                        text = text.dropLast(Character.charCount(lastCp))
                        onDraftChange(text)
                    }
                },
                onSendSticker = { docId ->
                    onSendSticker(docId)
                    showStickers = false
                },
                onSendGif = { fromChat, msgId ->
                    onSendGif(fromChat, msgId)
                    showStickers = false
                },
                onPickMedia = {
                    showStickers = false
                    onPickPhoto()
                }
            )
        }

        // Floating Frosted Liquid Glass Composer Dock
        if (dialog.readOnly) {
            GlassSurface(
                shape = RoundedCornerShape(24.dp),
                strong = true,
                elevation = 8.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(strings.readOnlyHint, color = ext.subtleText, fontWeight = FontWeight.Medium)
                }
            }
        } else if (recordingState.isRecording) {
            GlassSurface(
                shape = RoundedCornerShape(28.dp),
                strong = true,
                elevation = 10.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.FiberManualRecord, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.recording} ${formatDuration(recordingState.elapsedSec)}", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onCancelVoice) { Text(strings.cancel, color = StatusDanger) }
                    IconButton(
                        onClick = onStopVoice,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(ext.accentGradient), contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.send, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        } else {
            GlassSurface(
                shape = RoundedCornerShape(28.dp),
                strong = true,
                elevation = 12.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Bot Slash Command Menu button (for bot chats)
                if (dialog.kind == "bot") {
                    IconButton(
                        onClick = { showBotCommands = !showBotCommands; showStickers = false; showTemplates = false },
                        modifier = Modifier.testTag("chat_bot_cmd_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (showBotCommands) ext.accent else ext.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "/",
                                color = if (showBotCommands) Color.White else ext.accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                // Single clean Attach menu button
                Box {
                    IconButton(
                        onClick = { showAttachMenu = true },
                        modifier = Modifier.testTag("chat_attach_btn")
                    ) {
                        Icon(Icons.Outlined.AddCircleOutline, contentDescription = "Biriktirish", tint = ext.subtleText)
                    }
                    DropdownMenu(expanded = showAttachMenu, onDismissRequest = { showAttachMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(strings.photo) },
                            leadingIcon = { Icon(Icons.Outlined.Photo, contentDescription = null) },
                            onClick = { showAttachMenu = false; onPickPhoto() }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.file) },
                            leadingIcon = { Icon(Icons.Outlined.InsertDriveFile, contentDescription = null) },
                            onClick = { showAttachMenu = false; onPickFile() }
                        )
                        DropdownMenuItem(
                            text = { Text("Tez javoblar") },
                            leadingIcon = { Icon(Icons.Outlined.Bolt, contentDescription = null) },
                            onClick = { showAttachMenu = false; showTemplates = true; showStickers = false }
                        )
                    }
                }

                // Clean rounded input pill
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        TextField(
                            value = text,
                            onValueChange = { text = it; onDraftChange(it) },
                            placeholder = { Text(strings.messageHint, color = ext.subtleText) },
                            maxLines = 5,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            modifier = Modifier.weight(1f).testTag("chat_message_input")
                        )
                        if (replyKeyboardButtons.isNotEmpty()) {
                            IconButton(
                                onClick = { showReplyKeyboard = !showReplyKeyboard; if (showReplyKeyboard) showStickers = false },
                                modifier = Modifier.testTag("chat_reply_kb_toggle")
                            ) {
                                Icon(
                                    Icons.Outlined.GridView,
                                    contentDescription = "Tugmalar",
                                    tint = if (showReplyKeyboard) ext.accent else ext.subtleText,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                showStickers = !showStickers
                                showTemplates = false
                                showBotCommands = false
                                if (showStickers) onLoadStickers()
                            },
                            modifier = Modifier.testTag("chat_stickers_btn")
                        ) {
                            Icon(
                                Icons.Outlined.EmojiEmotions,
                                contentDescription = "Emoji, GIF, Stiker",
                                tint = if (showStickers) ext.accent else ext.subtleText
                            )
                        }
                    }
                }

                Spacer(Modifier.width(4.dp))

                if (text.isBlank()) {
                    IconButton(
                        onClick = onStartVoice,
                        modifier = Modifier.size(48.dp).testTag("chat_mic_btn")
                    ) {
                        Icon(Icons.Outlined.Mic, contentDescription = strings.recording, tint = ext.subtleText)
                    }
                } else {
                    IconButton(
                        onClick = { showSchedulePicker = true },
                        modifier = Modifier.size(48.dp).testTag("chat_schedule_send_btn")
                    ) {
                        Icon(Icons.Outlined.ScheduleSend, contentDescription = strings.schedule, tint = ext.subtleText, modifier = Modifier.size(20.dp))
                    }
                    IconButton(
                        onClick = {
                            val toSend = text
                            text = ""
                            onSendMessage(toSend, 0L)
                        },
                        modifier = Modifier.size(48.dp).testTag("chat_send_btn")
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(ext.accentGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.send, tint = Color.White, modifier = Modifier.size(19.dp))
                        }
                    }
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
                        Text(
                            emoji,
                            fontSize = 24.sp,
                            modifier = Modifier.clickable { onReact(msg.id, emoji); selectedMsg = null }.padding(4.dp)
                        )
                    }
                }
            },
            text = {
                Column {
                    listOf(
                        Triple(strings.reply, Icons.Default.Reply) { onReply(msg) },
                        Triple(strings.copy, Icons.Default.ContentCopy) {
                            clipboard.setText(AnnotatedString(msg.text))
                            Toast.makeText(ctx, "Nusxalandi", Toast.LENGTH_SHORT).show()
                        },
                        Triple(strings.forward, Icons.Default.Forward) { forwardMsg = msg },
                        Triple(strings.saveToSaved, Icons.Default.Bookmark) { onSave(msg.id) },
                        Triple(if (msg.pinned) strings.unpin else strings.pin, Icons.Default.PushPin) { onPin(msg.id, !msg.pinned) },
                    ).forEach { (label, icon, act) ->
                        ListItem(
                            headlineContent = { Text(label) },
                            leadingContent = { Icon(icon, contentDescription = null) },
                            modifier = Modifier.clickable { act(); selectedMsg = null }
                        )
                    }
                    if (msg.out && msg.text.isNotBlank()) {
                        ListItem(
                            headlineContent = { Text(strings.edit) },
                            leadingContent = { Icon(Icons.Default.Edit, contentDescription = null) },
                            modifier = Modifier.clickable { onEdit(msg); selectedMsg = null }
                        )
                    }
                    ListItem(
                        headlineContent = { Text(strings.delete, color = StatusDanger) },
                        leadingContent = { Icon(Icons.Default.Delete, contentDescription = null, tint = StatusDanger) },
                        modifier = Modifier.clickable { onDelete(msg.id, msg.out); selectedMsg = null }
                    )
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
                    listOf("+10 daqiqa" to 600L, "+1 soat" to 3600L, "+3 soat" to 10800L, "+1 kun" to 86400L).forEach { (label, delta) ->
                        ListItem(
                            headlineContent = { Text(label) },
                            leadingContent = { Icon(Icons.Outlined.Schedule, contentDescription = null) },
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
                        Text(c.who.ifBlank { "Foydalanuvchi" }, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = UchqunTheme.colors.accent)
                        Text(c.text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                OutlinedTextField(value = input, onValueChange = { input = it }, placeholder = { Text(strings.messageHint) }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f))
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
