package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.GlassCard
import com.example.ui.components.UchqunAvatar
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.StatusAutoReply
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.UchqunTheme

@Composable
fun AutoReplyScreen(
    config: AutoReplyConfig,
    logs: List<AutoReplyLogEntry>,
    dialogs: List<DialogItem> = emptyList(),
    contacts: List<DialogItem> = emptyList(),
    api: UchqunApiClient? = null,
    strings: I18n.Strings,
    onBack: () -> Unit,
    onUpdateConfig: ((AutoReplyConfig) -> AutoReplyConfig) -> Unit,
    onClearLogs: () -> Unit,
    onOpenBusiness: () -> Unit,
) {
    val ext = UchqunTheme.colors
    var showAddRule by remember { mutableStateOf(false) }
    var showUserPicker by remember { mutableStateOf(false) }
    var newKeyword by remember { mutableStateOf("") }
    var newReply by remember { mutableStateOf("") }
    var newExact by remember { mutableStateOf(false) }
    var defaultDraft by remember(config.defaultReply) { mutableStateOf(config.defaultReply) }
    var tab by remember { mutableStateOf(0) } // 0 = rules & settings, 1 = logs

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
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Column(modifier = Modifier.weight(1f)) {
                Text("Avtojavob", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    if (config.enabled) "Faol • ${config.rules.count { it.enabled }} qoida" else "O‘chiq",
                    fontSize = 11.5.sp,
                    color = if (config.enabled) StatusAutoReply else ext.subtleText,
                    fontWeight = FontWeight.SemiBold
                )
            }
            TextButton(onClick = onOpenBusiness) { Text("Biznes", fontWeight = FontWeight.SemiBold) }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.6.dp)

        // Tabs
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("Sozlama & Qoidalar") })
            FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("Jurnal (${logs.size})") })
        }

        if (tab == 0) {
            LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Master Switch Card
                item {
                    GlassCard(cornerRadius = 18.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (config.enabled) StatusAutoReply.copy(alpha = 0.08f) else Color.Transparent)
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (config.enabled) StatusAutoReply.copy(alpha = 0.18f) else ext.accentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.SmartToy,
                                    contentDescription = null,
                                    tint = if (config.enabled) StatusAutoReply else ext.subtleText,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Aqlli avtojavob", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("Kiruvchi xabarlarga avtomatik javob berish", style = MaterialTheme.typography.bodySmall, color = ext.subtleText)
                            }
                            Switch(
                                checked = config.enabled,
                                onCheckedChange = { on -> onUpdateConfig { it.copy(enabled = on) } },
                                modifier = Modifier.testTag("autoreply_master_switch")
                            )
                        }
                    }
                }

                // Target Filter: All / Only Selected / Except Selected
                item {
                    GlassCard(cornerRadius = 18.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Ajratilgan foydalanuvchilar", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "all" to "Barchaga",
                                    "only_selected" to "Faqat tanlanganlarga",
                                    "except_selected" to "Tanlanganlardan tashqari"
                                ).forEach { (k, label) ->
                                    FilterChip(
                                        selected = config.targetFilter == k,
                                        onClick = { onUpdateConfig { it.copy(targetFilter = k) } },
                                        label = { Text(label, maxLines = 1) },
                                        modifier = Modifier.testTag("ar_filter_$k")
                                    )
                                }
                            }
                            if (config.targetFilter != "all") {
                                Text(
                                    text = if (config.targetFilter == "only_selected") {
                                        "Avtojavob faqat quyidagi tanlangan chatlarga yuboriladi."
                                    } else {
                                        "Avtojavob quyidagi tanlangan chatlardan boshqa hammaga yuboriladi."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.subtleText
                                )
                                if (config.selectedChatIds.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        config.selectedChatIds.forEach { id ->
                                            val label = config.selectedChatNames[id] ?: id
                                            InputChip(
                                                selected = true,
                                                onClick = {
                                                    onUpdateConfig { c ->
                                                        c.copy(
                                                            selectedChatIds = c.selectedChatIds - id,
                                                            selectedChatNames = c.selectedChatNames - id
                                                        )
                                                    }
                                                },
                                                label = { Text(label.take(18), maxLines = 1) },
                                                trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Olib tashlash", modifier = Modifier.size(16.dp)) }
                                            )
                                        }
                                    }
                                }
                                FilledTonalButton(
                                    onClick = { showUserPicker = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("ar_pick_users_btn")
                                ) {
                                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Foydalanuvchi tanlash (${config.selectedChatIds.size})")
                                }
                            }

                            if (config.targetFilter != "only_selected") {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Text("Chat turi", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("private" to "Shaxsiy", "groups" to "Guruhlar", "all" to "Hammasi").forEach { (k, label) ->
                                        FilterChip(
                                            selected = config.scope == k,
                                            onClick = { onUpdateConfig { it.copy(scope = k) } },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Online / Offline & Schedule Time
                item {
                    GlassCard(cornerRadius = 18.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Onlayn / Oflayn holati", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "any" to "Har doim",
                                    "offline" to "Faqat oflayn",
                                    "online" to "Faqat onlayn"
                                ).forEach { (k, label) ->
                                    FilterChip(
                                        selected = config.presenceMode == k,
                                        onClick = { onUpdateConfig { it.copy(presenceMode = k) } },
                                        leadingIcon = {
                                            Icon(
                                                when (k) {
                                                    "offline" -> Icons.Outlined.WifiOff
                                                    "online" -> Icons.Default.Circle
                                                    else -> Icons.Outlined.Schedule
                                                },
                                                contentDescription = null,
                                                tint = when {
                                                    config.presenceMode == k && k == "online" -> StatusOnline
                                                    config.presenceMode == k -> ext.accent
                                                    else -> ext.subtleText
                                                },
                                                modifier = Modifier.size(if (k == "online") 10.dp else 16.dp)
                                            )
                                        },
                                        label = { Text(label, maxLines = 1) },
                                        modifier = Modifier.testTag("ar_presence_$k")
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text("Vaqt jadvali", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = config.mode == "always",
                                    onClick = { onUpdateConfig { it.copy(mode = "always") } },
                                    label = { Text("24/7 Doimiy") }
                                )
                                FilterChip(
                                    selected = config.mode == "schedule",
                                    onClick = { onUpdateConfig { it.copy(mode = "schedule") } },
                                    label = { Text("Soat: ${String.format("%02d:00", config.startHour)}–${String.format("%02d:00", config.endHour)}") }
                                )
                            }
                            if (config.mode == "schedule") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    HourStepper(
                                        label = "Boshlanish",
                                        hour = config.startHour,
                                        onMinus = { onUpdateConfig { it.copy(startHour = (it.startHour + 23) % 24) } },
                                        onPlus = { onUpdateConfig { it.copy(startHour = (it.startHour + 1) % 24) } }
                                    )
                                    HourStepper(
                                        label = "Tugash",
                                        hour = config.endHour,
                                        onMinus = { onUpdateConfig { it.copy(endHour = (it.endHour + 23) % 24) } },
                                        onPlus = { onUpdateConfig { it.copy(endHour = (it.endHour + 1) % 24) } }
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text("Takrorlanish oralig‘i (spamdan himoya)", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1, 5, 15, 30, 60).forEach { m ->
                                    FilterChip(selected = config.cooldownMin == m, onClick = { onUpdateConfig { it.copy(cooldownMin = m) } }, label = { Text("$m daq") })
                                }
                            }
                        }
                    }
                }

                // Default Away Message
                item {
                    GlassCard(cornerRadius = 18.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text("Umumiy avtojavob matni", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Switch(checked = config.useDefaultWhenNoRule, onCheckedChange = { on -> onUpdateConfig { it.copy(useDefaultWhenNoRule = on) } })
                            }
                            OutlinedTextField(
                                value = defaultDraft,
                                onValueChange = { defaultDraft = it },
                                maxLines = 3,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = { onUpdateConfig { it.copy(defaultReply = defaultDraft.trim()) } },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.align(Alignment.End)
                            ) { Text(strings.save) }
                        }
                    }
                }

                // Rules Header
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Kalit so‘z qoidalari", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        FilledTonalButton(onClick = { showAddRule = true }, modifier = Modifier.testTag("add_rule_btn")) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Qo‘shish")
                        }
                    }
                }

                items(config.rules, key = { it.id }) { rule ->
                    GlassCard(cornerRadius = 16.dp) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(color = ext.accentSoft, shape = RoundedCornerShape(8.dp)) {
                                        Text("\"${rule.keyword}\"", color = ext.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                    Text(if (rule.exact) "Aniq" else "Ichida", fontSize = 10.sp, color = ext.subtleText)
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(rule.reply, style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = rule.enabled,
                                onCheckedChange = { on -> onUpdateConfig { c -> c.copy(rules = c.rules.map { if (it.id == rule.id) it.copy(enabled = on) else it }) } }
                            )
                            IconButton(onClick = {
                                onUpdateConfig { c -> c.copy(rules = c.rules.filterNot { it.id == rule.id }) }
                            }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = strings.delete, tint = StatusDanger)
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (logs.isNotEmpty()) {
                    item { TextButton(onClick = onClearLogs) { Text("Jurnalni tozalash", color = StatusDanger) } }
                }
                items(logs, key = { it.id }) { entry ->
                    GlassCard(cornerRadius = 14.dp) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(entry.chatName, fontWeight = FontWeight.Bold, color = ext.accent)
                                Text(formatTimeShort(entry.atSec), fontSize = 11.sp, color = ext.subtleText)
                            }
                            Text("← ${entry.incoming}", fontSize = 12.sp, color = ext.subtleText)
                            Text("→ ${entry.replySent}", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                if (logs.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                            Text("Hozircha yuborilgan avtojavoblar yo‘q", color = ext.subtleText)
                        }
                    }
                }
            }
        }
    }

    if (showUserPicker) {
        var search by remember { mutableStateOf("") }
        val pool = remember(dialogs, contacts) {
            val map = linkedMapOf<String, DialogItem>()
            (dialogs.filter { it.kind == "user" || it.kind == "group" } + contacts).forEach {
                if (it.id != "me" && !map.containsKey(it.id)) map[it.id] = it
            }
            map.values.toList()
        }
        val filtered = remember(pool, search) {
            if (search.isBlank()) pool
            else pool.filter { it.name.contains(search, ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = { showUserPicker = false },
            title = { Text("Foydalanuvchilarni tanlash") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Ism bo‘yicha qidirish") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(filtered, key = { it.id }) { item ->
                            val checked = config.selectedChatIds.contains(item.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onUpdateConfig { c ->
                                            if (checked) {
                                                c.copy(
                                                    selectedChatIds = c.selectedChatIds - item.id,
                                                    selectedChatNames = c.selectedChatNames - item.id
                                                )
                                            } else {
                                                c.copy(
                                                    selectedChatIds = c.selectedChatIds + item.id,
                                                    selectedChatNames = c.selectedChatNames + (item.id to item.name)
                                                )
                                            }
                                        }
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = checked, onCheckedChange = null)
                                Spacer(Modifier.width(8.dp))
                                UchqunAvatar(item.name, api?.photoUrl(item.id), size = 34.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(item.name, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            }
                        }
                        if (filtered.isEmpty()) {
                            item {
                                Text(
                                    "Chatlar ro‘yxati bo‘sh",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.subtleText,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { showUserPicker = false }) { Text("Tayyor (${config.selectedChatIds.size})") } }
        )
    }

    if (showAddRule) {
        AlertDialog(
            onDismissRequest = { showAddRule = false },
            title = { Text("Yangi qoida") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = newKeyword, onValueChange = { newKeyword = it }, label = { Text("Kalit so‘z (masalan: salom)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newReply, onValueChange = { newReply = it }, label = { Text("Avtojavob matni") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = newExact, onCheckedChange = { newExact = it })
                        Text("Faqat aniq mos kelganda", fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newKeyword.isNotBlank() && newReply.isNotBlank()) {
                        onUpdateConfig { it.copy(rules = listOf(AutoReplyRule(keyword = newKeyword.trim(), reply = newReply.trim(), exact = newExact)) + it.rules) }
                        newKeyword = ""; newReply = ""; newExact = false; showAddRule = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddRule = false }) { Text(strings.cancel) } }
        )
    }
}

@Composable
private fun HourStepper(label: String, hour: Int, onMinus: () -> Unit, onPlus: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = UchqunTheme.colors.subtleText)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMinus) { Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Kamaytirish") }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = UchqunTheme.colors.accentSoft,
                border = BorderStroke(0.6.dp, UchqunTheme.colors.accent.copy(alpha = 0.25f))
            ) {
                Text(
                    String.format("%02d:00", hour),
                    fontWeight = FontWeight.Bold,
                    color = UchqunTheme.colors.accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            IconButton(onClick = onPlus) { Icon(Icons.Default.AddCircleOutline, contentDescription = "Oshirish") }
        }
    }
}
