package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.MainUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.UchqunAvatar
import com.example.ui.theme.*

@Composable
fun SettingsHomeContent(
    state: MainUiState,
    strings: I18n.Strings,
    api: UchqunApiClient,
    autoReplyEnabled: Boolean,
    autoReplyLogsCount: Int,
    templatesCount: Int,
    notesCount: Int,
    onOpenScreen: (AppScreen) -> Unit,
    onToggleGhost: () -> Unit,
    onLockApp: () -> Unit,
    bottomPadding: Dp,
) {
    val ext = UchqunTheme.colors
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp).padding(top = 12.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(strings.settings, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)

        // Hero Me Card
        GlassCard(
            cornerRadius = 26.dp,
            strong = true,
            glow = true,
            borderBrush = ext.accentGradient,
            onClick = { onOpenScreen(AppScreen.Profile("me", state.me.name, isSelf = true)) }
        ) {
            Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                UchqunAvatar(
                    name = state.me.name.ifBlank { strings.appName },
                    photoUrl = api.photoUrl("me"),
                    size = 66.dp,
                    ringBrush = ext.accentGradient
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f).then(if (state.prefs.hideMine) Modifier.blur(6.dp) else Modifier)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(state.me.name.ifBlank { "Account" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        if (state.me.premium) Icon(Icons.Default.Star, contentDescription = "Premium", tint = StatusPremium, modifier = Modifier.size(18.dp))
                    }
                    if (state.me.username.isNotBlank()) Text("@${state.me.username}", color = ext.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    if (state.me.phone.isNotBlank()) Text("+${state.me.phone.trimStart('+')}", color = ext.subtleText, fontSize = 12.sp)
                }
                Icon(Icons.Default.Edit, contentDescription = strings.editProfile, tint = ext.accent)
            }
        }

        // Uchqun Exclusive Super Features
        GlassCard(cornerRadius = 24.dp, strong = true) {
            SettingsRow(
                Icons.Default.SmartToy, StatusAutoReply,
                "Avtojavob",
                if (autoReplyEnabled) "Faol • $autoReplyLogsCount ta yuborilgan" else "O‘chiq • Qoidalarni sozlang"
            ) { onOpenScreen(AppScreen.AutoReply) }
            HorizontalDivider(color = ext.glassBorder)
            SettingsRow(Icons.Default.Bolt, ext.accent, "Tez javob shablonlari", "$templatesCount ta shablon") { onOpenScreen(AppScreen.Templates) }
            HorizontalDivider(color = ext.glassBorder)
            SettingsRow(Icons.Default.AutoFixHigh, StatusPremium, "Uchqun Super Hub", "Shriftlar, taymer, kalkulyator, $notesCount eslatma") { onOpenScreen(AppScreen.SmartTools) }
            HorizontalDivider(color = ext.glassBorder)
            SettingsRow(Icons.Rounded.AutoAwesome, StatusGhost, strings.ghostOn, trailing = {
                Switch(checked = state.ghostMode, onCheckedChange = { onToggleGhost() })
            }) { onToggleGhost() }
        }

        // Look & Media
        GlassCard(cornerRadius = 24.dp) {
            SettingsRow(Icons.Default.Palette, ext.accent, strings.appearance, "Mavzu, 6 urg‘u rangi, 4 shrift, naqshlar") { onOpenScreen(AppScreen.Appearance) }
            HorizontalDivider(color = ext.glassBorder)
            SettingsRow(Icons.Default.Tune, Color(0xFF8B5CF6), strings.extraSettings) { onOpenScreen(AppScreen.ExtraSettings) }
            HorizontalDivider(color = ext.glassBorder)
            SettingsRow(Icons.Default.MusicNote, Color(0xFFE11D48), strings.music) { onOpenScreen(AppScreen.Music) }
        }

        // Privacy & Business
        GlassCard(cornerRadius = 24.dp) {
            SettingsRow(Icons.Default.Security, StatusOnline, strings.privacy) { onOpenScreen(AppScreen.Privacy) }
            HorizontalDivider(color = ext.glassBorder)
            SettingsRow(Icons.Default.Devices, Color(0xFF0284C7), strings.devices) { onOpenScreen(AppScreen.Devices) }
            HorizontalDivider(color = ext.glassBorder)
            SettingsRow(Icons.Default.BusinessCenter, Color(0xFFEA580C), strings.business) { onOpenScreen(AppScreen.Business) }
            if (state.prefs.pinHash.isNotEmpty()) {
                HorizontalDivider(color = ext.glassBorder)
                SettingsRow(Icons.Default.Lock, StatusWarning, strings.appLock) { onLockApp() }
            }
        }

        if (state.isAdmin) {
            GlassCard(cornerRadius = 24.dp) {
                SettingsRow(Icons.Default.Campaign, Color(0xFFEA580C), strings.ownerAds) { onOpenScreen(AppScreen.OwnerAds) }
                HorizontalDivider(color = ext.glassBorder)
                SettingsRow(Icons.Default.Analytics, Color(0xFF0D9488), strings.ownerLogs) { onOpenScreen(AppScreen.OwnerLogins) }
            }
        }

        GlassCard(cornerRadius = 24.dp) {
            SettingsRow(Icons.Default.Info, ext.subtleText, strings.about) { onOpenScreen(AppScreen.About) }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = RoundedCornerShape(13.dp), color = tint.copy(alpha = 0.16f), modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp)) }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.labelSmall, color = UchqunTheme.colors.subtleText)
        }
        if (trailing != null) trailing()
        else Icon(Icons.Default.ChevronRight, contentDescription = null, tint = UchqunTheme.colors.subtleText)
    }
}

