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
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.UchqunTheme
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun PrivacyScreen(
    api: UchqunApiClient,
    strings: I18n.Strings,
    onBack: () -> Unit,
    onOpenBlocked: () -> Unit,
    onOpenWebsites: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf(PrivacyState()) }

    fun reload() { scope.launch { runCatching { api.getPrivacy() }.onSuccess { state = it } } }
    LaunchedEffect(Unit) { reload() }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text(strings.privacy, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(cornerRadius = 20.dp) {
                state.items.forEachIndexed { i, item ->
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(item.label, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("everybody" to "Hamma", "contacts" to "Kontaktlar", "nobody" to "Hech kim").forEach { (lvl, lbl) ->
                                FilterChip(selected = item.level == lvl, onClick = {
                                    scope.launch {
                                        runCatching { api.setPrivacy(item.key, lvl) }
                                            .onSuccess { reload(); onMessage("✓") }
                                            .onFailure { onMessage(it.message ?: "Error") }
                                    }
                                }, label = { Text(lbl, fontSize = 11.sp) })
                            }
                        }
                    }
                    if (i < state.items.lastIndex) HorizontalDivider(color = UchqunTheme.colors.glassBorder)
                }
            }
            GlassCard(cornerRadius = 20.dp) {
                ListItem(
                    headlineContent = { Text("Bloklanganlar (${state.blockedCount})") },
                    leadingContent = { Icon(Icons.Default.Block, contentDescription = null, tint = StatusDanger) },
                    modifier = Modifier.clickable { onOpenBlocked() }
                )
                HorizontalDivider(color = UchqunTheme.colors.glassBorder)
                ListItem(
                    headlineContent = { Text("Ulangan saytlar (${state.websitesCount})") },
                    leadingContent = { Icon(Icons.Default.Language, contentDescription = null) },
                    modifier = Modifier.clickable { onOpenWebsites() }
                )
            }
        }
    }
}

