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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.MainUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingStatusPill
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
    autoReplyConfig: AutoReplyConfig,
    autoReplyLogsCount: Int,
    templatesCount: Int,
    notesCount: Int,
    crmMap: Map<String, ChatCrmInfo>,
    onTabChange: (MainTab) -> Unit,
    onFolderChange: (ChatFolder) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenChat: (DialogItem) -> Unit,
    onRefresh: () -> Unit,
    onToggleArchiveView: () -> Unit,
    onToggleGhost: () -> Unit,
    onToggleAutoReplyQuick: () -> Unit,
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
                        autoReplyEnabled = autoReplyConfig.enabled,
                        crmMap = crmMap,
                        onFolderChange = onFolderChange,
                        onSearchChange = onSearchChange,
                        onOpenChat = onOpenChat,
                        onRefresh = onRefresh,
                        onToggleArchiveView = onToggleArchiveView,
                        onToggleGhost = onToggleGhost,
                        onToggleAutoReplyQuick = onToggleAutoReplyQuick,
                        onOpenAutoReply = { onOpenScreen(AppScreen.AutoReply) },
                        onOpenTools = { onOpenScreen(AppScreen.SmartTools) },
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
                        bottomPadding = if (isWide) 24.dp else 102.dp,
                    )
                    MainTab.CONTACTS -> ContactsTabContent(
                        state = state,
                        strings = strings,
                        api = api,
                        onOpenChat = onOpenChat,
                        onSearchChange = onSearchChange,
                        bottomPadding = if (isWide) 24.dp else 102.dp,
                    )
                    MainTab.SETTINGS -> SettingsHomeContent(
                        state = state,
                        strings = strings,
                        api = api,
                        autoReplyEnabled = autoReplyConfig.enabled,
                        autoReplyLogsCount = autoReplyLogsCount,
                        templatesCount = templatesCount,
                        notesCount = notesCount,
                        onOpenScreen = onOpenScreen,
                        onToggleGhost = onToggleGhost,
                        onLockApp = onLockApp,
                        bottomPadding = if (isWide) 24.dp else 102.dp,
                    )
                }

                // Floating Luminous Obsidian Dock
                if (!isWide) {
                    FloatingLuminousDock(
                        activeTab = state.tab,
                        strings = strings,
                        unreadTotal = state.dialogs.sumOf { if (!it.archived && !it.muted) it.unread else 0 },
                        onSelect = onTabChange,
                        onOpenHub = { onOpenScreen(AppScreen.SmartTools) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    )
                }
            }
        }
    }

    activeStoryGroup?.let { group ->
        StoryViewerDialog(group = group, api = api, strings = strings, onDismiss = { activeStoryGroup = null })
    }
}

@Composable
private fun FloatingLuminousDock(
    activeTab: MainTab,
    strings: I18n.Strings,
    unreadTotal: Int,
    onSelect: (MainTab) -> Unit,
    onOpenHub: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = UchqunTheme.colors
    Surface(
        modifier = modifier
            .widthIn(max = 440.dp)
            .fillMaxWidth()
            .height(68.dp)
            .shadow(20.dp, RoundedCornerShape(34.dp), ambientColor = ext.cardGlow, spotColor = ext.cardGlow),
        shape = RoundedCornerShape(34.dp),
        color = ext.glassSurfaceStrong,
        border = BorderStroke(1.dp, ext.specularBorder),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            DockItem(
                selected = activeTab == MainTab.CONTACTS,
                icon = if (activeTab == MainTab.CONTACTS) Icons.Filled.People else Icons.Outlined.People,
                label = strings.contacts,
                onClick = { onSelect(MainTab.CONTACTS) },
                modifier = Modifier.weight(1f).testTag("nav_tab_contacts")
            )
            DockItem(
                selected = activeTab == MainTab.CHATS,
                icon = if (activeTab == MainTab.CHATS) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                label = strings.chats,
                badge = unreadTotal,
                onClick = { onSelect(MainTab.CHATS) },
                modifier = Modifier.weight(1f).testTag("nav_tab_chats")
            )
            // Center glowing Super-Hub Orb
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .shadow(12.dp, CircleShape, ambientColor = ext.accent, spotColor = ext.accentSecondary)
                    .clip(CircleShape)
                    .background(ext.accentGradient)
                    .clickable { onOpenHub() }
                    .testTag("nav_hub_orb"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = "Super Hub", tint = Color.White, modifier = Modifier.size(26.dp))
            }
            DockItem(
                selected = activeTab == MainTab.SETTINGS,
                icon = if (activeTab == MainTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                label = strings.settings,
                onClick = { onSelect(MainTab.SETTINGS) },
                modifier = Modifier.weight(1f).testTag("nav_tab_settings")
            )
        }
    }
}