@Composable
fun AppearanceScreen(
    prefs: AppPrefs,
    strings: I18n.Strings,
    onBack: () -> Unit,
    onLangChange: (String) -> Unit,
    onThemeChange: (String) -> Unit,
    onAccentChange: (String) -> Unit,
    onFontChange: (String) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onWallpaperChange: (String) -> Unit,
    onPickCustomWallpaper: () -> Unit,
) {
    val ext = UchqunTheme.colors
    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text(strings.appearance, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            GlassCard(cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Til / Language / Язык", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("uz" to "O‘zbek", "ru" to "Русский", "en" to "English").forEach { (k, label) ->
                            FilterChip(selected = prefs.lang == k, onClick = { onLangChange(k) }, label = { Text(label) })
                        }
                    }
                }
            }
            GlassCard(cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(strings.theme, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("system" to strings.themeSystem, "light" to strings.themeLight, "dark" to strings.themeDark).forEach { (k, label) ->
                            FilterChip(selected = prefs.themeMode == k, onClick = { onThemeChange(k) }, label = { Text(label) })
                        }
                    }
                }
            }
            GlassCard(cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(strings.accentColor, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AccentOption.entries.forEach { opt ->
                            val sel = prefs.accent == opt.key
                            Box(
                                modifier = Modifier.size(42.dp).clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(opt.color, opt.secondary)))
                                    .border(if (sel) 3.dp else 0.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                                    .clickable { onAccentChange(opt.key) }
                                    .testTag("accent_${opt.key}")
                            )
                        }
                    }
                }
            }
            GlassCard(cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(strings.fontLabel, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FontOption.entries.forEach { f ->
                            FilterChip(selected = prefs.font == f.key, onClick = { onFontChange(f.key) }, label = { Text(f.label) })
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("${strings.fontSizeLabel}: ${prefs.fontSizeSp.toInt()}sp", style = MaterialTheme.typography.labelLarge)
                    Slider(value = prefs.fontSizeSp, onValueChange = onFontSizeChange, valueRange = 13.5f..20f)
                }
            }
            GlassCard(cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(strings.wallpaper, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    val wps = listOf("aurora" to "Aurora", "day" to "Day Silk", "plain" to "Obsidian", "suzani" to "Suzani", "atlas" to "Atlas", "islimi" to "Islimi", "doppi" to "Doppi")
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        wps.forEach { (k, label) ->
                            FilterChip(selected = prefs.wallpaper == k, onClick = { onWallpaperChange(k) }, label = { Text(label) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(onClick = onPickCustomWallpaper) {
                        Icon(Icons.Default.Photo, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.customPhoto)
                    }
                }
            }
            GlassCard(cornerRadius = 22.dp, glow = true) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.clip(RoundedCornerShape(18.dp)).background(ext.bubbleIn).padding(12.dp)) {
                        Text("Salom! Yangi Uchqun dizayni juda zo‘r chiqdi ✨", color = ext.bubbleInContent, style = MaterialTheme.typography.bodyLarge)
                    }
                    Box(modifier = Modifier.align(Alignment.End).clip(RoundedCornerShape(18.dp)).background(ext.bubbleOutGradient).padding(12.dp)) {
                        Text("Ha, haqiqiy premium obsidian-glass! ⚡", color = Color.White, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun ExtraSettingsScreen(
    prefs: AppPrefs,
    strings: I18n.Strings,
    onBack: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onRequestSetPin: () -> Unit,
    onRemovePin: () -> Unit,
    onSetHiddenPass: (String?) -> Unit,
) {
    val ext = UchqunTheme.colors
    var hiddenPassDialog by remember { mutableStateOf(false) }
    var passInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text(strings.extraSettings, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(cornerRadius = 22.dp) {
                val toggles = listOf(
                    Triple("edited", "Tahrirlangan belgisi", prefs.showEdited),
                    Triple("deleted", "O‘chirilgan xabarlar (Anti-delete)", prefs.showDeleted),
                    Triple("pinbar", "Mahkamlangan xabar paneli", prefs.showPinBar),
                    Triple("musicbar", "Musiqa mini-pleyer paneli", prefs.showMusicBar),
                    Triple("sound", "Bildirishnoma ovozi", prefs.soundEnabled),
                    Triple("preview", "Xabar matnini ko‘rsatish", prefs.previewEnabled),
                    Triple("compact", "Ixcham chatlar ro‘yxati", prefs.compactMode),
                    Triple("calm", "Sokin animatsiya rejimi", prefs.calmMode),
                    Triple("saver", "Trafik tejash rejimi", prefs.dataSaver),
                    Triple("hidemine", "Profil ma‘lumotlarini xiralashtirish", prefs.hideMine),
                    Triple("autolock", "1 daqiqadan so‘ng avto-qulflash", prefs.autoLockEnabled),
                )
                toggles.forEachIndexed { idx, (key, label, value) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onToggle(key, !value) }.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = value, onCheckedChange = { onToggle(key, it) })
                    }
                    if (idx < toggles.lastIndex) HorizontalDivider(color = ext.glassBorder)
                }
            }

            GlassCard(cornerRadius = 22.dp) {
                SettingsRow(Icons.Default.Pin, ext.accent, if (prefs.pinHash.isEmpty()) strings.setPin else strings.removePin) {
                    if (prefs.pinHash.isEmpty()) onRequestSetPin() else onRemovePin()
                }
                HorizontalDivider(color = ext.glassBorder)
                SettingsRow(Icons.Default.VisibilityOff, StatusGhost, strings.hiddenPassword) { hiddenPassDialog = true }
            }
        }
    }

    if (hiddenPassDialog) {
        AlertDialog(
            onDismissRequest = { hiddenPassDialog = false },
            title = { Text(strings.hiddenPassword) },
            text = {
                OutlinedTextField(value = passInput, onValueChange = { passInput = it }, placeholder = { Text(strings.passwordHint) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                TextButton(onClick = { onSetHiddenPass(passInput.ifBlank { null }); passInput = ""; hiddenPassDialog = false }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { hiddenPassDialog = false }) { Text(strings.cancel) } }
        )
    }
}

@Composable
fun AboutScreen(
    strings: I18n.Strings,
    onBack: () -> Unit,
    onLogout: () -> Unit,
) {
    val ext = UchqunTheme.colors
    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text(strings.about, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(36.dp))
        Box(
            modifier = Modifier.size(92.dp).clip(RoundedCornerShape(28.dp)).background(ext.accentGradient),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(52.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text("Uchqun", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.ExtraBold)
        Text("v2.0 • Next-Gen Android", color = ext.accent, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        GlassCard(cornerRadius = 22.dp, strong = true, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Muallif: @nodirbekofficcial", fontWeight = FontWeight.Bold)
                Text("Tezkor, nafis obsidian-glass dizaynli Telegram mijoz. Avtojavob, shablonlar, shrift generatori, fokus taymer, musiqa pleyeri va Sharpa rejimi bilan.", style = MaterialTheme.typography.bodySmall, color = ext.subtleText)
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = StatusDanger),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("logout_btn")
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(strings.logout, fontWeight = FontWeight.ExtraBold)
        }
    }
}
