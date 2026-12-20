package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.components.GlassCard
import com.example.ui.components.UchqunAvatar
import com.example.ui.components.formatBytes
import com.example.ui.components.formatDuration
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import org.json.JSONObject

private enum class ProfileTab(val key: String, val label: String) {
    PHOTOS("photo", "Rasmlar"),
    VIDEOS("video", "Videolar"),
    VOICE("voice", "Ovoz"),
    MUSIC("music", "Musiqa"),
    FILES("file", "Fayllar"),
    LINKS("link", "Havolalar"),
    MEMBERS("members", "A’zolar"),
    GIFTS("gifts", "Hadyalar"),
}

@Composable
fun ProfileScreen(
    chatId: String,
    nameHint: String,
    isSelf: Boolean,
    api: UchqunApiClient,
    strings: I18n.Strings,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onManageChannel: (String) -> Unit,
    onOpenMemberChat: (DialogItem) -> Unit,
    onPlayTrack: (MusicTrack, List<MusicTrack>) -> Unit,
    onShowMessage: (String) -> Unit,
    storyGroup: StoryGroup? = null,
) {
    val ext = UchqunTheme.colors
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val effectiveId = if (isSelf) "me" else chatId

    var profile by remember { mutableStateOf<ProfileInfo?>(null) }
    var loading by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(ProfileTab.PHOTOS) }
    var counters by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var sharedCache by remember { mutableStateOf<Map<String, List<SharedMediaItem>>>(emptyMap()) }
    var tabLoading by remember { mutableStateOf(false) }
    var members by remember { mutableStateOf<List<MemberItem>>(emptyList()) }
    var gifts by remember { mutableStateOf<List<GiftItem>>(emptyList()) }
    var giftsCount by remember { mutableStateOf(0) }
    var lightboxUrl by remember { mutableStateOf<String?>(null) }
    var lightboxIndex by remember { mutableStateOf(0) }
    var showAddContactDialog by remember { mutableStateOf(false) }
    var showStoryViewer by remember { mutableStateOf(false) }

    LaunchedEffect(effectiveId) {
        loading = true
        runCatching { api.getProfile(effectiveId) }
            .onSuccess { p -> profile = p; loading = false }
            .onFailure { loading = false }

        // Eagerly fetch shared counters, photos, and gifts for ALL users (incl. others)
        launch { runCatching { api.getSharedCounters(effectiveId) }.onSuccess { counters = it } }
        launch {
            runCatching { api.getSharedMedia(effectiveId, "photo") }
                .onSuccess { list -> sharedCache = sharedCache + ("photo" to list) }
        }
        launch {
            runCatching { api.getGifts(effectiveId) }
                .onSuccess { (cnt, list) -> giftsCount = cnt; gifts = list }
        }
    }

    LaunchedEffect(activeTab, effectiveId) {
        when (activeTab) {
            ProfileTab.MEMBERS -> {
                if (members.isEmpty()) {
                    tabLoading = true
                    runCatching { api.getMembers(effectiveId) }.onSuccess { members = it }
                    tabLoading = false
                }
            }
            ProfileTab.GIFTS -> {
                tabLoading = true
                runCatching { api.getGifts(effectiveId) }
                    .onSuccess { (cnt, list) -> giftsCount = cnt; gifts = list }
                    .onFailure { onShowMessage("Hadyalarni yuklab bo‘lmadi") }
                tabLoading = false
            }
            else -> {
                val k = activeTab.key
                if (!sharedCache.containsKey(k)) {
                    tabLoading = true
                    runCatching { api.getSharedMedia(effectiveId, k) }
                        .onSuccess { list -> sharedCache = sharedCache + (k to list) }
                    tabLoading = false
                }
            }
        }
    }

    val p = profile ?: ProfileInfo(id = effectiveId, name = nameHint)
    val tabs = remember(p.kind) {
        buildList {
            if (p.kind == "group" || p.kind == "channel") add(ProfileTab.MEMBERS)
            add(ProfileTab.PHOTOS)
            add(ProfileTab.VIDEOS)
            add(ProfileTab.VOICE)
            add(ProfileTab.MUSIC)
            add(ProfileTab.FILES)
            add(ProfileTab.LINKS)
            if (p.kind == "user" || p.kind == "bot" || isSelf || gifts.isNotEmpty() || giftsCount > 0) {
                add(ProfileTab.GIFTS)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
            }
            Text(
                text = strings.profile,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (isSelf || profile?.canEdit == true) {
                IconButton(onClick = onEditProfile) {
                    Icon(Icons.Outlined.Edit, contentDescription = strings.editProfile)
                }
            }
            if (profile?.canManage == true || profile?.kind == "channel") {
                IconButton(onClick = { onManageChannel(profile?.name ?: nameHint) }) {
                    Icon(Icons.Outlined.AdminPanelSettings, contentDescription = strings.channelManage)
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.6.dp)

        if (loading && profile == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Column
        }

        val currentShared = sharedCache[activeTab.key].orEmpty()
        // Telegram-style gallery photos: profile photo + 2nd, 3rd, ... recent photos from profile/chat
        val galleryUrls = remember(p.id, sharedCache["photo"]) {
            buildList {
                add(api.photoUrl(p.id, big = true))
                sharedCache["photo"].orEmpty().take(11).forEach { ph ->
                    add(api.mediaUrl(p.id, ph.id))
                }
            }
        }
        val heroPagerState = rememberPagerState(pageCount = { galleryUrls.size.coerceAtLeast(1) })

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            // Telegram-Style Swipeable Multi-Photo Hero Header (1st, 2nd, 3rd+ photos)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    HorizontalPager(
                        state = heroPagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable {
                                lightboxIndex = heroPagerState.currentPage
                                lightboxUrl = galleryUrls.getOrNull(heroPagerState.currentPage)
                            }
                            .testTag("profile_photo_gallery")
                    ) { page ->
                        val url = galleryUrls[page]
                        var imgErr by remember(url) { mutableStateOf(false) }
                        if (imgErr && page == 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.linearGradient(listOf(ext.accent, ext.accentSecondary))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = p.name.ifBlank { nameHint }.take(2).uppercase(),
                                    fontSize = 64.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        } else {
                            AsyncImage(
                                model = url,
                                contentDescription = "${p.name} (${page + 1})",
                                contentScale = ContentScale.Crop,
                                onError = { imgErr = true },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Top Segmented Photo Indicator Bars (like Telegram)
                    if (galleryUrls.size > 1) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent)))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            galleryUrls.indices.forEach { i ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(2.8.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (i == heroPagerState.currentPage) Color.White else Color.White.copy(alpha = 0.38f))
                                )
                            }
                        }
                    }

                    // Photo Counter Badge (top-right when multiple photos exist)
                    if (galleryUrls.size > 1) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 12.dp)
                        ) {
                            Text(
                                "${heroPagerState.currentPage + 1} / ${galleryUrls.size}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Bottom Scrim Overlay: Name, Verified/Premium, Status, Story button
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)))
                            )
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = p.name.ifBlank { nameHint },
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (p.verified) Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Color(0xFF60A5FA), modifier = Modifier.size(19.dp))
                                if (p.premium) Icon(Icons.Default.Star, contentDescription = "Premium", tint = StatusPremium, modifier = Modifier.size(19.dp))
                            }
                            Text(
                                text = p.status.ifBlank { if (p.count > 0) "${p.count} ${strings.members}" else "" },
                                color = Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (storyGroup != null && storyGroup.stories.isNotEmpty()) {
                            Surface(
                                onClick = { showStoryViewer = true },
                                shape = RoundedCornerShape(14.dp),
                                color = ext.accent,
                                modifier = Modifier.testTag("profile_story_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                    Text("Hikoya (${storyGroup.stories.size})", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                // Info card (@username, phone, bio)
                if (p.username.isNotBlank() || p.phone.isNotBlank() || p.bio.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (p.phone.isNotBlank()) {
                            Column {
                                Text("+${p.phone.trimStart('+')}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                Text("Telefon raqam", style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                            }
                        }
                        if (p.username.isNotBlank()) {
                            Column {
                                Text("@${p.username}", color = ext.accent, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
                                Text("Foydalanuvchi nomi", style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                            }
                        }
                        if (p.bio.isNotBlank()) {
                            Column {
                                Text(p.bio, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text("Ma’lumot", style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                            }
                        }
                    }
                }
            }

            // Quick Actions (for other users)
            if (!isSelf && p.id != "me") {
                item {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.6.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TextButton(onClick = {
                            if (p.contact) {
                                scope.launch {
                                    runCatching { api.peerAction(p.id, "delContact") }.onSuccess {
                                        profile = p.copy(contact = false)
                                        onShowMessage("Kontaktdan o‘chirildi")
                                    }
                                }
                            } else {
                                showAddContactDialog = true
                            }
                        }) {
                            Text(if (p.contact) strings.removeContact else strings.addContact, fontSize = 12.sp)
                        }
                        TextButton(onClick = {
                            scope.launch {
                                val act = if (p.blocked) "unblock" else "block"
                                runCatching { api.peerAction(p.id, act) }.onSuccess {
                                    profile = p.copy(blocked = !p.blocked)
                                    onShowMessage("✓")
                                }
                            }
                        }) {
                            Text(if (p.blocked) strings.unblock else strings.block, color = StatusDanger, fontSize = 12.sp)
                        }
                        TextButton(onClick = {
                            scope.launch {
                                runCatching { api.peerAction(p.id, "clear") }.onSuccess { onShowMessage("✓") }
                            }
                        }) {
                            Text(strings.clearHistory, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Separate Telegram-style Media/Members/Gifts Tabs
            item {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    tabs.forEach { tab ->
                        val selected = activeTab == tab
                        val countBadge = when (tab) {
                            ProfileTab.GIFTS -> giftsCount.takeIf { it > 0 }
                            ProfileTab.MEMBERS -> p.count.takeIf { it > 0 }
                            else -> counters[tab.key]?.takeIf { it > 0 }
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { activeTab = tab }
                                .padding(horizontal = 12.dp)
                                .testTag("profile_tab_${tab.key}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(vertical = 11.dp)
                            ) {
                                Text(
                                    text = tab.label,
                                    color = if (selected) ext.accent else ext.subtleText,
                                    fontSize = 13.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                                if (countBadge != null) {
                                    Text(
                                        text = "$countBadge",
                                        color = if (selected) ext.accent else ext.subtleText,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .height(3.dp)
                                    .width(26.dp)
                                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                    .background(if (selected) ext.accent else Color.Transparent)
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.6.dp)
            }

            if (tabLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                when (activeTab) {
                    ProfileTab.PHOTOS -> {
                        if (currentShared.isEmpty()) {
                            item { EmptyTabHint(Icons.Outlined.PhotoLibrary, "Rasmlar yo‘q") }
                        } else {
                            items(currentShared.chunked(3)) { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 1.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    rowItems.forEach { item ->
                                        val url = api.mediaUrl(effectiveId, item.id)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                                .clickable { lightboxUrl = url }
                                        ) {
                                            AsyncImage(
                                                model = url,
                                                contentDescription = item.text.ifBlank { strings.photo },
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                    repeat(3 - rowItems.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    ProfileTab.VIDEOS -> {
                        if (currentShared.isEmpty()) {
                            item { EmptyTabHint(Icons.Outlined.VideoLibrary, "Videolar yo‘q") }
                        } else {
                            items(currentShared.chunked(3)) { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 1.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    rowItems.forEach { item ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .background(Color.Black.copy(alpha = 0.7f))
                                                .clickable {
                                                    runCatching {
                                                        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(api.mediaUrl(effectiveId, item.id))))
                                                    }
                                                }
                                        ) {
                                            AsyncImage(
                                                model = api.thumbUrl(effectiveId, item.id),
                                                contentDescription = "Video",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.Center)
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.Black.copy(alpha = 0.55f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.PlayArrow, contentDescription = "Ijro", tint = Color.White, modifier = Modifier.size(20.dp))
                                            }
                                            if (item.dur > 0) {
                                                Surface(
                                                    color = Color.Black.copy(alpha = 0.65f),
                                                    shape = RoundedCornerShape(6.dp),
                                                    modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp)
                                                ) {
                                                    Text(
                                                        formatDuration(item.dur),
                                                        color = Color.White,
                                                        fontSize = 10.sp,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    repeat(3 - rowItems.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    ProfileTab.VOICE, ProfileTab.MUSIC -> {
                        if (currentShared.isEmpty()) {
                            item {
                                EmptyTabHint(
                                    if (activeTab == ProfileTab.VOICE) Icons.Outlined.Mic else Icons.Outlined.MusicNote,
                                    if (activeTab == ProfileTab.VOICE) "Ovozli xabarlar yo‘q" else "Musiqalar yo‘q"
                                )
                            }
                        } else {
                            val tracks = currentShared.map {
                                MusicTrack(
                                    chat = effectiveId,
                                    msg = it.id,
                                    title = it.file.ifBlank { it.title.ifBlank { if (activeTab == ProfileTab.VOICE) "Ovozli xabar" else "Audio" } },
                                    artist = if (it.date > 0) formatTimeShort(it.date) else it.artist,
                                    dur = it.dur,
                                )
                            }
                            items(currentShared.zip(tracks)) { (item, track) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface)
                                        .clickable { onPlayTrack(track, tracks) }
                                        .padding(horizontal = 16.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(42.dp).clip(CircleShape).background(ext.accentSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            if (activeTab == ProfileTab.VOICE) Icons.Default.Mic else Icons.Default.PlayArrow,
                                            contentDescription = "Ijro",
                                            tint = ext.accent
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(track.title, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            listOfNotNull(
                                                formatDuration(item.dur).takeIf { item.dur > 0 },
                                                formatTimeShort(item.date).takeIf { item.date > 0 }
                                            ).joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.subtleText
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 70.dp))
                            }
                        }
                    }

                    ProfileTab.FILES -> {
                        if (currentShared.isEmpty()) {
                            item { EmptyTabHint(Icons.Outlined.InsertDriveFile, "Fayllar yo‘q") }
                        } else {
                            items(currentShared) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface)
                                        .clickable {
                                            runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(api.fileUrl(effectiveId, item.id)))) }
                                        }
                                        .padding(horizontal = 16.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(ext.accentSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Outlined.InsertDriveFile, contentDescription = null, tint = ext.accent)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.file.ifBlank { item.title.ifBlank { "Fayl" } }, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            listOfNotNull(
                                                formatBytes(item.size).takeIf { item.size > 0 },
                                                formatTimeShort(item.date).takeIf { item.date > 0 }
                                            ).joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.subtleText
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 70.dp))
                            }
                        }
                    }

                    ProfileTab.LINKS -> {
                        if (currentShared.isEmpty()) {
                            item { EmptyTabHint(Icons.Outlined.Link, "Havolalar yo‘q") }
                        } else {
                            items(currentShared) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface)
                                        .clickable {
                                            if (item.url.isNotBlank()) {
                                                runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.url))) }
                                            }
                                        }
                                        .padding(horizontal = 16.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(ext.accentSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Outlined.Link, contentDescription = null, tint = ext.accent)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.text.ifBlank { item.title.ifBlank { item.url } }, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(item.url, style = MaterialTheme.typography.labelSmall, color = ext.accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 68.dp))
                            }
                        }
                    }

                    ProfileTab.MEMBERS -> {
                        if (members.isEmpty()) {
                            item { EmptyTabHint(Icons.Outlined.People, "A’zolar ro‘yxati bo‘sh yoki yashirilgan") }
                        } else {
                            items(members, key = { it.id }) { m ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface)
                                        .clickable { onOpenMemberChat(DialogItem(id = m.id, name = m.name, kind = "user")) }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    UchqunAvatar(m.name, api.photoUrl(m.id), size = 44.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(m.name, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            m.status.ifBlank { if (m.username.isNotBlank()) "@${m.username}" else "" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.subtleText
                                        )
                                    }
                                    if (m.role.isNotBlank()) {
                                        Text(
                                            text = m.role,
                                            color = if (m.role == "egasi" || m.role == "admin") ext.accent else ext.subtleText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 72.dp))
                            }
                        }
                    }

                    ProfileTab.GIFTS -> {
                        if (gifts.isEmpty()) {
                            item { EmptyTabHint(Icons.Outlined.CardGiftcard, "Hozircha hadyalar yo‘q") }
                        } else {
                            items(gifts.chunked(2)) { rowGifts ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowGifts.forEach { g ->
                                        GlassCard(cornerRadius = 16.dp, modifier = Modifier.weight(1f)) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(g.alt, fontSize = 42.sp)
                                                Spacer(Modifier.height(6.dp))
                                                Text(
                                                    text = g.title,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = StatusGold.copy(alpha = 0.16f)
                                                ) {
                                                    Text(
                                                        text = "${g.stars} ★",
                                                        color = StatusGold,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                                if (g.from.isNotBlank()) {
                                                    Spacer(Modifier.height(6.dp))
                                                    Text(
                                                        text = g.from,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ext.accent,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                if (g.message.isNotBlank()) {
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        text = g.message,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = ext.subtleText,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                                if (g.date > 0L) {
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        text = formatTimeShort(g.date),
                                                        fontSize = 10.sp,
                                                        color = ext.subtleText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (rowGifts.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddContactDialog) {
        var firstInput by remember(p.id) { mutableStateOf(p.firstName.ifBlank { p.name.substringBefore(" ") }) }
        var lastInput by remember(p.id) { mutableStateOf(p.lastName.ifBlank { p.name.substringAfter(" ", "") }) }
        AlertDialog(
            onDismissRequest = { showAddContactDialog = false },
            title = { Text("Kontaktga qo‘shish") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("O‘zingiz istagan ismni kiriting:", style = MaterialTheme.typography.bodySmall, color = ext.subtleText)
                    OutlinedTextField(
                        value = firstInput,
                        onValueChange = { firstInput = it },
                        label = { Text("Ism") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_contact_first")
                    )
                    OutlinedTextField(
                        value = lastInput,
                        onValueChange = { lastInput = it },
                        label = { Text("Familiya (ixtiyoriy)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_contact_last")
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val fn = firstInput.trim()
                    if (fn.isNotEmpty()) {
                        showAddContactDialog = false
                        scope.launch {
                            runCatching { api.addContact(p.id, fn, lastInput.trim()) }
                                .onSuccess {
                                    val display = listOf(fn, lastInput.trim()).filter { it.isNotBlank() }.joinToString(" ")
                                    profile = p.copy(contact = true, firstName = fn, lastName = lastInput.trim(), name = display)
                                    onShowMessage("Kontaktga qo‘shildi: $display ✓")
                                }
                                .onFailure { onShowMessage("Kontaktga qo‘shib bo‘lmadi") }
                        }
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddContactDialog = false }) { Text(strings.cancel) } }
        )
    }

    if (showStoryViewer && storyGroup != null) {
        StoryViewerDialog(
            group = storyGroup,
            api = api,
            strings = strings,
            onDismiss = { showStoryViewer = false }
        )
    }

    // Full-screen swipeable multi-photo pinch-to-zoom lightbox (avatar + 2nd, 3rd+ photos)
    lightboxUrl?.let { tappedUrl ->
        val viewerUrls = remember(tappedUrl, p.id, sharedCache["photo"]) {
            val base = buildList {
                add(api.photoUrl(p.id, big = true))
                sharedCache["photo"].orEmpty().forEach { add(api.mediaUrl(p.id, it.id)) }
            }
            if (base.contains(tappedUrl)) base else listOf(tappedUrl) + base
        }
        val startIdx = remember(tappedUrl, viewerUrls) {
            viewerUrls.indexOf(tappedUrl).coerceAtLeast(0)
        }
        val pagerState = rememberPagerState(initialPage = startIdx, pageCount = { viewerUrls.size })

        Dialog(onDismissRequest = { lightboxUrl = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                    var scale by remember(page) { mutableStateOf(1f) }
                    var offsetX by remember(page) { mutableStateOf(0f) }
                    var offsetY by remember(page) { mutableStateOf(0f) }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(page) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val next = (scale * zoom).coerceIn(1f, 4f)
                                    scale = next
                                    if (next > 1f) {
                                        offsetX += pan.x
                                        offsetY += pan.y
                                    } else {
                                        offsetX = 0f
                                        offsetY = 0f
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = viewerUrls[page],
                            contentDescription = "${p.name} ${page + 1}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    translationX = offsetX,
                                    translationY = offsetY
                                )
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .safeDrawingPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${pagerState.currentPage + 1} / ${viewerUrls.size}",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { lightboxUrl = null }) {
                        Icon(Icons.Default.Close, contentDescription = strings.close, tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyTabHint(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = UchqunTheme.colors.subtleText, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(10.dp))
        Text(text, color = UchqunTheme.colors.subtleText, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun ProfileEditScreen(
    chatId: String,
    isSelf: Boolean,
    api: UchqunApiClient,
    strings: I18n.Strings,
    onBack: () -> Unit,
    onSaved: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var first by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var unameStatus by remember { mutableStateOf<String?>(null) }
    var birthday by remember { mutableStateOf("") }

    LaunchedEffect(chatId) {
        runCatching { api.getProfile(if (isSelf) "me" else chatId) }.onSuccess { p ->
            first = p.firstName.ifBlank { p.name.substringBefore(" ") }
            last = p.lastName.ifBlank { p.name.substringAfter(" ", "") }
            title = p.title.ifBlank { p.name }
            bio = p.bio
            username = p.username
            birthday = p.birthday
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text(strings.editProfile, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = {
                scope.launch {
                    val body = JSONObject().apply {
                        if (isSelf) {
                            put("first", first)
                            put("last", last)
                            if (birthday.isNotBlank()) put("birthday", birthday)
                        } else {
                            put("title", title)
                        }
                        put("bio", bio)
                        put("username", username.trimStart('@'))
                    }
                    runCatching { api.saveProfile(if (isSelf) "me" else chatId, body) }
                        .onSuccess { onSaved("✓ ${strings.save}"); onBack() }
                        .onFailure { onSaved(it.message ?: "Error") }
                }
            }) { Text(strings.save, fontWeight = FontWeight.Bold) }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.6.dp)

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (isSelf) {
                OutlinedTextField(value = first, onValueChange = { first = it }, label = { Text("Ism") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = last, onValueChange = { last = it }, label = { Text("Familiya") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = birthday, onValueChange = { birthday = it }, label = { Text("Tug‘ilgan kun (YYYY-MM-DD)") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            } else {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nom") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            }
            OutlinedTextField(value = bio, onValueChange = { bio = it.take(140) }, label = { Text("Bio (${bio.length}/140)") }, maxLines = 4, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = username,
                onValueChange = { username = it; unameStatus = null },
                label = { Text("@username") },
                trailingIcon = {
                    TextButton(onClick = {
                        scope.launch {
                            val ok = runCatching { api.checkUsername(if (isSelf) "me" else chatId, username.trimStart('@')) }.getOrDefault(false)
                            unameStatus = if (ok) "✓ Bo‘sh" else "✗ Band"
                        }
                    }) { Text("Tekshir") }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (unameStatus != null) {
                Text(unameStatus.orEmpty(), fontWeight = FontWeight.Bold, color = if (unameStatus!!.startsWith("✓")) StatusOnline else StatusDanger)
            }
        }
    }
}