@Composable
fun BlockedUsersScreen(api: UchqunApiClient, strings: I18n.Strings, onBack: () -> Unit, onMessage: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var list by remember { mutableStateOf<List<DialogItem>>(emptyList()) }
    fun reload() { scope.launch { runCatching { api.getBlockedUsers() }.onSuccess { list = it } } }
    LaunchedEffect(Unit) { reload() }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text("Bloklanganlar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list, key = { it.id }) { u ->
                GlassCard(cornerRadius = 16.dp) {
                    ListItem(
                        headlineContent = { Text(u.name) },
                        trailingContent = {
                            TextButton(onClick = {
                                scope.launch { runCatching { api.unblockUser(u.id) }.onSuccess { reload(); onMessage("✓") } }
                            }) { Text(strings.unblock) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun WebsitesScreen(api: UchqunApiClient, strings: I18n.Strings, onBack: () -> Unit, onMessage: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var list by remember { mutableStateOf<List<WebAuth>>(emptyList()) }
    fun reload() { scope.launch { runCatching { api.getWebsites() }.onSuccess { list = it } } }
    LaunchedEffect(Unit) { reload() }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text("Ulangan saytlar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list, key = { it.hash }) { w ->
                GlassCard(cornerRadius = 16.dp) {
                    ListItem(
                        headlineContent = { Text(w.name) },
                        trailingContent = {
                            TextButton(onClick = {
                                scope.launch { runCatching { api.revokeWebsite(w.hash) }.onSuccess { reload(); onMessage("✓") } }
                            }) { Text("Uzish", color = StatusDanger) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DevicesScreen(api: UchqunApiClient, strings: I18n.Strings, onBack: () -> Unit, onMessage: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var devices by remember { mutableStateOf<List<DeviceInfo>>(emptyList()) }
    var ttl by remember { mutableStateOf(180) }
    fun reload() { scope.launch { runCatching { api.getDevices() }.onSuccess { (t, l) -> ttl = t; devices = l } } }
    LaunchedEffect(Unit) { reload() }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text(strings.devices, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = {
                scope.launch { runCatching { api.endAllOtherDevices() }.onSuccess { reload(); onMessage("✓") } }
            }) { Text("Hammasi", color = StatusDanger) }
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(devices, key = { it.hash }) { d ->
                GlassCard(cornerRadius = 18.dp) {
                    ListItem(
                        headlineContent = { Text(d.device.ifBlank { d.app }, fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("${d.system} • ${d.place.ifBlank { d.ip }}\n${if (d.current) "Shu qurilma" else formatTimeShort(d.active)}") },
                        trailingContent = {
                            if (!d.current) {
                                IconButton(onClick = {
                                    scope.launch { runCatching { api.endDevice(d.hash) }.onSuccess { reload(); onMessage("✓") } }
                                }) { Icon(Icons.Default.DeleteOutline, contentDescription = "End", tint = StatusDanger) }
                            } else {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Current", tint = StatusOnline)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BusinessScreen(api: UchqunApiClient, strings: I18n.Strings, onBack: () -> Unit, onMessage: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var introTitle by remember { mutableStateOf("") }
    var introMsg by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var greeting by remember { mutableStateOf("") }
    var away by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        runCatching { api.getBusiness() }.onSuccess { b ->
            introTitle = b.introTitle; introMsg = b.introMessage
            address = b.address; greeting = b.greeting; away = b.away
        }
    }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text(strings.business, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(cornerRadius = 18.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = introTitle, onValueChange = { introTitle = it }, label = { Text("Intro sarlavha") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = introMsg, onValueChange = { introMsg = it }, label = { Text("Intro matn") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        scope.launch {
                            runCatching { api.saveBusiness(JSONObject().put("type", "intro").put("title", introTitle).put("message", introMsg)) }
                                .onSuccess { onMessage("✓") }
                        }
                    }) { Text(strings.save) }
                }
            }
            GlassCard(cornerRadius = 18.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Manzil") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        scope.launch { runCatching { api.saveBusiness(JSONObject().put("type", "address").put("address", address)) }.onSuccess { onMessage("✓") } }
                    }) { Text(strings.save) }
                }
            }
            GlassCard(cornerRadius = 18.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = greeting, onValueChange = { greeting = it }, label = { Text("Salomlashuv xabari") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = away, onValueChange = { away = it }, label = { Text("Tashqarida xabari") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        scope.launch {
                            runCatching { api.saveBusiness(JSONObject().put("type", "greeting").put("text", greeting)) }
                            runCatching { api.saveBusiness(JSONObject().put("type", "away").put("text", away)) }
                            onMessage("✓")
                        }
                    }) { Text(strings.save) }
                }
            }
        }
    }
}

@Composable
fun OwnerAdsScreen(api: UchqunApiClient, strings: I18n.Strings, onBack: () -> Unit, onMessage: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var ads by remember { mutableStateOf<List<AdItem>>(emptyList()) }
    var title by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("ann") }

    fun reload() { scope.launch { runCatching { api.getAdminAds() }.onSuccess { ads = it } } }
    LaunchedEffect(Unit) { reload() }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text(strings.ownerAds, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = type == "ann", onClick = { type = "ann" }, label = { Text(strings.announcement) })
                        FilterChip(selected = type == "ad", onClick = { type = "ad" }, label = { Text(strings.sponsored) })
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Sarlavha") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Matn") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Havola (https://...)") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        scope.launch {
                            val body = JSONObject().put("do", "save").put("type", type).put("title", title).put("text", text).put("url", url).put("on", true)
                            runCatching { api.adminAdsAction(body) }.onSuccess { title = ""; text = ""; url = ""; reload(); onMessage("✓") }
                        }
                    }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) { Text(strings.save) }
                }
            }
            ads.forEach { a ->
                GlassCard(cornerRadius = 18.dp) {
                    ListItem(
                        headlineContent = { Text(a.title.ifBlank { a.text }, fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("${a.type.uppercase()} • ${a.status} • ${a.views} ${strings.views} / ${a.clicks} ${strings.clicks}") },
                        trailingContent = {
                            Row {
                                IconButton(onClick = {
                                    scope.launch { runCatching { api.adminAdsAction(JSONObject().put("do", "toggle").put("id", a.id)) }.onSuccess { reload() } }
                                }) { Icon(if (a.on) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = "Toggle") }
                                IconButton(onClick = {
                                    scope.launch { runCatching { api.adminAdsAction(JSONObject().put("do", "delete").put("id", a.id)) }.onSuccess { reload() } }
                                }) { Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = StatusDanger) }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun OwnerLoginsScreen(api: UchqunApiClient, strings: I18n.Strings, onBack: () -> Unit) {
    var logs by remember { mutableStateOf<List<VisitorLog>>(emptyList()) }
    LaunchedEffect(Unit) { runCatching { api.getAdminLogins() }.onSuccess { logs = it } }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text(strings.ownerLogs, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(logs, key = { it.id }) { log ->
                GlassCard(cornerRadius = 16.dp) {
                    ListItem(
                        headlineContent = { Text("${log.name} ${if (log.online) "🟢" else ""}", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("@${log.username} • ${log.phone} • ${log.app} • ${log.logins}x") }
                    )
                }
            }
        }
    }
}
