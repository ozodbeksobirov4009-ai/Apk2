package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import com.example.ui.components.GlassSurface
import com.example.ui.components.ReadTickIcon
import com.example.ui.components.UchqunAvatar
import com.example.ui.components.UchqunMotion
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.*
import androidx.compose.ui.graphics.graphicsLayer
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
    onOpenSavedMessages: () -> Unit = {},
    onToggleSetting: (String, Boolean) -> Unit = { _, _ -> },
    onLangChange: (String) -> Unit = {},
    onClearCache: () -> Unit = {},
    onLogout: () -> Unit = {},
    onRefreshContacts: () -> Unit = {},
    onShowToast: (String) -> Unit = {},
) {
    var activeStoryGroup by remember { mutableStateOf<StoryGroup?>(null) }
    val unreadTotal = remember(state.dialogs) {
        state.dialogs.sumOf { if (!it.archived && !it.muted) it.unread else 0 }
    }

    val ext = UchqunTheme.colors
    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(Color.Transparent)) {
        val isWide = maxWidth >= 700.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(start = 10.dp, top = 12.dp, bottom = 12.dp)
                ) {
                    GlassSurface(
                        shape = RoundedCornerShape(26.dp),
                        strong = true,
                        modifier = Modifier.fillMaxHeight().width(80.dp)
                    ) {
                        NavigationRail(
                            containerColor = Color.Transparent,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Spacer(Modifier.height(16.dp))
                            NavigationRailItem(
                                selected = state.tab == MainTab.CONTACTS,
                                onClick = { onTabChange(MainTab.CONTACTS) },
                                icon = {
                                    Icon(
                                        if (state.tab == MainTab.CONTACTS) Icons.Filled.People else Icons.Outlined.People,
                                        contentDescription = strings.contacts
                                    )
                                },
                                label = { Text(strings.contacts, maxLines = 1) }
                            )
                            NavigationRailItem(
                                selected = state.tab == MainTab.CHATS,
                                onClick = { onTabChange(MainTab.CHATS) },
                                icon = {
                                    BadgedBox(badge = {
                                        if (unreadTotal > 0) Badge(containerColor = ext.accent) { Text(if (unreadTotal > 99) "99+" else "$unreadTotal", color = Color.White) }
                                    }) {
                                        Icon(
                                            if (state.tab == MainTab.CHATS) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                                            contentDescription = strings.chats
                                        )
                                    }
                                },
                                label = { Text(strings.chats, maxLines = 1) }
                            )
                            NavigationRailItem(
                                selected = state.tab == MainTab.SETTINGS,
                                onClick = { onTabChange(MainTab.SETTINGS) },
                                icon = {
                                    Icon(
                                        if (state.tab == MainTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                                        contentDescription = strings.settings
                                    )
                                },
                                label = { Text(strings.settings, maxLines = 1) }
                            )
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    HomeTabBody(
                        state = state,
                        strings = strings,
                        api = api,
                        playerState = playerState,
                        autoReplyConfig = autoReplyConfig,
                        autoReplyLogsCount = autoReplyLogsCount,
                        templatesCount = templatesCount,
                        onFolderChange = onFolderChange,
                        onSearchChange = onSearchChange,
                        onOpenChat = onOpenChat,
                        onRefresh = onRefresh,
                        onToggleArchiveView = onToggleArchiveView,
                        onToggleGhost = onToggleGhost,
                        onToggleAutoReplyQuick = onToggleAutoReplyQuick,
                        onLockApp = onLockApp,
                        onOpenHiddenRequest = onOpenHiddenRequest,
                        onCloseHidden = onCloseHidden,
                        onToggleMute = onToggleMute,
                        onToggleArchive = onToggleArchive,
                        onDeleteDialog = onDeleteDialog,
                        onToggleHideChat = onToggleHideChat,
                        onPickStory = onPickStory,
                        onOpenStoryGroup = { activeStoryGroup = it },
                        onOpenScreen = onOpenScreen,
                        onOpenMusicPlayer = onOpenMusicPlayer,
                        onTogglePlayPause = onTogglePlayPause,
                        onOpenSavedMessages = onOpenSavedMessages,
                        onToggleSetting = onToggleSetting,
                        onLangChange = onLangChange,
                        onClearCache = onClearCache,
                        onLogout = onLogout,
                        onRefreshContacts = onRefreshContacts,
                        onShowToast = onShowToast,
                    )
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.fillMaxSize()) {
                    HomeTabBody(
                        state = state,
                        strings = strings,
                        api = api,
                        playerState = playerState,
                        autoReplyConfig = autoReplyConfig,
                        autoReplyLogsCount = autoReplyLogsCount,
                        templatesCount = templatesCount,
                        onFolderChange = onFolderChange,
                        onSearchChange = onSearchChange,
                        onOpenChat = onOpenChat,
                        onRefresh = onRefresh,
                        onToggleArchiveView = onToggleArchiveView,
                        onToggleGhost = onToggleGhost,
                        onToggleAutoReplyQuick = onToggleAutoReplyQuick,
                        onLockApp = onLockApp,
                        onOpenHiddenRequest = onOpenHiddenRequest,
                        onCloseHidden = onCloseHidden,
                        onToggleMute = onToggleMute,
                        onToggleArchive = onToggleArchive,
                        onDeleteDialog = onDeleteDialog,
                        onToggleHideChat = onToggleHideChat,
                        onPickStory = onPickStory,
                        onOpenStoryGroup = { activeStoryGroup = it },
                        onOpenScreen = onOpenScreen,
                        onOpenMusicPlayer = onOpenMusicPlayer,
                        onTogglePlayPause = onTogglePlayPause,
                        onOpenSavedMessages = onOpenSavedMessages,
                        onToggleSetting = onToggleSetting,
                        onLangChange = onLangChange,
                        onClearCache = onClearCache,
                        onLogout = onLogout,
                        onRefreshContacts = onRefreshContacts,
                        onShowToast = onShowToast,
                    )
                }

                // Floating Liquid Glass Bottom Navigation Capsule
                LiquidGlassBottomBar(
                    currentTab = state.tab,
                    unreadTotal = unreadTotal,
                    strings = strings,
                    onTabChange = onTabChange,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
        }
    }

    activeStoryGroup?.let { group ->
        StoryViewerDialog(group = group, api = api, strings = strings, onDismiss = { activeStoryGroup = null })
    }
}

@Composable
private fun LiquidGlassBottomBar(
    currentTab: MainTab,
    unreadTotal: Int,
    strings: I18n.Strings,
    onTabChange: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = UchqunTheme.colors
    val tabs = listOf(
        Triple(MainTab.CONTACTS, strings.contacts, "nav_tab_contacts"),
        Triple(MainTab.CHATS, strings.chats, "nav_tab_chats"),
        Triple(MainTab.SETTINGS, strings.settings, "nav_tab_settings"),
    )
    GlassSurface(
        shape = RoundedCornerShape(32.dp),
        strong = true,
        elevation = 16.dp,
        borderWidth = 1.dp,
        modifier = modifier.widthIn(max = 420.dp).fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEach { (tab, label, tag) ->
                val selected = currentTab == tab
                val bg by animateColorAsState(
                    if (selected) ext.accent.copy(alpha = if (ext.isDark) 0.28f else 0.16f) else Color.Transparent,
                    animationSpec = UchqunMotion.colorSpec,
                    label = "tabBg"
                )
                val fg by animateColorAsState(
                    if (selected) ext.accent else ext.subtleText,
                    animationSpec = UchqunMotion.colorSpec,
                    label = "tabFg"
                )
                val scale by animateFloatAsState(
                    if (selected) 1.04f else 1f,
                    animationSpec = UchqunMotion.bouncySpring,
                    label = "tabScale"
                )
                val icon = when (tab) {
                    MainTab.CONTACTS -> if (selected) Icons.Filled.People else Icons.Outlined.People
                    MainTab.CHATS -> if (selected) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline
                    MainTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .clip(RoundedCornerShape(26.dp))
                        .background(bg)
                        .then(
                            if (selected) Modifier.border(
                                0.8.dp,
                                ext.accent.copy(alpha = 0.42f),
                                RoundedCornerShape(26.dp)
                            ) else Modifier
                        )
                        .clickable { onTabChange(tab) }
                        .padding(vertical = 7.dp)
                        .testTag(tag),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        BadgedBox(badge = {
                            if (tab == MainTab.CHATS && unreadTotal > 0) {
                                Badge(containerColor = ext.accent) {
                                    Text(
                                        if (unreadTotal > 99) "99+" else "$unreadTotal",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }) {
                            Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = label,
                            color = fg,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTabBody(
    state: MainUiState,
    strings: I18n.Strings,
    api: UchqunApiClient,
    playerState: PlayerState,
    autoReplyConfig: AutoReplyConfig,
    autoReplyLogsCount: Int,
    templatesCount: Int,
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
    onOpenStoryGroup: (StoryGroup) -> Unit,
    onOpenScreen: (AppScreen) -> Unit,
    onOpenMusicPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onOpenSavedMessages: () -> Unit,
    onToggleSetting: (String, Boolean) -> Unit,
    onLangChange: (String) -> Unit,
    onClearCache: () -> Unit,
    onLogout: () -> Unit,
    onRefreshContacts: () -> Unit,
    onShowToast: (String) -> Unit,
) {
    AnimatedContent(
        targetState = state.tab,
        transitionSpec = {
            fadeIn(tween(200)) togetherWith fadeOut(tween(150))
        },
        label = "homeTab"
    ) { activeTab ->
    when (activeTab) {
        MainTab.CHATS -> ChatsTabContent(
            state = state,
            strings = strings,
            api = api,
            playerState = playerState,
            autoReplyEnabled = autoReplyConfig.enabled,
            onFolderChange = onFolderChange,
            onSearchChange = onSearchChange,
            onOpenChat = onOpenChat,
            onRefresh = onRefresh,
            onToggleArchiveView = onToggleArchiveView,
            onToggleGhost = onToggleGhost,
            onToggleAutoReplyQuick = onToggleAutoReplyQuick,
            onOpenAutoReply = { onOpenScreen(AppScreen.AutoReply) },
            onLockApp = onLockApp,
            onOpenHiddenRequest = onOpenHiddenRequest,
            onCloseHidden = onCloseHidden,
            onToggleMute = onToggleMute,
            onToggleArchive = onToggleArchive,
            onDeleteDialog = onDeleteDialog,
            onToggleHideChat = onToggleHideChat,
            onPickStory = onPickStory,
            onOpenStoryGroup = onOpenStoryGroup,
            onOpenMusic = { onOpenScreen(AppScreen.Music) },
            onOpenMusicPlayer = onOpenMusicPlayer,
            onTogglePlayPause = onTogglePlayPause,
        )
        MainTab.CONTACTS -> ContactsTabContent(
            state = state,
            strings = strings,
            api = api,
            onOpenChat = onOpenChat,
            onSearchChange = onSearchChange,
            onRefreshContacts = onRefreshContacts,
            onShowToast = onShowToast,
        )
        MainTab.SETTINGS -> SettingsHomeContent(
            state = state,
            strings = strings,
            api = api,
            autoReplyEnabled = autoReplyConfig.enabled,
            autoReplyLogsCount = autoReplyLogsCount,
            templatesCount = templatesCount,
            onOpenScreen = onOpenScreen,
            onToggleGhost = onToggleGhost,
            onLockApp = onLockApp,
            onOpenSavedMessages = onOpenSavedMessages,
            onToggleSetting = onToggleSetting,
            onLangChange = onLangChange,
            onClearCache = onClearCache,
            onLogout = onLogout,
        )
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
    onFolderChange: (ChatFolder) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenChat: (DialogItem) -> Unit,
    onRefresh: () -> Unit,
    onToggleArchiveView: () -> Unit,
    onToggleGhost: () -> Unit,
    onToggleAutoReplyQuick: () -> Unit,
    onOpenAutoReply: () -> Unit,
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
) {
    val ext = UchqunTheme.colors
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var searchExpanded by remember { mutableStateOf(false) }
    var topMenuOpen by remember { mutableStateOf(false) }

    val visibleBase = remember(state.dialogs, state.archivedDialogs, state.showArchived, state.showHidden, state.prefs.hiddenChatIds) {
        when {
            state.showArchived -> state.archivedDialogs
            state.showHidden -> state.dialogs.filter { state.prefs.hiddenChatIds.contains(it.id) }
            else -> state.dialogs.filter { !it.archived && !state.prefs.hiddenChatIds.contains(it.id) }
        }
    }
    val filteredDialogs = remember(visibleBase, state.folder, state.searchQuery) {
        val byFolder = when (state.folder) {
            ChatFolder.ALL -> visibleBase
            ChatFolder.UNREAD -> visibleBase.filter { it.unread > 0 }
            else -> visibleBase.filter { it.kind == state.folder.key }
        }
        val q = state.searchQuery.trim().lowercase()
        if (q.isEmpty()) byFolder else byFolder.filter {
            it.name.lowercase().contains(q) || it.last.lowercase().contains(q)
        }
    }

    val announcement = state.ads.firstOrNull { it.type == "ann" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .statusBarsPadding()
    ) {
        // Clean Messenger Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state.showArchived || state.showHidden) {
                IconButton(onClick = { if (state.showHidden) onCloseHidden() else onToggleArchiveView() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                }
            } else {
                Spacer(Modifier.width(8.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        state.showHidden -> strings.hiddenChats
                        state.showArchived -> strings.archived
                        !state.isOnline -> strings.connecting
                        else -> strings.appName
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (state.ghostMode && !state.showArchived && !state.showHidden) {
                    Text(
                        text = strings.ghostOn,
                        fontSize = 11.sp,
                        color = StatusGhost,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            IconButton(
                onClick = {
                    searchExpanded = !searchExpanded
                    if (!searchExpanded) onSearchChange("")
                },
                modifier = Modifier.testTag("header_search_btn")
            ) {
                Icon(
                    if (searchExpanded) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = strings.search
                )
            }

            if (state.prefs.pinHash.isNotEmpty() && !state.showArchived && !state.showHidden) {
                IconButton(onClick = onLockApp, modifier = Modifier.testTag("header_lock_btn")) {
                    Icon(Icons.Outlined.Lock, contentDescription = strings.appLock)
                }
            }

            Box {
                IconButton(onClick = { topMenuOpen = true }, modifier = Modifier.testTag("header_menu_btn")) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Menyu")
                }
                DropdownMenu(expanded = topMenuOpen, onDismissRequest = { topMenuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(if (autoReplyEnabled) "Avtojavobni o‘chirish" else "Avtojavobni yoqish") },
                        leadingIcon = { Icon(Icons.Outlined.SmartToy, contentDescription = null) },
                        onClick = { topMenuOpen = false; onToggleAutoReplyQuick() }
                    )
                    DropdownMenuItem(
                        text = { Text(if (state.ghostMode) "Sharpa rejimni o‘chirish" else "Sharpa rejim") },
                        leadingIcon = { Icon(Icons.Outlined.VisibilityOff, contentDescription = null) },
                        onClick = { topMenuOpen = false; onToggleGhost() }
                    )
                    DropdownMenuItem(
                        text = { Text(strings.music) },
                        leadingIcon = { Icon(Icons.Outlined.MusicNote, contentDescription = null) },
                        onClick = { topMenuOpen = false; onOpenMusic() }
                    )
                    DropdownMenuItem(
                        text = { Text(if (state.showHidden) "Yashirinlardan chiqish" else strings.hiddenChats) },
                        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                        onClick = {
                            topMenuOpen = false
                            if (state.showHidden) onCloseHidden() else onOpenHiddenRequest()
                        }
                    )
                }
            }
        }

        // Expandable Frosted Glass Search Capsule
        AnimatedVisibility(visible = searchExpanded || state.searchQuery.isNotEmpty()) {
            GlassSurface(
                shape = RoundedCornerShape(18.dp),
                strong = false,
                elevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Chat, @username yoki kanal qidirish", color = ext.subtleText) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ext.accent) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = strings.close)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("chats_search_input")
                )
            }
        }

        // Silky Glass Pill Folder Tabs
        if (!state.showArchived && !state.showHidden && state.searchQuery.isBlank()) {
            val folders = listOf(
                ChatFolder.ALL to strings.folderAll,
                ChatFolder.PRIVATE to strings.folderPrivate,
                ChatFolder.GROUPS to strings.folderGroups,
                ChatFolder.CHANNELS to strings.folderChannels,
                ChatFolder.BOTS to strings.folderBots,
                ChatFolder.UNREAD to strings.folderUnread,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                folders.forEach { (f, title) ->
                    val selected = state.folder == f
                    val pillBg by animateColorAsState(
                        if (selected) ext.accent.copy(alpha = if (ext.isDark) 0.30f else 0.16f)
                        else ext.glassSurface.copy(alpha = if (ext.isDark) 0.45f else 0.65f),
                        animationSpec = UchqunMotion.colorSpec,
                        label = "fBg"
                    )
                    val pillText by animateColorAsState(
                        if (selected) ext.accent else ext.subtleText,
                        animationSpec = UchqunMotion.colorSpec,
                        label = "fText"
                    )
                    val pillBorder by animateColorAsState(
                        if (selected) ext.accent.copy(alpha = 0.55f) else ext.glassBorderTop.copy(alpha = 0.5f),
                        animationSpec = UchqunMotion.colorSpec,
                        label = "fBorder"
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(pillBg)
                            .border(0.8.dp, pillBorder, RoundedCornerShape(18.dp))
                            .clickable { onFolderChange(f) }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                            .testTag("folder_${f.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            color = pillText,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Subtle active Auto-Reply status bar ONLY when turned on
        AnimatedVisibility(visible = autoReplyEnabled && !state.showArchived && !state.showHidden) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StatusAutoReply.copy(alpha = 0.10f))
                    .clickable { onOpenAutoReply() }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(StatusAutoReply))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Avtojavob yoqilgan",
                    color = StatusAutoReply,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "O‘chirish",
                    color = StatusAutoReply,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onToggleAutoReplyQuick() }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        // Subtle Music Mini Bar ONLY when playing
        AnimatedVisibility(visible = playerState.isActive && state.prefs.showMusicBar) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ext.accentSoft.copy(alpha = 0.55f))
                    .clickable { onOpenMusicPlayer() }
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = ext.accent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(playerState.current?.title.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text(playerState.current?.artist.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                }
                IconButton(onClick = onTogglePlayPause) {
                    Icon(if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null, tint = ext.accent)
                }
            }
        }

        val storiesById = remember(state.stories) { state.stories.associateBy { it.id } }

        // Main Chat List (glides cleanly behind the floating glass bottom nav bar)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 104.dp)
        ) {
            // Stories Strip (always shown on main Chats view when not searching, like Telegram)
            if (!state.showArchived && !state.showHidden && state.searchQuery.isBlank()) {
                item(key = "stories_row") {
                    val myStory = state.stories.firstOrNull { it.self }
                    val otherStories = state.stories.filterNot { it.self }
                    GlassSurface(
                        shape = RoundedCornerShape(22.dp),
                        strong = false,
                        elevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                        item(key = "add_story") {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(64.dp)
                                    .clickable {
                                        if (myStory != null) onOpenStoryGroup(myStory) else onPickStory()
                                    }
                                    .testTag("add_story_btn")
                            ) {
                                Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                                    if (myStory != null) {
                                        UchqunAvatar(
                                            name = state.me.name.ifBlank { "Men" },
                                            photoUrl = api.photoUrl("me"),
                                            size = 56.dp,
                                            ringBrush = Brush.linearGradient(listOf(ext.accent, StatusOnline))
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surface)
                                                .padding(2.dp)
                                                .clip(CircleShape)
                                                .background(ext.accent)
                                                .clickable { onPickStory() },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = strings.addStory, tint = Color.White, modifier = Modifier.size(12.dp))
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .background(ext.accentSoft)
                                                .border(1.5.dp, ext.accent.copy(alpha = 0.5f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = strings.addStory, tint = ext.accent)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (myStory != null) "Mening" else strings.addStory,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (myStory != null) MaterialTheme.colorScheme.onSurface else ext.subtleText,
                                    fontWeight = if (myStory != null) FontWeight.Medium else FontWeight.Normal
                                )
                            }
                        }
                        items(otherStories, key = { "st_${it.id}" }) { group ->
                            val ring = if (group.unseen) Brush.linearGradient(listOf(ext.accent, StatusOnline))
                            else Brush.linearGradient(listOf(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)))
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(64.dp)
                                    .clickable { onOpenStoryGroup(group) }
                                    .testTag("story_bubble_${group.id}")
                            ) {
                                UchqunAvatar(
                                    name = group.name,
                                    photoUrl = api.photoUrl(group.id),
                                    size = 56.dp,
                                    ringBrush = ring
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    group.name.substringBefore(" "),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (group.unseen) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                    }
                }
            }

            // Owner Announcement (clean inline strip if active)
            if (announcement != null && !state.showArchived && !state.showHidden && state.searchQuery.isBlank()) {
                item(key = "announcement") {
                    LaunchedEffect(announcement.id) { scope.launch { api.trackAdEvent(announcement.id, "v") } }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ext.accentSoft.copy(alpha = 0.35f))
                            .clickable {
                                if (announcement.url.isNotBlank()) {
                                    scope.launch { api.trackAdEvent(announcement.id, "c") }
                                    runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(announcement.url))) }
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Campaign, contentDescription = null, tint = ext.accent, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            if (announcement.title.isNotBlank()) {
                                Text(announcement.title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text(announcement.text, style = MaterialTheme.typography.bodySmall, color = ext.subtleText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.6.dp)
                }
            }

            // Archive Row (only in main view if there are archived chats)
            if (!state.showArchived && !state.showHidden && state.searchQuery.isBlank() && state.archivedDialogs.isNotEmpty() && state.folder == ChatFolder.ALL) {
                item(key = "archive_row") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleArchiveView() }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("archive_toggle_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Archive, contentDescription = null, tint = ext.subtleText)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.archived, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = state.archivedDialogs.take(3).joinToString(", ") { it.name },
                                color = ext.subtleText,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val archUnread = state.archivedDialogs.sumOf { it.unread }
                        if (archUnread > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(ext.subtleText.copy(alpha = 0.45f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text("$archUnread", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp, modifier = Modifier.padding(start = 82.dp))
                }
            }

            if (state.dialogsLoading && filteredDialogs.isEmpty()) {
                item(key = "loading") {
                    Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (filteredDialogs.isEmpty() && state.searchQuery.trim().length < 2) {
                item(key = "empty") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = ext.subtleText, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(strings.noChats, color = ext.subtleText, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(12.dp))
                        TextButton(onClick = onRefresh) { Text(strings.retry) }
                    }
                }
            } else {
                items(filteredDialogs, key = { "dlg_${it.id}" }) { dlg ->
                    val dlgStory = storiesById[dlg.id]
                    DialogRowItem(
                        dialog = dlg,
                        api = api,
                        compact = state.prefs.compactMode,
                        isHidden = state.prefs.hiddenChatIds.contains(dlg.id),
                        strings = strings,
                        storyGroup = dlgStory,
                        onOpenStory = { if (dlgStory != null) onOpenStoryGroup(dlgStory) },
                        onClick = { onOpenChat(dlg) },
                        onToggleMute = { onToggleMute(dlg) },
                        onToggleArchive = { onToggleArchive(dlg) },
                        onToggleHide = { onToggleHideChat(dlg.id) },
                        onDelete = { onDeleteDialog(dlg) },
                    )
                }
            }

            if (state.searchQuery.trim().length >= 2) {
                item(key = "global_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Telegramdan topilganlar",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.globalSearching) {
                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                if (!state.globalSearching && state.globalResults.isEmpty()) {
                    item(key = "global_empty") {
                        Text(
                            text = "Kanal, guruh yoki foydalanuvchi topilmadi. @username ni tekshiring.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.subtleText,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                } else {
                    items(state.globalResults, key = { "glb_${it.id}" }) { dlg ->
                        val kindLabel = when (dlg.kind) {
                            "channel" -> "Kanal"
                            "group" -> "Guruh"
                            "bot" -> "Bot"
                            else -> "Foydalanuvchi"
                        }
                        val sub = listOfNotNull(
                            dlg.username.takeIf { it.isNotBlank() }?.let { "@$it" },
                            kindLabel
                        ).joinToString(" • ")
                        DialogRowItem(
                            dialog = dlg.copy(last = sub),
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
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DialogRowItem(
    dialog: DialogItem,
    api: UchqunApiClient,
    compact: Boolean,
    isHidden: Boolean,
    strings: I18n.Strings,
    storyGroup: StoryGroup? = null,
    onOpenStory: (() -> Unit)? = null,
    onClick: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleArchive: () -> Unit,
    onToggleHide: () -> Unit,
    onDelete: () -> Unit,
) {
    val ext = UchqunTheme.colors
    var menuOpen by remember { mutableStateOf(false) }
    val avatarSize = if (compact) 46.dp else 54.dp
    val (badgeColor, badgeIcon) = when (dialog.kind) {
        "channel" -> Color(0xFF6366F1) to Icons.Default.Campaign
        "group" -> Color(0xFF0EA5E9) to Icons.Default.Groups
        "bot" -> Color(0xFF10B981) to Icons.Default.SmartToy
        else -> null to null
    }
    val storyRing = remember(storyGroup?.unseen, ext.accent) {
        when {
            storyGroup == null -> null
            storyGroup.unseen -> Brush.linearGradient(listOf(ext.accent, StatusOnline))
            else -> Brush.linearGradient(listOf(Color.Gray.copy(alpha = 0.55f), Color.Gray.copy(alpha = 0.55f)))
        }
    }

    val rowShape = RoundedCornerShape(18.dp)
    Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.5.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(rowShape)
                .background(ext.glassSurface.copy(alpha = if (ext.isDark) 0.56f else 0.72f))
                .border(0.6.dp, ext.glassBorderTop.copy(alpha = if (ext.isDark) 0.22f else 0.65f), rowShape)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { menuOpen = true }
                )
                .padding(horizontal = 12.dp, vertical = if (compact) 8.dp else 10.dp)
                .testTag("dialog_row_${dialog.id}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = if (storyGroup != null && onOpenStory != null) {
                    Modifier.clip(CircleShape).clickable { onOpenStory() }
                } else Modifier
            ) {
                UchqunAvatar(
                    name = dialog.name,
                    photoUrl = api.photoUrl(dialog.id),
                    size = avatarSize,
                    badgeColor = badgeColor,
                    badgeIcon = badgeIcon,
                    ringBrush = storyRing,
                    isSaved = dialog.id == "me" || dialog.name == "Saqlangan xabarlar"
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dialog.name,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.5.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (dialog.muted) {
                        Spacer(Modifier.width(5.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = "Ovozsiz",
                            tint = ext.subtleText,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = formatTimeShort(dialog.date),
                        fontSize = 12.sp,
                        color = if (dialog.unread > 0 && !dialog.muted) ext.accent else ext.subtleText,
                        fontWeight = if (dialog.unread > 0 && !dialog.muted) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
                Spacer(Modifier.height(4.dp))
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
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (dialog.unread > 0) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .heightIn(min = 21.dp)
                                .widthIn(min = 21.dp)
                                .clip(CircleShape)
                                .background(if (dialog.muted) ext.subtleText.copy(alpha = 0.45f) else ext.accent)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (dialog.unread > 999) "999+" else "${dialog.unread}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    } else if (dialog.pinned) {
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.Default.PushPin,
                            contentDescription = "Mahkamlangan",
                            tint = ext.subtleText,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(text = { Text(if (dialog.muted) strings.unmute else strings.mute) }, onClick = { menuOpen = false; onToggleMute() })
            DropdownMenuItem(text = { Text(if (dialog.archived) strings.unarchive else strings.archive) }, onClick = { menuOpen = false; onToggleArchive() })
            DropdownMenuItem(text = { Text(if (isHidden) strings.unhideChat else strings.hideChat) }, onClick = { menuOpen = false; onToggleHide() })
            DropdownMenuItem(text = { Text(strings.delete, color = StatusDanger) }, onClick = { menuOpen = false; onDelete() })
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
    onRefreshContacts: () -> Unit = {},
    onShowToast: (String) -> Unit = {},
) {
    val ext = UchqunTheme.colors
    val scope = rememberCoroutineScope()
    var filter by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    val shown = remember(state.contacts, filter) {
        if (filter.isBlank()) state.contacts
        else state.contacts.filter { it.name.contains(filter, ignoreCase = true) }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.contacts,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            GlassSurface(
                shape = RoundedCornerShape(16.dp),
                strong = false,
                elevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier
                        .clickable { showAddDialog = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("contacts_add_btn"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, tint = ext.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Qo‘shish", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ext.accent)
                }
            }
        }
        GlassSurface(
            shape = RoundedCornerShape(18.dp),
            strong = false,
            elevation = 4.dp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            OutlinedTextField(
                value = filter,
                onValueChange = { filter = it; onSearchChange(it) },
                placeholder = { Text("@username, kanal yoki ism qidirish", color = ext.subtleText) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ext.accent) },
                trailingIcon = {
                    if (filter.isNotEmpty()) {
                        IconButton(onClick = { filter = ""; onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = strings.close)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 104.dp)
        ) {
            items(shown, key = { "c_${it.id}" }) { contact ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChat(contact) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UchqunAvatar(name = contact.name, photoUrl = api.photoUrl(contact.id), size = 46.dp)
                    Spacer(Modifier.width(14.dp))
                    Text(contact.name, style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.5.sp), fontWeight = FontWeight.Medium)
                }
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(start = 76.dp)
                )
            }
            if (filter.trim().length >= 2) {
                item(key = "c_global_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Telegramdan topilganlar",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.globalSearching) {
                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                items(state.globalResults, key = { "c_glb_${it.id}" }) { dlg ->
                    val kindLabel = when (dlg.kind) {
                        "channel" -> "Kanal"
                        "group" -> "Guruh"
                        "bot" -> "Bot"
                        else -> "Foydalanuvchi"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChat(dlg) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UchqunAvatar(name = dlg.name, photoUrl = api.photoUrl(dlg.id), size = 46.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dlg.name, style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.5.sp), fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                listOfNotNull(dlg.username.takeIf { it.isNotBlank() }?.let { "@$it" }, kindLabel).joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.subtleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(start = 76.dp)
                    )
                }
            }
            if (shown.isEmpty() && (filter.trim().length < 2 || (!state.globalSearching && state.globalResults.isEmpty()))) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        Text(strings.nothingFound, color = ext.subtleText)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var userQuery by remember { mutableStateOf("") }
        var searchResults by remember { mutableStateOf<List<DialogItem>>(emptyList()) }
        var searching by remember { mutableStateOf(false) }
        var pickedUser by remember { mutableStateOf<DialogItem?>(null) }
        var customFirst by remember { mutableStateOf("") }
        var customLast by remember { mutableStateOf("") }

        LaunchedEffect(userQuery) {
            if (userQuery.trim().length < 2) {
                searchResults = emptyList()
                return@LaunchedEffect
            }
            kotlinx.coroutines.delay(320L)
            searching = true
            searchResults = runCatching { api.globalSearch(userQuery.trim()).filter { it.kind == "user" } }.getOrDefault(emptyList())
            searching = false
        }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Yangi kontakt qo‘shish") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (pickedUser == null) {
                        OutlinedTextField(
                            value = userQuery,
                            onValueChange = { userQuery = it },
                            label = { Text("@username yoki ism") },
                            singleLine = true,
                            trailingIcon = { if (searching) CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.fillMaxWidth().testTag("add_contact_search")
                        )
                        LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                            val listToShow = if (searchResults.isNotEmpty()) searchResults
                            else state.dialogs.filter { it.kind == "user" && it.id != "me" && (userQuery.isBlank() || it.name.contains(userQuery, true)) }.take(10)
                            items(listToShow, key = { it.id }) { u ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            pickedUser = u
                                            customFirst = u.name.substringBefore(" ")
                                            customLast = u.name.substringAfter(" ", "")
                                        }
                                        .padding(vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    UchqunAvatar(u.name, api.photoUrl(u.id), size = 34.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(u.name, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        if (u.username.isNotBlank()) Text("@${u.username}", fontSize = 11.sp, color = ext.accent)
                                    }
                                }
                            }
                        }
                    } else {
                        val target = pickedUser!!
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            UchqunAvatar(target.name, api.photoUrl(target.id), size = 38.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(target.name, fontWeight = FontWeight.SemiBold)
                                if (target.username.isNotBlank()) Text("@${target.username}", fontSize = 11.sp, color = ext.accent)
                            }
                            TextButton(onClick = { pickedUser = null }) { Text("Almashtirish", fontSize = 12.sp) }
                        }
                        OutlinedTextField(
                            value = customFirst,
                            onValueChange = { customFirst = it },
                            label = { Text("O‘zingiz istagan ism") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("add_contact_first")
                        )
                        OutlinedTextField(
                            value = customLast,
                            onValueChange = { customLast = it },
                            label = { Text("Familiya (ixtiyoriy)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("add_contact_last")
                        )
                    }
                }
            },
            confirmButton = {
                if (pickedUser != null) {
                    Button(onClick = {
                        val target = pickedUser!!
                        val fn = customFirst.trim()
                        if (fn.isNotEmpty()) {
                            showAddDialog = false
                            scope.launch {
                                runCatching { api.addContact(target.id, fn, customLast.trim()) }
                                    .onSuccess {
                                        onRefreshContacts()
                                        onShowToast("Kontakt saqlandi: $fn ✓")
                                    }
                                    .onFailure { onShowToast("Kontakt qo‘shib bo‘lmadi") }
                            }
                        }
                    }) { Text(strings.save) }
                }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text(strings.cancel) } }
        )
    }
}

@Composable
internal fun StoryViewerDialog(
    group: StoryGroup,
    api: UchqunApiClient,
    strings: I18n.Strings,
    onDismiss: () -> Unit,
) {
    val ctx = LocalContext.current
    val initialIdx = remember(group.id) {
        group.stories.indexOfFirst { !it.seen }.takeIf { it >= 0 } ?: 0
    }
    var index by remember(group.id) { mutableStateOf(initialIdx) }
    val story = group.stories.getOrNull(index)
    var viewsInfo by remember { mutableStateOf<List<StoryViewer>>(emptyList()) }
    var showViews by remember { mutableStateOf(false) }
    var isVideoFallback by remember(story?.id) { mutableStateOf(false) }
    var imgLoaded by remember(story?.id) { mutableStateOf(false) }
    val progress = remember(story?.id) { androidx.compose.animation.core.Animatable(0f) }

    LaunchedEffect(story?.id, showViews, imgLoaded) {
        if (story != null) {
            api.markStoryRead(group.id, story.id)
            if (group.self) {
                runCatching { api.getStoryViews(story.id) }.onSuccess { (_, _, list) -> viewsInfo = list }
            }
            if (!showViews && imgLoaded && !isVideoFallback) {
                progress.snapTo(0f)
                progress.animateTo(1f, androidx.compose.animation.core.tween(6000, easing = androidx.compose.animation.core.LinearEasing))
                if (index < group.stories.lastIndex) index++ else onDismiss()
            }
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            if (story != null) {
                val storyMediaUrl = api.storyUrl(group.id, story.id)
                if (isVideoFallback) {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable {
                                    runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(storyMediaUrl))) }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Videoni ochish", tint = Color.White, modifier = Modifier.size(44.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Video hikoya", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Ijro etish uchun bosing", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    AsyncImage(
                        model = storyMediaUrl,
                        contentDescription = story.caption,
                        contentScale = ContentScale.Fit,
                        onSuccess = { imgLoaded = true },
                        onError = { isVideoFallback = true },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Left / Right tap zones
            Row(modifier = Modifier.fillMaxSize().padding(top = 96.dp, bottom = 100.dp)) {
                Box(modifier = Modifier.weight(1f).fillMaxHeight().clickable { if (index > 0) index-- })
                Box(modifier = Modifier.weight(1f).fillMaxHeight().clickable { if (index < group.stories.lastIndex) index++ else onDismiss() })
            }

            // Top segmented progress bar + user info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent))
                    )
                    .safeDrawingPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    group.stories.forEachIndexed { i, _ ->
                        val frac = when {
                            i < index -> 1f
                            i == index -> progress.value
                            else -> 0f
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.32f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(frac.coerceIn(0f, 1f))
                                    .background(Color.White)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UchqunAvatar(name = group.name, photoUrl = api.photoUrl(group.id), size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(group.name, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${index + 1} / ${group.stories.size}", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = strings.close, tint = Color.White)
                    }
                }
            }

            // Bottom caption & viewers (for own stories)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)))
                    )
                    .safeDrawingPadding()
                    .padding(18.dp)
            ) {
                if (!story?.caption.isNullOrBlank()) {
                    Text(story?.caption.orEmpty(), color = Color.White, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(8.dp))
                }
                if (group.self) {
                    TextButton(onClick = { showViews = !showViews }) {
                        Icon(Icons.Default.Visibility, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("${viewsInfo.size} ${strings.views}", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                    AnimatedVisibility(visible = showViews) {
                        Surface(
                            color = Color(0xE0161B22),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp)
                        ) {
                            LazyColumn(modifier = Modifier.padding(10.dp)) {
                                items(viewsInfo, key = { it.id }) { v ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        UchqunAvatar(v.name, api.photoUrl(v.id), size = 30.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Text(v.name, color = Color.White, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        if (v.likeEmoji.isNotBlank()) {
                                            Text(v.likeEmoji, fontSize = 18.sp)
                                        }
                                    }
                                }
                                if (viewsInfo.isEmpty()) {
                                    item {
                                        Text("Hali hech kim ko‘rmadi", color = Color.White.copy(alpha = 0.7f), modifier = Modifier.padding(8.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
