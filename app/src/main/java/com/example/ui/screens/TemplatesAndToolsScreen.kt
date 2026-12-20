package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.GlassCard
import com.example.ui.components.formatDuration
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun TemplatesScreen(
    templates: List<QuickTemplate>,
    strings: I18n.Strings,
    onBack: () -> Unit,
    onAdd: (String, String) -> Unit,
    onDelete: (String) -> Unit,
) {
    val ext = UchqunTheme.colors
    var showAdd by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    val ctx = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text("Tez shablonlar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            FilledTonalButton(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Qo‘shish")
            }
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(templates, key = { it.id }) { tpl ->
                GlassCard(cornerRadius = 18.dp, onClick = {
                    clipboard.setText(AnnotatedString(tpl.text))
                    Toast.makeText(ctx, "Nusxalandi ✓", Toast.LENGTH_SHORT).show()
                }) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tpl.title, fontWeight = FontWeight.ExtraBold, color = ext.accent)
                            Spacer(Modifier.height(3.dp))
                            Text(tpl.text, style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(onClick = { onDelete(tpl.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = strings.delete, tint = StatusDanger)
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Yangi shablon") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Qisqa nom (masalan: Manzil)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Matn") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && body.isNotBlank()) {
                        onAdd(title, body); title = ""; body = ""; showAdd = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(strings.cancel) } }
        )
    }
}