@Composable
private fun DockItem(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    badge: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = UchqunTheme.colors
    val bg by animateColorAsState(if (selected) ext.accentSoft else Color.Transparent, label = "dockBg")
    val fg by animateColorAsState(if (selected) ext.accent else ext.subtleText, label = "dockFg")
    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(bg)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box {
                Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(22.dp))
                if (badge > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 12.dp, y = (-5).dp)
                            .clip(CircleShape)
                            .background(ext.accentGradient)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(if (badge > 99) "99+" else "$badge", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            Text(label, fontSize = 10.sp, color = fg, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium, maxLines = 1)
        }
    }
}

@Composable
private fun ChatsTabContent(
    state: MainUiState,
    strings: I18n.Strings,
    api: UchqunApiClient,
    playerState: PlayerState,
    autoReplyEnabled: Boolean,
    crmMap: Map<String, ChatCrmInfo>,
    onFolderChange: (ChatFolder) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenChat: (DialogItem) -> Unit,
    onRefresh: () -> Unit,
    onToggleArchiveView: () -> Unit,
    onToggleGhost: () -> Unit,
    onToggleAutoReplyQuick: () -> Unit,
    onOpenAutoReply: () -> Unit,
    onOpenTools: () -> Unit,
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
    bottomPadding: Dp,
) {
    val ext = UchqunTheme.colors
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val visibleBase = remember(state.dialogs, state.archivedDialogs, state.showArchived, state.showHidden, state.prefs.hiddenChatIds) {
        when {
            state.showArchived -> state.archivedDialogs
            state.showHidden -> state.dialogs.filter { state.prefs.hiddenChatIds.contains(it.id) }
            else -> state.dialogs.filter { !it.archived && !state.prefs.hiddenChatIds.contains(it.id) }
        }
    }
    val pinnedCards = remember(visibleBase, state.showArchived, state.showHidden, state.searchQuery) {
        if (!state.showArchived && !state.showHidden && state.searchQuery.isBlank()) visibleBase.filter { it.pinned }.take(8) else emptyList()
    }
    val filteredDialogs = remember(visibleBase, state.folder, state.searchQuery, crmMap) {
        val byFolder = when (state.folder) {
            ChatFolder.ALL -> visibleBase
            ChatFolder.UNREAD -> visibleBase.filter { it.unread > 0 }
            ChatFolder.CRM -> visibleBase.filter { crmMap.containsKey(it.id) }
            else -> visibleBase.filter { it.kind == state.folder.key }
        }
        val q = state.searchQuery.trim().lowercase()
        if (q.isEmpty()) byFolder else byFolder.filter {
            it.name.lowercase().contains(q) || it.last.lowercase().contains(q) ||
                (crmMap[it.id]?.note?.lowercase()?.contains(q) == true)
        }
    }

    val announcement = state.ads.firstOrNull { it.type == "ann" }

    Column(modifier = Modifier.fillMaxSize()) {
        // Futuristic Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .shadow(10.dp, RoundedCornerShape(14.dp), ambientColor = ext.accent, spotColor = ext.accentSecondary)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ext.accentGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(11.dp))
                Column {
                    Text(
                        text = when {
                            state.showHidden -> strings.hiddenChats
                            state.showArchived -> strings.archived
                            else -> strings.appName
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (state.isOnline) {
                            if (state.ghostMode) strings.ghostOn else "${state.dialogs.size} chat • ${strings.online}"
                        } else strings.connecting,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.ghostMode) StatusGhost else if (state.isOnline) StatusOnline else StatusWarning,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenMusic, modifier = Modifier.testTag("header_music_btn")) {
                    Icon(Icons.Default.MusicNote, contentDescription = strings.music, tint = ext.accent)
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

        // Interactive Glowing Status Strip (Ghost + Auto-Reply + Super Tools)
        if (!state.showArchived && !state.showHidden) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlowingStatusPill(
                    label = if (autoReplyEnabled) "Avtojavob ON" else "Avtojavob",
                    icon = Icons.Default.SmartToy,
                    color = StatusAutoReply,
                    active = autoReplyEnabled,
                    onClick = onToggleAutoReplyQuick,
                    modifier = Modifier.testTag("pill_autoreply_quick")
                )
                GlowingStatusPill(
                    label = if (state.ghostMode) "Sharpa ON" else "Sharpa",
                    icon = Icons.Rounded.AutoAwesome,
                    color = StatusGhost,
                    active = state.ghostMode,
                    onClick = onToggleGhost,
                    modifier = Modifier.testTag("header_ghost_btn")
                )
                GlowingStatusPill(
                    label = "Qoidalar",
                    icon = Icons.Default.Tune,
                    color = ext.accent,
                    active = false,
                    onClick = onOpenAutoReply,
                    modifier = Modifier.testTag("pill_autoreply_rules")
                )
                GlowingStatusPill(
                    label = "Asboblar",
                    icon = Icons.Default.AutoFixHigh,
                    color = StatusPremium,
                    active = false,
                    onClick = onOpenTools,
                    modifier = Modifier.testTag("pill_tools")
                )
            }
        }

        // Active Music Mini Bar
        AnimatedVisibility(visible = playerState.isActive && state.prefs.showMusicBar) {
            GlassCard(
                cornerRadius = 18.dp,
                glow = true,
                onClick = onOpenMusicPlayer,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(34.dp).clip(CircleShape).background(ext.accentGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(playerState.current?.title.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(playerState.current?.artist.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                    }
                    IconButton(onClick = onTogglePlayPause) {
                        Icon(if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null, tint = ext.accent)
                    }
                }
            }
        }

        // Owner Announcement Banner
        if (announcement != null && !state.showArchived && !state.showHidden) {
            LaunchedEffect(announcement.id) { scope.launch { api.trackAdEvent(announcement.id, "v") } }
            GlassCard(
                cornerRadius = 18.dp,
                borderBrush = ext.accentGradient,
                onClick = {
                    if (announcement.url.isNotBlank()) {
                        scope.launch { api.trackAdEvent(announcement.id, "c") }
                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(announcement.url))) }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp).testTag("announcement_strip")
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Campaign, contentDescription = null, tint = ext.accent, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        if (announcement.title.isNotBlank()) Text(announcement.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(announcement.text, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Glass Search Capsule
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ext.glassSurfaceElevated,
            border = BorderStroke(1.dp, ext.specularBorder),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 7.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 14.dp)) {
                Icon(Icons.Default.Search, contentDescription = strings.search, tint = ext.accent, modifier = Modifier.size(20.dp))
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

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(top = 2.dp, bottom = bottomPadding)
        ) {
            if (!state.showArchived && !state.showHidden && state.searchQuery.isBlank()) {
                // Stories row with luminous neon rings
                item(key = "stories_row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "add_story") {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(66.dp).clickable { onPickStory() }.testTag("add_story_btn")
                            ) {
                                Box(
                                    modifier = Modifier.size(58.dp).clip(CircleShape)
                                        .background(ext.accentSoft)
                                        .border(1.8.dp, ext.accentGradient, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = strings.addStory, tint = ext.accent)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(strings.addStory, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        items(state.stories, key = { "st_${it.id}" }) { group ->
                            val ring = if (group.unseen) Brush.sweepGradient(listOf(ext.accent, ext.accentSecondary, Color(0xFFEC4899), ext.accent))
                            else Brush.linearGradient(listOf(ext.subtleText.copy(alpha = 0.35f), ext.subtleText.copy(alpha = 0.35f)))
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(66.dp).clickable { onOpenStoryGroup(group) }
                            ) {
                                UchqunAvatar(
                                    name = group.name,
                                    photoUrl = api.photoUrl(group.id),
                                    size = 60.dp,
                                    ringBrush = ring
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(group.name.substringBefore(" "), fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                // Pinned Chats Glass Card Strip
                if (pinnedCards.isNotEmpty()) {
                    item(key = "pinned_strip") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(pinnedCards, key = { "pin_${it.id}" }) { dlg ->
                                GlassCard(
                                    cornerRadius = 20.dp,
                                    glow = dlg.unread > 0,
                                    onClick = { onOpenChat(dlg) },
                                    modifier = Modifier.width(128.dp)
                                ) {
                                    Column(modifier = Modifier.padding(11.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                            UchqunAvatar(
                                                name = dlg.name,
                                                photoUrl = api.photoUrl(dlg.id),
                                                size = 38.dp,
                                                isSaved = dlg.id == "me" || dlg.name == "Saqlangan xabarlar"
                                            )
                                            if (dlg.unread > 0) {
                                                Box(
                                                    modifier = Modifier.clip(CircleShape).background(ext.accentGradient).padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("${dlg.unread}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                                }
                                            } else {
                                                Icon(Icons.Default.PushPin, contentDescription = null, tint = ext.accent, modifier = Modifier.size(13.dp))
                                            }
                                        }
                                        Spacer(Modifier.height(7.dp))
                                        Text(dlg.name, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(dlg.last, color = ext.subtleText, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                // Smart Folder Pills
                item(key = "folders_row") {
                    val folders = listOf(
                        ChatFolder.ALL to strings.folderAll,
                        ChatFolder.PRIVATE to strings.folderPrivate,
                        ChatFolder.GROUPS to strings.folderGroups,
                        ChatFolder.CHANNELS to strings.folderChannels,
                        ChatFolder.BOTS to strings.folderBots,
                        ChatFolder.UNREAD to strings.folderUnread,
                        ChatFolder.CRM to "CRM",
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        folders.forEach { (f, title) ->
                            val selected = state.folder == f
                            Surface(
                                onClick = { onFolderChange(f) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) Color.Transparent else ext.glassSurface,
                                border = BorderStroke(1.dp, if (selected) Color.Transparent else ext.glassBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .then(if (selected) Modifier.background(ext.accentGradient) else Modifier)
                                    .testTag("folder_${f.key}")
                            ) {
                                Text(
                                    text = title,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Archive card bar
                item(key = "archive_bar") {
                    GlassCard(
                        cornerRadius = 18.dp,
                        onClick = onToggleArchiveView,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp).testTag("archive_toggle_row")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(ext.accentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Archive, contentDescription = null, tint = ext.accent, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(strings.archived, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ext.subtleText)
                        }
                    }
                }
            } else if (state.showArchived || state.showHidden) {
                item(key = "back_special") {
                    TextButton(
                        onClick = { if (state.showHidden) onCloseHidden() else onToggleArchiveView() },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.back)
                    }
                }
            }

            if (state.dialogsLoading && filteredDialogs.isEmpty()) {
                item(key = "loading") {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (filteredDialogs.isEmpty() && state.globalResults.isEmpty()) {
                item(key = "empty") {
                    GlassCard(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Outlined.Forum, contentDescription = null, tint = ext.accent, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(strings.noChats, color = ext.subtleText, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(12.dp))
                            FilledTonalButton(onClick = onRefresh) { Text(strings.retry) }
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
                        crmInfo = crmMap[dlg.id],
                        strings = strings,
                        onClick = { onOpenChat(dlg) },
                        onToggleMute = { onToggleMute(dlg) },
                        onToggleArchive = { onToggleArchive(dlg) },
                        onToggleHide = { onToggleHideChat(dlg.id) },
                        onDelete = { onDeleteDialog(dlg) },
                    )
                }
            }

            if (state.searchQuery.trim().length >= 2 && state.globalResults.isNotEmpty()) {
                item(key = "global_header") {
                    Text(
                        text = strings.globalSearch,
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.accent,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
                items(state.globalResults, key = { "glb_${it.id}" }) { dlg ->
                    DialogRowItem(
                        dialog = dlg.copy(last = if (dlg.username.isNotBlank()) "@${dlg.username}" else dlg.kind),
                        api = api, compact = true, isHidden = false, crmInfo = crmMap[dlg.id], strings = strings,
                        onClick = { onOpenChat(dlg) },
                        onToggleMute = {}, onToggleArchive = {}, onToggleHide = {}, onDelete = {},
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
    crmInfo: ChatCrmInfo?,
    strings: I18n.Strings,
    onClick: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleArchive: () -> Unit,
    onToggleHide: () -> Unit,
    onDelete: () -> Unit,
) {
    val ext = UchqunTheme.colors
    var menuOpen by remember { mutableStateOf(false) }
    val avatarSize = if (compact) 46.dp else 56.dp
    val (badgeColor, badgeIcon) = when (dialog.kind) {
        "channel" -> Color(0xFF8B5CF6) to Icons.Default.Campaign
        "group" -> Color(0xFF0EA5E9) to Icons.Default.Groups
        "bot" -> Color(0xFF10B981) to Icons.Default.SmartToy
        else -> null to null
    }

    GlassCard(
        cornerRadius = 20.dp,
        strong = dialog.unread > 0,
        glow = dialog.unread > 0 && !dialog.muted,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = if (compact) 2.5.dp else 4.dp)
            .testTag("dialog_row_${dialog.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 11.dp, end = 4.dp, top = if (compact) 8.dp else 10.dp, bottom = if (compact) 8.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UchqunAvatar(
                name = dialog.name,
                photoUrl = api.photoUrl(dialog.id),
                size = avatarSize,
                badgeColor = badgeColor,
                badgeIcon = badgeIcon,
                isSaved = dialog.id == "me" || dialog.name == "Saqlangan xabarlar"
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dialog.name,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (dialog.muted) {
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null, tint = ext.subtleText, modifier = Modifier.size(13.dp))
                    }
                    if (dialog.pinned) {
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.PushPin, contentDescription = null, tint = ext.accent, modifier = Modifier.size(13.dp))
                    }
                    val crmTag = crmInfo?.let { CrmTag.fromKey(it.tagKey) }
                    if (crmTag != null) {
                        val tagColor = Color(crmTag.colorHex)
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = tagColor.copy(alpha = 0.18f),
                            border = BorderStroke(0.8.dp, tagColor.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = crmTag.label,
                                color = tagColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (dialog.thumb > 0) {
                        AsyncImage(
                            model = api.thumbUrl(dialog.id, dialog.thumb),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(19.dp).clip(RoundedCornerShape(5.dp))
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    if (dialog.out) {
                        ReadTickIcon(dialog.read, tint = if (dialog.read) ext.accent else ext.subtleText)
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        text = dialog.last,
                        color = if (dialog.unread > 0) MaterialTheme.colorScheme.onSurface else ext.subtleText,
                        fontWeight = if (dialog.unread > 0) FontWeight.Medium else FontWeight.Normal,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatTimeShort(dialog.date),
                    fontSize = 11.sp,
                    color = if (dialog.unread > 0) ext.accent else ext.subtleText,
                    fontWeight = if (dialog.unread > 0) FontWeight.ExtraBold else FontWeight.Normal
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (dialog.unread > 0) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (dialog.muted) Brush.linearGradient(listOf(ext.subtleText.copy(alpha = 0.5f), ext.subtleText.copy(alpha = 0.5f)))
                                    else ext.accentGradient
                                )
                                .padding(horizontal = 8.dp, vertical = 2.5.dp)
                        ) {
                            Text(
                                text = if (dialog.unread > 999) "999+" else "${dialog.unread}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = ext.subtleText, modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text(if (dialog.muted) strings.unmute else strings.mute) }, onClick = { menuOpen = false; onToggleMute() })
                        DropdownMenuItem(text = { Text(if (dialog.archived) strings.unarchive else strings.archive) }, onClick = { menuOpen = false; onToggleArchive() })
                        DropdownMenuItem(text = { Text(if (isHidden) strings.unhideChat else strings.hideChat) }, onClick = { menuOpen = false; onToggleHide() })
                        DropdownMenuItem(text = { Text(strings.delete, color = StatusDanger) }, onClick = { menuOpen = false; onDelete() })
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
    bottomPadding: Dp,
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
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ext.accent) },
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
        )
        LazyColumn(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp).let { PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = bottomPadding) }, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(shown, key = { "c_${it.id}" }) { contact ->
                GlassCard(cornerRadius = 18.dp, onClick = { onOpenChat(contact) }) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        UchqunAvatar(name = contact.name, photoUrl = api.photoUrl(contact.id), size = 46.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(contact.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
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

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            if (story != null) {
                AsyncImage(
                    model = api.storyUrl(group.id, story.id),
                    contentDescription = story.caption,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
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
            Row(modifier = Modifier.fillMaxSize().padding(top = 90.dp, bottom = 90.dp)) {
                Box(modifier = Modifier.weight(1f).fillMaxHeight().clickable { if (index > 0) index-- })
                Box(modifier = Modifier.weight(1f).fillMaxHeight().clickable { if (index < group.stories.lastIndex) index++ else onDismiss() })
            }
            Column(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().safeDrawingPadding().padding(20.dp)) {
                if (!story?.caption.isNullOrBlank()) Text(story?.caption.orEmpty(), color = Color.White, style = MaterialTheme.typography.bodyLarge)
                if (group.self) {
                    TextButton(onClick = { showViews = !showViews }) {
                        Icon(Icons.Default.Visibility, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("${viewsInfo.size} ${strings.views}", color = Color.White)
                    }
                    AnimatedVisibility(visible = showViews) {
                        GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp)) {
                            viewsInfo.forEach { v -> Text("${v.name} ${if (v.like) "❤️" else ""}", modifier = Modifier.padding(10.dp)) }
                        }
                    }
                }
            }
        }
    }
}
