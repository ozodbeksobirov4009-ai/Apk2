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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AutoReplyConfig
import com.example.data.AutoReplyLogEntry
import com.example.data.AutoReplyRule
import com.example.data.I18n
import com.example.ui.components.GlassCard
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.StatusAutoReply
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.UchqunTheme

@Composable
fun AutoReplyScreen(
    config: AutoReplyConfig,
    logs: List<AutoReplyLogEntry>,
    strings: I18n.Strings,
    onBack: () -> Unit,
    onUpdateConfig: ((AutoReplyConfig) -> AutoReplyConfig) -> Unit,
    onClearLogs: () -> Unit,
    onOpenBusiness: () -> Unit,
) {
    val ext = UchqunTheme.colors
    var showAddRule by remember { mutableStateOf(false) }
    var newKeyword by remember { mutableStateOf("") }
    var newReply by remember { mutableStateOf("") }
    var newExact by remember { mutableStateOf(false) }
    var defaultDraft by remember(config.defaultReply) { mutableStateOf(config.defaultReply) }
    var tab by remember { mutableStateOf(0) } // 0 = rules & settings, 1 = logs

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Column(modifier = Modifier.weight(1f)) {
                Text("Avtojavob", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Text(
                    if (config.enabled) "Faol • ${config.rules.count { it.enabled }} qoida" else "O‘chiq",
                    fontSize = 11.sp,
                    color = if (config.enabled) StatusAutoReply else ext.subtleText,
                    fontWeight = FontWeight.SemiBold
                )
            }
            TextButton(onClick = onOpenBusiness) { Text("Business", fontWeight = FontWeight.Bold) }
        }

        // Tabs
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("Sozlama & Qoidalar") })
            FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("Jurnal (${logs.size})") })
        }

        if (tab == 0) {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Hero Master Switch
                item {
                    GlassCard(
                        cornerRadius = 26.dp,
                        strong = true,
                        glow = config.enabled,
                        borderBrush = if (config.enabled) androidx.compose.ui.graphics.Brush.linearGradient(listOf(StatusAutoReply, ext.accent)) else null
                    ) {
                        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(52.dp).clip(CircleShape)
                                    .background(if (config.enabled) StatusAutoReply.copy(alpha = 0.22f) else ext.accentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.SmartToy, contentDescription = null, tint = if (config.enabled) StatusAutoReply else ext.subtleText, modifier = Modifier.size(28.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Aqlli avtojavob", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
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

                // Scope, Mode, Cooldown
                item {
                    GlassCard(cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Kimga javob berilsin?", fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("private" to "Shaxsiy", "groups" to "Guruhlar", "all" to "Hammasi").forEach { (k, label) ->
                                    FilterChip(
                                        selected = config.scope == k,
                                        onClick = { onUpdateConfig { it.copy(scope = k) } },
                                        label = { Text(label) }
                                    )
                                }
                            }
                            HorizontalDivider(color = ext.glassBorder)
                            Text("Vaqt rejimi", fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = config.mode == "always", onClick = { onUpdateConfig { it.copy(mode = "always") } }, label = { Text("Doimiy") })
                                FilterChip(selected = config.mode == "schedule", onClick = { onUpdateConfig { it.copy(mode = "schedule") } }, label = { Text("Jadval (${config.startHour}:00–${config.endHour}:00)") })
                            }
                            if (config.mode == "schedule") {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Boshlanish: ${config.startHour}:00", fontSize = 12.sp)
                                    IconButton(onClick = { onUpdateConfig { it.copy(startHour = (it.startHour + 1) % 24) } }) { Icon(Icons.Default.Add, contentDescription = null) }
                                    Text("Tugash: ${config.endHour}:00", fontSize = 12.sp)
                                    IconButton(onClick = { onUpdateConfig { it.copy(endHour = (it.endHour + 1) % 24) } }) { Icon(Icons.Default.Add, contentDescription = null) }
                                }
                            }
                            HorizontalDivider(color = ext.glassBorder)
                            Text("Takrorlanish oralig‘i (spamdan himoya)", fontWeight = FontWeight.Bold)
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
                    GlassCard(cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text("Umumiy avtojavob matni", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Switch(checked = config.useDefaultWhenNoRule, onCheckedChange = { on -> onUpdateConfig { it.copy(useDefaultWhenNoRule = on) } })
                            }
                            OutlinedTextField(
                                value = defaultDraft,
                                onValueChange = { defaultDraft = it },
                                maxLines = 3,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = { onUpdateConfig { it.copy(defaultReply = defaultDraft.trim()) } },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.align(Alignment.End)
                            ) { Text(strings.save) }
                        }
                    }
                }

                // Rules Header
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Kalit so‘z qoidalari", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        FilledTonalButton(onClick = { showAddRule = true }, modifier = Modifier.testTag("add_rule_btn")) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Qo‘shish")
                        }
                    }
                }

                items(config.rules, key = { it.id }) { rule ->
                    GlassCard(cornerRadius = 18.dp) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(color = ext.accentSoft, shape = RoundedCornerShape(8.dp)) {
                                        Text("\"${rule.keyword}\"", color = ext.accent, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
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
                    item {
                        TextButton(onClick = onClearLogs) { Text("Jurnalni tozalash", color = StatusDanger) }
                    }
                }
                items(logs, key = { it.id }) { entry ->
                    GlassCard(cornerRadius = 16.dp) {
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
                        Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                            Text("Hozircha yuborilgan avtojavoblar yo‘q", color = ext.subtleText)
                        }
                    }
                }
            }
        }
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
