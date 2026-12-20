package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.ui.components.ReadTickIcon
import com.example.ui.components.UchqunAvatar
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun MainHomeScreen(
    state: MainUiState,
    strings: I18n.Strings,
    api: UchqunApiClient,
    playerState: PlayerState,
    onTabChange: (MainTab) -> Unit,
    onFolderChange: (ChatFolder) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenChat: (DialogItem) -> Unit,
    onRefresh: () -> Unit,
    onToggleArchiveView: () -> Unit,
    onToggleGhost: () -> Unit,
    onLockApp: () -> Unit,
    onOpenHiddenRequest: () -> Unit,
    onCloseHidden: () -> Unit,
    onToggleMute: (DialogItem) -> Unit,
    onToggleArchive: (DialogItem) -> Unit,
    onDeleteDialog: (DialogItem) -> Unit,
    onToggleHideChat: (String) -> Unit,
    onPickStory: () -> Unit,
    onOpenScreen: (AppScreen) -> Unit,
    onOpenMusicPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
) {
    val ext = UchqunTheme.colors
    var activeStoryGroup by remember { mutableStateOf<StoryGroup?>(null) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        Row(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            if (isWide) {
                NavigationRail(
                    containerColor = ext.glassSurfaceStrong,
                    modifier = Modifier.fillMaxHeight().width(80.dp)
                ) {
                    Spacer(Modifier.height(16.dp))
                    NavigationRailItem(
                        selected = state.tab == MainTab.CONTACTS,
                        onClick = { onTabChange(MainTab.CONTACTS) },
                        icon = { Icon(Icons.Outlined.People, contentDescription = strings.contacts) },
                        label = { Text(strings.contacts, maxLines = 1) }
                    )
                    NavigationRailItem(
                        selected = state.tab == MainTab.CHATS,
                        onClick = { onTabChange(MainTab.CHATS) },
                        icon = { Icon(Icons.Filled.ChatBubble, contentDescription = strings.chats) },
                        label = { Text(strings.chats, maxLines = 1) }
                    )
                    NavigationRailItem(
                        selected = state.tab == MainTab.SETTINGS,
                        onClick = { onTabChange(MainTab.SETTINGS) },
                        icon = { Icon(Icons.Outlined.Settings, contentDescription = strings.settings) },
                        label = { Text(strings.settings, maxLines = 1) }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                when (state.tab) {
                    MainTab.CHATS -> ChatsTabContent(
                        state = state,
                        strings = strings,
                        api = api,
                        playerState = playerState,
                        onFolderChange = onFolderChange,
                        onSearchChange = onSearchChange,
                        onOpenChat = onOpenChat,
                        onRefresh = onRefresh,
                        onToggleArchiveView = onToggleArchiveView,
                        onToggleGhost = onToggleGhost,
                        onLockApp = onLockApp,
                        onOpenHiddenRequest = onOpenHiddenRequest,
                        onCloseHidden = onCloseHidden,
                        onToggleMute = onToggleMute,
                        onToggleArchive = onToggleArchive,
                        onDeleteDialog = onDeleteDialog,
                        onToggleHideChat = onToggleHideChat,
                        onPickStory = onPickStory,
                        onOpenStoryGroup = { activeStoryGroup = it },
                        onOpenMusic = { onOpenScreen(AppScreen.Music) },
                        onOpenMusicPlayer = onOpenMusicPlayer,
                        onTogglePlayPause = onTogglePlayPause,
                        bottomPadding = if (isWide) 20.dp else 96.dp,
                    )
                    MainTab.CONTACTS -> ContactsTabContent(
                        state = state,
                        strings = strings,
                        api = api,
                        onOpenChat = onOpenChat,
                        onSearchChange = onSearchChange,
                        bottomPadding = if (isWide) 20.dp else 96.dp,
                    )
                    MainTab.SETTINGS -> SettingsHomeContent(
                        state = state,
                        strings = strings,
                        api = api,
                        onOpenScreen = onOpenScreen,
                        onToggleGhost = onToggleGhost,
                        onLockApp = onLockApp,
                        bottomPadding = if (isWide) 20.dp else 96.dp,
                    )
                }

                // Floating glass bottom navigation on compact/phone widths
                if (!isWide) {
                    FloatingGlassBottomBar(
                        activeTab = state.tab,
                        strings = strings,
                        unreadTotal = state.dialogs.sumOf { if (!it.archived && !it.muted) it.unread else 0 },
                        onSelect = onTabChange,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    )
                }
            }
        }
    }

    activeStoryGroup?.let { group ->
        StoryViewerDialog(
            group = group,
            api = api,
            strings = strings,
            onDismiss = { activeStoryGroup = null }
        )
    }
}

@Composable
private fun FloatingGlassBottomBar(
    activeTab: MainTab,
    strings: I18n.Strings,
    unreadTotal: Int,
    onSelect: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = UchqunTheme.colors
    Surface(
        modifier = modifier.widthIn(max = 420.dp).fillMaxWidth().height(66.dp),
        shape = RoundedCornerShape(32.dp),
        color = ext.glassSurfaceStrong,
        border = BorderStroke(1.dp, ext.glassBorder),
        shadowElevation = if (ext.isDark) 0.dp else 10.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val items = listOf(
                Triple(MainTab.CONTACTS, strings.contacts, Icons.Outlined.People to Icons.Filled.People),
                Triple(MainTab.CHATS, strings.chats, Icons.Outlined.ChatBubbleOutline to Icons.Filled.ChatBubble),
                Triple(MainTab.SETTINGS, strings.settings, Icons.Outlined.Settings to Icons.Filled.Settings),
            )
            items.forEach { (tab, label, icons) ->
                val selected = activeTab == tab
                val bg by animateColorAsState(if (selected) ext.accentSoft else Color.Transparent, label = "tabBg")
                val fg by animateColorAsState(if (selected) ext.accent else ext.subtleText, label = "tabFg")
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(bg)
                        .clickable { onSelect(tab) }
                        .testTag("nav_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box {
                            Icon(
                                imageVector = if (selected) icons.second else icons.first,
                                contentDescription = label,
                                tint = fg,
                                modifier = Modifier.size(22.dp)
                            )
                            if (tab == MainTab.CHATS && unreadTotal > 0) {
                                Surface(
                                    color = ext.accent,
                                    shape = CircleShape,
                                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 10.dp, y = (-4).dp)
                                ) {
                                    Text(
                                        text = if (unreadTotal > 99) "99+" else "$unreadTotal",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Text(label, fontSize = 10.sp, color = fg, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatsTabContent(
    state: MainUiState,
    strings: I18n.Strings,
    api: UchqunApiClient,
    playerState: PlayerState,
    onFolderChange: (ChatFolder) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenChat: (DialogItem) -> Unit,
    onRefresh: () -> Unit,
    onToggleArchiveView: () -> Unit,
    onToggleGhost: () -> Unit,
    onLockApp: () -> Unit,
    onOpenHiddenRequest: () -> Unit,
    onCloseHidden: () -> Unit,
    onToggleMute: (DialogItem) -> Unit,
    onToggleArchive: (DialogItem) -> Unit,
    onDeleteDialog: (DialogItem) -> Unit,
    onToggleHideChat: (String) -> Unit,
    onPickStory: () -> Unit,
    onOpenStoryGroup: (StoryGroup) -> Unit,
    onOpenMusic: () -> Unit,
    onOpenMusicPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
) {
    val ext = UchqunTheme.colors
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val filteredDialogs = remember(state.dialogs, state.archivedDialogs, state.folder, state.searchQuery, state.showArchived, state.showHidden, state.prefs.hiddenChatIds) {
        val base = when {
            state.showArchived -> state.archivedDialogs
            state.showHidden -> state.dialogs.filter { state.prefs.hiddenChatIds.contains(it.id) }
            else -> state.dialogs.filter { !it.archived && !state.prefs.hiddenChatIds.contains(it.id) }
        }
        val byFolder = when (state.folder) {
            ChatFolder.ALL -> base
            ChatFolder.UNREAD -> base.filter { it.unread > 0 }
            else -> base.filter { it.kind == state.folder.key }
        }
        val q = state.searchQuery.trim().lowercase()
        if (q.isEmpty()) byFolder else byFolder.filter {
            it.name.lowercase().contains(q) || it.last.lowercase().contains(q)
        }
    }

    val announcement = state.ads.firstOrNull { it.type == "ann" }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(ext.accent, Color(0xFF06B6D4)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = when {
                            state.showHidden -> strings.hiddenChats
                            state.showArchived -> strings.archived
                            else -> strings.appName
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (state.isOnline) (if (state.ghostMode) strings.ghostOn else strings.online) else strings.connecting,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.ghostMode) StatusGhost else if (state.isOnline) StatusOnline else StatusWarning
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenMusic, modifier = Modifier.testTag("header_music_btn")) {
                    Icon(Icons.Default.MusicNote, contentDescription = strings.music, tint = ext.accent)
                }
                IconButton(onClick = onToggleGhost, modifier = Modifier.testTag("header_ghost_btn")) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = strings.ghostOn,
                        tint = if (state.ghostMode) StatusGhost else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = if (state.showHidden) onCloseHidden else onOpenHiddenRequest,
                    modifier = Modifier.testTag("header_hidden_btn")
                ) {
                    Icon(
                        if (state.showHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = strings.hiddenChats,
                        tint = if (state.showHidden) ext.accent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (state.prefs.pinHash.isNotEmpty()) {
                    IconButton(onClick = onLockApp, modifier = Modifier.testTag("header_lock_btn")) {
                        Icon(Icons.Default.Lock, contentDescription = strings.appLock)
                    }
                }
            }
        }

        // Active Music Mini Bar
        AnimatedVisibility(visible = playerState.isActive && state.prefs.showMusicBar) {
            Surface(
                onClick = onOpenMusicPlayer,
                color = ext.accentSoft,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.GraphicEq, contentDescription = null, tint = ext.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(playerState.current?.title.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge)
                        Text(playerState.current?.artist.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                    }
                    IconButton(onClick = onTogglePlayPause) {
                        Icon(
                            if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null, tint = ext.accent
                        )
                    }
                }
            }
        }

        // Owner Announcement Banner
        if (announcement != null && !state.showArchived && !state.showHidden) {
            LaunchedEffect(announcement.id) { scope.launch { api.trackAdEvent(announcement.id, "v") } }
            Surface(
                onClick = {
                    if (announcement.url.isNotBlank()) {
                        scope.launch { api.trackAdEvent(announcement.id, "c") }
                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(announcement.url))) }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                color = ext.accentSoft,
                border = BorderStroke(1.dp, ext.accent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).testTag("announcement_strip")
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Campaign, contentDescription = null, tint = ext.accent, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        if (announcement.title.isNotBlank()) Text(announcement.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(announcement.text, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Search Bar
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ext.glassSurface,
            border = BorderStroke(1.dp, ext.glassBorder),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = strings.search, tint = ext.subtleText, modifier = Modifier.size(20.dp))
                TextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(strings.search, color = ext.subtleText) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier.weight(1f).testTag("chats_search_input")
                )
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = strings.close, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Main List
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(top = 4.dp, bottom = bottomPadding)
        ) {
            // Stories bar
            if (!state.showArchived && !state.showHidden && state.searchQuery.isBlank()) {
                item(key = "stories_row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "add_story") {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(64.dp).clickable { onPickStory() }.testTag("add_story_btn")
                            ) {
                                Box(
                                    modifier = Modifier.size(56.dp).clip(CircleShape)
                                        .background(ext.accentSoft)
                                        .border(1.5.dp, ext.accent, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = strings.addStory, tint = ext.accent)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(strings.addStory, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        items(state.stories, key = { "st_${it.id}" }) { group ->
                            val ring = if (group.unseen) Brush.linearGradient(listOf(ext.accent, Color(0xFF06B6D4), Color(0xFFE11D48)))
                            else Brush.linearGradient(listOf(ext.subtleText.copy(alpha = 0.4f), ext.subtleText.copy(alpha = 0.4f)))
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(64.dp).clickable { onOpenStoryGroup(group) }
                            ) {
                                Box(
                                    modifier = Modifier.size(60.dp).border(2.5.dp, ring, CircleShape).padding(3.dp)
                                ) {
                                    UchqunAvatar(
                                        name = group.name,
                                        photoUrl = api.photoUrl(group.id),
                                        size = 54.dp
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(group.name.substringBefore(" "), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                // Smart Folders Row
                item(key = "folders_row") {
                    val folders = listOf(
                        ChatFolder.ALL to strings.folderAll,
                        ChatFolder.PRIVATE to strings.folderPrivate,
                        ChatFolder.GROUPS to strings.folderGroups,
                        ChatFolder.CHANNELS to strings.folderChannels,
                        ChatFolder.BOTS to strings.folderBots,
                        ChatFolder.UNREAD to strings.folderUnread,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        folders.forEach { (f, title) ->
                            val selected = state.folder == f
                            FilterChip(
                                selected = selected,
                                onClick = { onFolderChange(f) },
                                label = { Text(title, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("folder_${f.key}")
                            )
                        }
                    }
                }

                // Archive toggle bar
                item(key = "archive_bar") {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onToggleArchiveView() }
                            .padding(horizontal = 16.dp, vertical = 10.dp).testTag("archive_toggle_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = ext.accentSoft, modifier = Modifier.size(40.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Archive, contentDescription = null, tint = ext.accent, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(strings.archived, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ext.subtleText)
                    }
                }
            } else if (state.showArchived || state.showHidden) {
                item(key = "back_from_special") {
                    TextButton(
                        onClick = { if (state.showHidden) onCloseHidden() else onToggleArchiveView() },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.back)
                    }
                }
            }

            // Refresh indicator
            if (state.dialogsLoading && filteredDialogs.isEmpty()) {
                item(key = "loading") {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (filteredDialogs.isEmpty() && state.globalResults.isEmpty()) {
                item(key = "empty") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Outlined.Forum, contentDescription = null, tint = ext.subtleText, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(10.dp))
                        Text(strings.noChats, color = ext.subtleText)
                        Spacer(Modifier.height(10.dp))
                        FilledTonalButton(onClick = onRefresh) {
                            Text(strings.retry)
                        }
                    }
                }
            } else {
                items(filteredDialogs, key = { "dlg_${it.id}" }) { dlg ->
                    DialogRowItem(
                        dialog = dlg,
                        api = api,
                        compact = state.prefs.compactMode,
                        isHidden = state.prefs.hiddenChatIds.contains(dlg.id),
                        strings = strings,
                        onClick = { onOpenChat(dlg) },
                        onToggleMute = { onToggleMute(dlg) },
                        onToggleArchive = { onToggleArchive(dlg) },
                        onToggleHide = { onToggleHideChat(dlg.id) },
                        onDelete = { onDeleteDialog(dlg) },
                    )
                }
            }

            // Global Search Results
            if (state.searchQuery.trim().length >= 2 && state.globalResults.isNotEmpty()) {
                item(key = "global_header") {
                    Text(
                        text = strings.globalSearch,
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.accent,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
                items(state.globalResults, key = { "glb_${it.id}" }) { dlg ->
                    DialogRowItem(
                        dialog = dlg.copy(last = if (dlg.username.isNotBlank()) "@${dlg.username}" else dlg.kind),
                        api = api,
                        compact = true,
                        isHidden = false,
                        strings = strings,
                        onClick = { onOpenChat(dlg) },
                        onToggleMute = {},
                        onToggleArchive = {},
                        onToggleHide = {},
                        onDelete = {},
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogRowItem(
    dialog: DialogItem,
    api: UchqunApiClient,
    compact: Boolean,
    isHidden: Boolean,
    strings: I18n.Strings,
    onClick: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleArchive: () -> Unit,
    onToggleHide: () -> Unit,
    onDelete: () -> Unit,
) {
    val ext = UchqunTheme.colors
    var menuOpen by remember { mutableStateOf(false) }
    val avatarSize = if (compact) 44.dp else 54.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = if (compact) 2.dp else 4.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (dialog.pinned) ext.accentSoft.copy(alpha = 0.45f) else Color.Transparent)
            .clickable { onClick() }
            .testTag("dialog_row_${dialog.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = if (compact) 7.dp else 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UchqunAvatar(
                name = dialog.name,
                photoUrl = api.photoUrl(dialog.id),
                size = avatarSize,
                isSaved = dialog.id == "me" || dialog.name == "Saqlangan xabarlar"
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dialog.name,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (dialog.muted) {
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null, tint = ext.subtleText, modifier = Modifier.size(14.dp))
                    }
                    if (dialog.pinned) {
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.PushPin, contentDescription = null, tint = ext.accent, modifier = Modifier.size(14.dp))
                    }
                }
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (dialog.thumb > 0) {
                        AsyncImage(
                            model = api.thumbUrl(dialog.id, dialog.thumb),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(18.dp).clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    if (dialog.out) {
                        ReadTickIcon(dialog.read, tint = if (dialog.read) ext.accent else ext.subtleText)
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        text = dialog.last,
                        color = ext.subtleText,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatTimeShort(dialog.date),
                    fontSize = 11.sp,
                    color = if (dialog.unread > 0) ext.accent else ext.subtleText,
                    fontWeight = if (dialog.unread > 0) FontWeight.Bold else FontWeight.Normal
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (dialog.unread > 0) {
                        Surface(
                            shape = CircleShape,
                            color = if (dialog.muted) ext.subtleText.copy(alpha = 0.55f) else ext.accent
                        ) {
                            Text(
                                text = if (dialog.unread > 999) "999+" else "${dialog.unread}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = ext.subtleText, modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(if (dialog.muted) strings.unmute else strings.mute) },
                            onClick = { menuOpen = false; onToggleMute() }
                        )
                        DropdownMenuItem(
                            text = { Text(if (dialog.archived) strings.unarchive else strings.archive) },
                            onClick = { menuOpen = false; onToggleArchive() }
                        )
                        DropdownMenuItem(
                            text = { Text(if (isHidden) strings.unhideChat else strings.hideChat) },
                            onClick = { menuOpen = false; onToggleHide() }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.delete, color = StatusDanger) },
                            onClick = { menuOpen = false; onDelete() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactsTabContent(
    state: MainUiState,
    strings: I18n.Strings,
    api: UchqunApiClient,
    onOpenChat: (DialogItem) -> Unit,
    onSearchChange: (String) -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
) {
    val ext = UchqunTheme.colors
    var filter by remember { mutableStateOf("") }
    val shown = remember(state.contacts, filter) {
        if (filter.isBlank()) state.contacts
        else state.contacts.filter { it.name.contains(filter, ignoreCase = true) }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = strings.contacts,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
        )
        OutlinedTextField(
            value = filter,
            onValueChange = { filter = it; onSearchChange(it) },
            placeholder = { Text(strings.search) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
        )
        LazyColumn(contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding)) {
            items(shown, key = { "c_${it.id}" }) { contact ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenChat(contact) }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UchqunAvatar(name = contact.name, photoUrl = api.photoUrl(contact.id), size = 46.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(contact.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                }
            }
            if (shown.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text(strings.nothingFound, color = ext.subtleText)
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryViewerDialog(
    group: StoryGroup,
    api: UchqunApiClient,
    strings: I18n.Strings,
    onDismiss: () -> Unit,
) {
    var index by remember { mutableStateOf(0) }
    val story = group.stories.getOrNull(index)
    val scope = rememberCoroutineScope()
    var viewsInfo by remember { mutableStateOf<List<StoryViewer>>(emptyList()) }
    var showViews by remember { mutableStateOf(false) }

    LaunchedEffect(story?.id) {
        if (story != null) {
            api.markStoryRead(group.id, story.id)
            if (group.self) {
                runCatching { api.getStoryViews(story.id) }.onSuccess { (_, _, list) -> viewsInfo = list }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            if (story != null) {
                AsyncImage(
                    model = api.storyUrl(group.id, story.id),
                    contentDescription = story.caption,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            // Progress bars & header
            Column(modifier = Modifier.fillMaxWidth().safeDrawingPadding().padding(16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    group.stories.forEachIndexed { i, _ ->
                        Box(
                            modifier = Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(2.dp))
                                .background(if (i <= index) Color.White else Color.White.copy(alpha = 0.3f))
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UchqunAvatar(name = group.name, photoUrl = api.photoUrl(group.id), size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(group.name, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = strings.close, tint = Color.White)
                    }
                }
            }
            // Tap left / right navigation
            Row(modifier = Modifier.fillMaxSize().padding(top = 90.dp, bottom = 90.dp)) {
                Box(modifier = Modifier.weight(1f).fillMaxHeight().clickable {
                    if (index > 0) index--
                })
                Box(modifier = Modifier.weight(1f).fillMaxHeight().clickable {
                    if (index < group.stories.lastIndex) index++ else onDismiss()
                })
            }
            // Bottom caption & views
            Column(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().safeDrawingPadding().padding(20.dp)
            ) {
                if (!story?.caption.isNullOrBlank()) {
                    Text(story?.caption.orEmpty(), color = Color.White, style = MaterialTheme.typography.bodyLarge)
                }
                if (group.self) {
                    TextButton(onClick = { showViews = !showViews }) {
                        Icon(Icons.Default.Visibility, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("${viewsInfo.size} ${strings.views}", color = Color.White)
                    }
                    AnimatedVisibility(visible = showViews) {
                        GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp)) {
                            viewsInfo.forEach { v ->
                                Text("${v.name} ${if (v.like) "❤️" else ""}", modifier = Modifier.padding(10.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
