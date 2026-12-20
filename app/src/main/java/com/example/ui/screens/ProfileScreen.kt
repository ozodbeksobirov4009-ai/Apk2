package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.GlassCard
import com.example.ui.components.UchqunAvatar
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.StatusPremium
import com.example.ui.theme.UchqunTheme
import kotlinx.coroutines.launch
import org.json.JSONObject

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
    onShowMessage: (String) -> Unit,
) {
    val ext = UchqunTheme.colors
    val scope = rememberCoroutineScope()
    var profile by remember { mutableStateOf<ProfileInfo?>(null) }
    var loading by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(0) } // 0=media, 1=members, 2=gifts
    var sharedItems by remember { mutableStateOf<List<SharedMediaItem>>(emptyList()) }
    var members by remember { mutableStateOf<List<MemberItem>>(emptyList()) }
    var gifts by remember { mutableStateOf<List<GiftItem>>(emptyList()) }

    LaunchedEffect(chatId) {
        loading = true
        runCatching { api.getProfile(if (isSelf) "me" else chatId) }
            .onSuccess { p -> profile = p; loading = false }
            .onFailure { loading = false }
        runCatching { api.getSharedMedia(chatId, "photo") }.onSuccess { sharedItems = it }
    }

    LaunchedEffect(activeTab, chatId) {
        when (activeTab) {
            1 -> runCatching { api.getMembers(chatId) }.onSuccess { members = it }
            2 -> runCatching { api.getGifts(chatId) }.onSuccess { gifts = it }
        }
    }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text(strings.profile, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (isSelf || profile?.canEdit == true) {
                IconButton(onClick = onEditProfile) { Icon(Icons.Default.Edit, contentDescription = strings.editProfile) }
            }
            if (profile?.canManage == true || profile?.kind == "channel") {
                IconButton(onClick = { onManageChannel(profile?.name ?: nameHint) }) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = strings.channelManage)
                }
            }
        }

        if (loading && profile == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Column
        }

        val p = profile ?: ProfileInfo(id = chatId, name = nameHint)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                GlassCard(cornerRadius = 26.dp, strong = true, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        UchqunAvatar(name = p.name.ifBlank { nameHint }, photoUrl = api.photoUrl(p.id, big = true), size = 96.dp)
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(p.name.ifBlank { nameHint }, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                            if (p.verified) Icon(Icons.Default.Verified, contentDescription = "Verified", tint = ext.accent, modifier = Modifier.size(20.dp))
                            if (p.premium) Icon(Icons.Default.Star, contentDescription = "Premium", tint = StatusPremium, modifier = Modifier.size(20.dp))
                        }
                        Text(
                            text = p.status.ifBlank { if (p.count > 0) "${p.count} ${strings.members}" else "" },
                            color = ext.subtleText,
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (p.username.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("@${p.username}", color = ext.accent, fontWeight = FontWeight.SemiBold)
                        }
                        if (p.phone.isNotBlank()) {
                            Text("+${p.phone.trimStart('+')}", color = ext.subtleText, fontSize = 13.sp)
                        }
                        if (p.bio.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(p.bio, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            if (!isSelf && p.id != "me") {
                item {
                    GlassCard(cornerRadius = 20.dp) {
                        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            TextButton(onClick = {
                                scope.launch {
                                    val act = if (p.contact) "delContact" else "addContact"
                                    runCatching { api.peerAction(p.id, act) }.onSuccess { onShowMessage("✓") }
                                }
                            }) { Text(if (p.contact) strings.removeContact else strings.addContact, fontSize = 12.sp) }
                            TextButton(onClick = {
                                scope.launch {
                                    val act = if (p.blocked) "unblock" else "block"
                                    runCatching { api.peerAction(p.id, act) }.onSuccess { onShowMessage("✓") }
                                }
                            }) { Text(if (p.blocked) strings.unblock else strings.block, color = StatusDanger, fontSize = 12.sp) }
                            TextButton(onClick = {
                                scope.launch {
                                    runCatching { api.peerAction(p.id, "clear") }.onSuccess { onShowMessage("✓") }
                                }
                            }) { Text(strings.clearHistory, fontSize = 12.sp) }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = activeTab == 0, onClick = { activeTab = 0 }, label = { Text(strings.sharedMedia) })
                    if (p.kind == "group" || p.kind == "channel") {
                        FilterChip(selected = activeTab == 1, onClick = { activeTab = 1 }, label = { Text(strings.members) })
                    }
                    FilterChip(selected = activeTab == 2, onClick = { activeTab = 2 }, label = { Text(strings.gifts) })
                }
            }

            when (activeTab) {
                0 -> items(sharedItems) { item ->
                    GlassCard(cornerRadius = 14.dp) {
                        ListItem(
                            headlineContent = { Text(item.title.ifBlank { item.file.ifBlank { item.text.ifBlank { item.kind } } }, maxLines = 1) },
                            supportingContent = { Text(item.kind, color = ext.subtleText) },
                            leadingContent = { Icon(Icons.Default.PermMedia, contentDescription = null, tint = ext.accent) }
                        )
                    }
                }
                1 -> items(members) { m ->
                    GlassCard(cornerRadius = 14.dp, onClick = { onOpenMemberChat(DialogItem(id = m.id, name = m.name, kind = "user")) }) {
                        ListItem(
                            headlineContent = { Text(m.name) },
                            supportingContent = { Text(m.role.ifBlank { m.status }, color = if (m.role == "owner" || m.role == "admin") StatusOnline else ext.subtleText) },
                            leadingContent = { UchqunAvatar(m.name, api.photoUrl(m.id), size = 38.dp) }
                        )
                    }
                }
                2 -> items(gifts) { g ->
                    GlassCard(cornerRadius = 14.dp) {
                        ListItem(
                            headlineContent = { Text(g.title) },
                            supportingContent = { Text("${g.stars} ★ ${g.message}") },
                            leadingContent = { Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = StatusPremium) }
                        )
                    }
                }
            }
        }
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

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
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

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (isSelf) {
                OutlinedTextField(value = first, onValueChange = { first = it }, label = { Text("Ism") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = last, onValueChange = { last = it }, label = { Text("Familiya") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = birthday, onValueChange = { birthday = it }, label = { Text("Tug‘ilgan kun (YYYY-MM-DD)") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
            } else {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nom") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
            }
            OutlinedTextField(value = bio, onValueChange = { bio = it.take(140) }, label = { Text("Bio (${bio.length}/140)") }, maxLines = 4, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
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
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (unameStatus != null) {
                Text(unameStatus.orEmpty(), fontWeight = FontWeight.Bold, color = if (unameStatus!!.startsWith("✓")) StatusOnline else StatusDanger)
            }
        }
    }
}