@Composable
fun SmartToolsScreen(
    autoReplyEnabled: Boolean,
    notes: List<QuickNote>,
    strings: I18n.Strings,
    onBack: () -> Unit,
    onOpenScreen: (AppScreen) -> Unit,
    onAddNote: (String, String) -> Unit,
    onDeleteNote: (String) -> Unit,
) {
    val ext = UchqunTheme.colors
    val clipboard = LocalClipboardManager.current
    val ctx = LocalContext.current

    var styleInput by remember { mutableStateOf("Uchqun Super") }
    var noteTitle by remember { mutableStateOf("") }
    var noteBody by remember { mutableStateOf("") }

    // Real Pomodoro Focus Timer
    var timerSec by remember { mutableStateOf(25 * 60) }
    var timerRunning by remember { mutableStateOf(false) }
    LaunchedEffect(timerRunning) {
        while (timerRunning && timerSec > 0) {
            delay(1000L)
            timerSec--
        }
        if (timerSec == 0) timerRunning = false
    }

    // Mini Calculator
    var expr by remember { mutableStateOf("") }
    val calcResult = remember(expr) { evalSimpleMath(expr) }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Column {
                Text("Uchqun Super Hub", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Text("Telegramda yo‘q aqlli asboblar", fontSize = 11.sp, color = ext.accent, fontWeight = FontWeight.SemiBold)
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Quick Power Grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(cornerRadius = 22.dp, glow = autoReplyEnabled, onClick = { onOpenScreen(AppScreen.AutoReply) }, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.SmartToy, contentDescription = null, tint = StatusAutoReply, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Avtojavob", fontWeight = FontWeight.ExtraBold)
                        Text(if (autoReplyEnabled) "Faol" else "O‘chiq", fontSize = 11.sp, color = if (autoReplyEnabled) StatusAutoReply else ext.subtleText)
                    }
                }
                GlassCard(cornerRadius = 22.dp, onClick = { onOpenScreen(AppScreen.Templates) }, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = ext.accent, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Shablonlar", fontWeight = FontWeight.ExtraBold)
                        Text("Tez javoblar", fontSize = 11.sp, color = ext.subtleText)
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(cornerRadius = 22.dp, onClick = { onOpenScreen(AppScreen.Music) }, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = StatusPremium, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Musiqa", fontWeight = FontWeight.ExtraBold)
                        Text("Bot & Saqlangan", fontSize = 11.sp, color = ext.subtleText)
                    }
                }
                GlassCard(cornerRadius = 22.dp, onClick = { onOpenScreen(AppScreen.Appearance) }, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = StatusGhost, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Dizayn", fontWeight = FontWeight.ExtraBold)
                        Text("Mavzu & Shrift", fontSize = 11.sp, color = ext.subtleText)
                    }
                }
            }

            // Stylish Font Generator
            GlassCard(cornerRadius = 22.dp, strong = true) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("✨ Chiroyli shrift generatori", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = styleInput,
                        onValueChange = { styleInput = it },
                        placeholder = { Text("Matn kiriting...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FancyStyle.entries.filter { it != FancyStyle.NORMAL }.forEach { st ->
                            val out = TextStyler.apply(styleInput, st)
                            Surface(
                                onClick = {
                                    clipboard.setText(AnnotatedString(out))
                                    Toast.makeText(ctx, "Nusxalandi ✓", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = ext.glassSurfaceElevated,
                                border = BorderStroke(1.dp, ext.glassBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(out, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                                    Text(st.label, fontSize = 10.sp, color = ext.accent, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Pomodoro Focus Timer
            GlassCard(cornerRadius = 22.dp, glow = timerRunning) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("⏱ Fokus taymer", fontWeight = FontWeight.ExtraBold)
                        Text(formatDuration(timerSec), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = ext.accent)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalIconButton(onClick = { timerRunning = !timerRunning }) {
                            Icon(if (timerRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Toggle timer")
                        }
                        FilledTonalIconButton(onClick = { timerRunning = false; timerSec = 25 * 60 }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset")
                        }
                    }
                }
            }

            // Instant Calculator
            GlassCard(cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🧮 Tez kalkulyator", fontWeight = FontWeight.ExtraBold)
                    OutlinedTextField(
                        value = expr,
                        onValueChange = { expr = it.filter { ch -> ch in "0123456789+-*/.() " } },
                        placeholder = { Text("125000 * 12") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (calcResult != null) {
                        Text("= $calcResult", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = ext.accent)
                    }
                }
            }

            // Quick Notes
            GlassCard(cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("📝 Shaxsiy eslatmalar", fontWeight = FontWeight.ExtraBold)
                    OutlinedTextField(value = noteTitle, onValueChange = { noteTitle = it }, placeholder = { Text("Sarlavha") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = noteBody, onValueChange = { noteBody = it }, placeholder = { Text("Eslatma matni...") }, maxLines = 3, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (noteBody.isNotBlank() || noteTitle.isNotBlank()) {
                                onAddNote(noteTitle.ifBlank { "Eslatma" }, noteBody)
                                noteTitle = ""; noteBody = ""
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) { Text(strings.save) }
                    notes.forEach { n ->
                        Surface(shape = RoundedCornerShape(14.dp), color = ext.glassSurfaceElevated, modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(n.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(n.body, fontSize = 12.sp, color = ext.subtleText)
                                }
                                IconButton(onClick = { onDeleteNote(n.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = strings.delete, tint = StatusDanger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun evalSimpleMath(input: String): String? {
    val s = input.replace(" ", "")
    if (s.isEmpty()) return null
    return runCatching {
        val parser = object {
            var idx = 0
            fun parseExpr(): Double {
                var x = parseTerm()
                while (idx < s.length) {
                    when (s[idx]) {
                        '+' -> { idx++; x += parseTerm() }
                        '-' -> { idx++; x -= parseTerm() }
                        else -> break
                    }
                }
                return x
            }
            fun parseTerm(): Double {
                var x = parseFactor()
                while (idx < s.length) {
                    when (s[idx]) {
                        '*' -> { idx++; x *= parseFactor() }
                        '/' -> { idx++; x /= parseFactor() }
                        else -> break
                    }
                }
                return x
            }
            fun parseFactor(): Double {
                if (idx < s.length && s[idx] == '+') { idx++; return parseFactor() }
                if (idx < s.length && s[idx] == '-') { idx++; return -parseFactor() }
                if (idx < s.length && s[idx] == '(') {
                    idx++
                    val v = parseExpr()
                    if (idx < s.length && s[idx] == ')') idx++
                    return v
                }
                val start = idx
                while (idx < s.length && (s[idx].isDigit() || s[idx] == '.')) idx++
                return s.substring(start, idx).toDouble()
            }
        }
        val res = parser.parseExpr()
        if (parser.idx != s.length || res.isNaN() || res.isInfinite()) null
        else if (res % 1.0 == 0.0) res.toLong().toString()
        else String.format("%.4f", res).trimEnd('0').trimEnd('.')
    }.getOrNull()
}
