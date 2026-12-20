package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.GlassCard
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.UchqunTheme
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun ChannelManageScreen(
    chatId: String,
    title: String,
    api: UchqunApiClient,
    strings: I18n.Strings,
    onBack: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val ext = UchqunTheme.colors
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var settings by remember { mutableStateOf(ChannelSettings()) }
    var discussion by remember { mutableStateOf(DiscussionInfo()) }

    fun reload() {
        scope.launch {
            runCatching { api.getChannelSettings(chatId) }.onSuccess { settings = it }
            runCatching { api.getDiscussion(chatId) }.onSuccess { discussion = it }
        }
    }

    LaunchedEffect(chatId) { reload() }

    fun doAction(payload: JSONObject) {
        scope.launch {
            runCatching { api.manageChannel(chatId, payload) }
                .onSuccess {
                    onMessage(it.optString("text").ifBlank { "✓" })
                    reload()
                }
                .onFailure { onMessage(it.message ?: "Error") }
        }
    }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Column {
                Text(strings.channelManage, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(title, style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Taklif havolasi", fontWeight = FontWeight.Bold)
                    if (settings.link.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(settings.link, modifier = Modifier.weight(1f), color = ext.accent, style = MaterialTheme.typography.bodySmall)
                            IconButton(onClick = { clipboard.setText(AnnotatedString(settings.link)); onMessage("✓ Copied") }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = strings.copy)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "∞", 1 to "1x", 10 to "10x", 100 to "100x").forEach { (limit, label) ->
                            FilledTonalButton(onClick = {
                                doAction(JSONObject().put("do", "invite").put("limit", limit))
                            }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text(label) }
                        }
                    }
                }
            }

            GlassCard(cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Nusxalashni taqiqlash", modifier = Modifier.weight(1f))
                        Switch(checked = settings.noForwards, onCheckedChange = {
                            settings = settings.copy(noForwards = it)
                            doAction(JSONObject().put("do", "noforwards").put("on", it))
                        })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Avto-tarjima", modifier = Modifier.weight(1f))
                        Switch(checked = settings.autoTranslate, onCheckedChange = {
                            settings = settings.copy(autoTranslate = it)
                            doAction(JSONObject().put("do", "translate").put("on", it))
                        })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Direct xabarlar", modifier = Modifier.weight(1f))
                        Switch(checked = settings.directMessages, onCheckedChange = {
                            settings = settings.copy(directMessages = it)
                            doAction(JSONObject().put("do", "direct").put("on", it))
                        })
                    }
                }
            }

            GlassCard(cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Muhokama guruhi", fontWeight = FontWeight.Bold)
                    Text(discussion.currentName ?: "Ulanmagan", color = ext.subtleText, style = MaterialTheme.typography.bodySmall)
                    discussion.candidates.take(5).forEach { grp ->
                        TextButton(onClick = {
                            doAction(JSONObject().put("do", "discussion").put("group", grp.id))
                        }) { Text("Ulash: ${grp.name}") }
                    }
                }
            }

            GlassCard(cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Xavfli hudud", fontWeight = FontWeight.Bold, color = StatusDanger)
                    Button(
                        onClick = { doAction(JSONObject().put("do", "clear")) },
                        colors = ButtonDefaults.buttonColors(containerColor = StatusDanger),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.clearHistory)
                    }
                }
            }
        }
    }
}
