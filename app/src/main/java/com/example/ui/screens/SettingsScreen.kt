package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.MainUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.UchqunAvatar
import com.example.ui.theme.*

import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage

@Composable
fun SettingsHomeContent(
    state: MainUiState,
    strings: I18n.Strings,
    api: UchqunApiClient,
    autoReplyEnabled: Boolean,
    autoReplyLogsCount: Int,
    templatesCount: Int,
    onOpenScreen: (AppScreen) -> Unit,
    onToggleGhost: () -> Unit,
    onLockApp: () -> Unit,
    onOpenSavedMessages: () -> Unit = {},
    onToggleSetting: (String, Boolean) -> Unit = { _, _ -> },
    onLangChange: (String) -> Unit = {},
    onClearCache: () -> Unit = {},
    onLogout: () -> Unit = {},
) {
    val ext = UchqunTheme.colors
    var showPhotoLightbox by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showStorageDialog by remember { mutableStateOf(false) }
    var showLangDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val langLabel = when (state.prefs.lang) {
        "ru" -> "Русский"
        "en" -> "English"
        else -> "O‘zbek"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = strings.settings,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        // Clean Profile Header Card (tap avatar for full-size zoom)
        GlassCard(
            cornerRadius = 18.dp,
            onClick = { onOpenScreen(AppScreen.Profile("me", state.me.name, isSelf = true)) }
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { showPhotoLightbox = true }
                        .testTag("settings_avatar_zoom")
                ) {
                    UchqunAvatar(
                        name = state.me.name.ifBlank { strings.appName },
                        photoUrl = api.photoUrl("me"),
                        size = 62.dp,
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f).then(if (state.prefs.hideMine) Modifier.blur(6.dp) else Modifier)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(state.me.name.ifBlank { "Hisob" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (state.me.premium) Icon(Icons.Default.Star, contentDescription = "Premium", tint = StatusPremium, modifier = Modifier.size(16.dp))
                    }
                    if (state.me.username.isNotBlank()) Text("@${state.me.username}", color = ext.accent, fontSize = 13.sp)
                    if (state.me.phone.isNotBlank()) Text("+${state.me.phone.trimStart('+')}", color = ext.subtleText, fontSize = 12.sp)
                }
                Icon(Icons.Outlined.Edit, contentDescription = strings.editProfile, tint = ext.subtleText)
            }
        }

        // Quick Shortcut: Saved Messages
        GlassCard(cornerRadius = 16.dp) {
            SettingsRow(
                icon = Icons.Outlined.BookmarkBorder,
                tint = Color(0xFF2563EB),
                title = strings.savedMessages,
                subtitle = "O‘zingizga saqlangan xabar va fayllar"
            ) { onOpenSavedMessages() }
        }

        // Messaging & Smart Tools
        Text(
            text = "Xabar almashish",
            style = MaterialTheme.typography.labelLarge,
            color = ext.accent,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
        GlassCard(cornerRadius = 16.dp) {
            SettingsRow(
                icon = Icons.Outlined.SmartToy,
                tint = StatusAutoReply,
                title = "Avtojavob",
                subtitle = if (autoReplyEnabled) "Faol • $autoReplyLogsCount ta yuborilgan" else "O‘chiq"
            ) { onOpenScreen(AppScreen.AutoReply) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
            SettingsRow(
                icon = Icons.Outlined.Bolt,
                tint = ext.accent,
                title = "Tez javoblar",
                subtitle = "$templatesCount ta shablon"
            ) { onOpenScreen(AppScreen.Templates) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
            SettingsRow(
                icon = Icons.Outlined.VisibilityOff,
                tint = StatusGhost,
                title = strings.ghostOn,
                subtitle = "O‘qilganlik belgisini yashirish",
                trailing = { Switch(checked = state.ghostMode, onCheckedChange = { onToggleGhost() }) }
            ) { onToggleGhost() }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
            SettingsRow(Icons.Outlined.MusicNote, Color(0xFFE11D48), strings.music, "Qidirish va saqlangan qo‘shiqlar") { onOpenScreen(AppScreen.Music) }
        }

        // Complete Telegram-style Settings
        Text(
            text = "Sozlamalar",
            style = MaterialTheme.typography.labelLarge,
            color = ext.accent,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
        GlassCard(cornerRadius = 16.dp) {
            SettingsRow(
                icon = Icons.Outlined.Notifications,
                tint = Color(0xFFEF4444),
                title = "Bildirishnomalar va ovozlar",
                subtitle = if (state.prefs.soundEnabled) "Ovoz yoqilgan" else "Ovozsiz"
            ) { showNotificationsDialog = true }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
            SettingsRow(
                icon = Icons.Outlined.Security,
                tint = StatusOnline,
                title = strings.privacy,
                subtitle = "Oxirgi faollik, qo‘ng‘iroqlar, 2FA"
            ) { onOpenScreen(AppScreen.Privacy) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
            SettingsRow(
                icon = Icons.Outlined.Block,
                tint = StatusDanger,
                title = "Bloklangan foydalanuvchilar",
                subtitle = "Bloklangan hisoblar ro‘yxati"
            ) { onOpenScreen(AppScreen.Blocked) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
            SettingsRow(
                icon = Icons.Outlined.Language,
                tint = Color(0xFF0EA5E9),
                title = "Ulangan saytlar",
                subtitle = "Faol veb-avtorizatsiyalar"
            ) { onOpenScreen(AppScreen.Websites) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
            SettingsRow(
                icon = Icons.Outlined.DataUsage,
                tint = Color(0xFF10B981),
                title = "Ma’lumotlar va xotira",
                subtitle = if (state.prefs.dataSaver) "Trafik tejash yoqilgan" else "Kesh va media yuklash"
            ) { showStorageDialog = true }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
            SettingsRow(
                icon = Icons.Outlined.Palette,
                tint = ext.accent,
                title = "Chat sozlamalari",
                subtitle = "Mavzu, rang, shrift va fon"
            ) { onOpenScreen(AppScreen.Appearance) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
            SettingsRow(
                icon = Icons.Outlined.Tune,
                tint = Color(0xFF6366F1),
                title = strings.extraSettings,
                subtitle = "PIN kod, yashirin chatlar, ixcham rejim"
            ) { onOpenScreen(AppScreen.ExtraSettings) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
            SettingsRow(
                icon = Icons.Outlined.Devices,
                tint = Color(0xFF0284C7),
                title = strings.devices,
                subtitle = "Faol seanslar va qurilmalar"
            ) { onOpenScreen(AppScreen.Devices) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
            SettingsRow(
                icon = Icons.Outlined.BusinessCenter,
                tint = Color(0xFFD97706),
                title = strings.business,
                subtitle = "Ish vaqti, manzil, biznes xabarlar"
            ) { onOpenScreen(AppScreen.Business) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
            SettingsRow(
                icon = Icons.Outlined.Translate,
                tint = Color(0xFF8B5CF6),
                title = "Til",
                subtitle = langLabel
            ) { showLangDialog = true }
            if (state.prefs.pinHash.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
                SettingsRow(Icons.Outlined.Lock, StatusWarning, strings.appLock, "Ilovani hozir qulflash") { onLockApp() }
            }
        }

        if (state.isAdmin) {
            GlassCard(cornerRadius = 16.dp) {
                SettingsRow(Icons.Outlined.Campaign, Color(0xFFD97706), strings.ownerAds) { onOpenScreen(AppScreen.OwnerAds) }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
                SettingsRow(Icons.Outlined.Analytics, Color(0xFF0D9488), strings.ownerLogs) { onOpenScreen(AppScreen.OwnerLogins) }
            }
        }

        GlassCard(cornerRadius = 16.dp) {
            SettingsRow(Icons.Outlined.Info, ext.subtleText, strings.about, "Uchqun haqida") { onOpenScreen(AppScreen.About) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
            SettingsRow(Icons.AutoMirrored.Filled.Logout, StatusDanger, strings.logout, "Hisobdan chiqish") { showLogoutDialog = true }
        }
    }

    if (showPhotoLightbox) {
        Dialog(
            onDismissRequest = { showPhotoLightbox = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = api.photoUrl("me", big = true),
                    contentDescription = state.me.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { showPhotoLightbox = false },
                    modifier = Modifier.align(Alignment.TopEnd).safeDrawingPadding().padding(12.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = strings.close, tint = Color.White)
                }
            }
        }
    }

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            title = { Text("Bildirishnomalar va ovozlar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onToggleSetting("sound", !state.prefs.soundEnabled) }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Bildirishnoma ovozi", modifier = Modifier.weight(1f))
                        Switch(checked = state.prefs.soundEnabled, onCheckedChange = { onToggleSetting("sound", it) })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onToggleSetting("preview", !state.prefs.previewEnabled) }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Xabar matnini ko‘rsatish", modifier = Modifier.weight(1f))
                        Switch(checked = state.prefs.previewEnabled, onCheckedChange = { onToggleSetting("preview", it) })
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showNotificationsDialog = false }) { Text(strings.close) } }
        )
    }

    if (showStorageDialog) {
        AlertDialog(
            onDismissRequest = { showStorageDialog = false },
            title = { Text("Ma’lumotlar va xotira") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onToggleSetting("saver", !state.prefs.dataSaver) }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Trafik tejash rejimi", fontWeight = FontWeight.Medium)
                            Text("Media sifatini pasaytirish", style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                        }
                        Switch(checked = state.prefs.dataSaver, onCheckedChange = { onToggleSetting("saver", it) })
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    FilledTonalButton(
                        onClick = { onClearCache(); showStorageDialog = false },
                        modifier = Modifier.fillMaxWidth().testTag("clear_cache_btn")
                    ) {
                        Icon(Icons.Outlined.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Rasm keshini tozalash")
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showStorageDialog = false }) { Text(strings.close) } }
        )
    }

    if (showLangDialog) {
        AlertDialog(
            onDismissRequest = { showLangDialog = false },
            title = { Text("Tilni tanlang") },
            text = {
                Column {
                    listOf("uz" to "O‘zbek", "ru" to "Русский", "en" to "English").forEach { (code, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onLangChange(code); showLangDialog = false }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = state.prefs.lang == code, onClick = { onLangChange(code); showLangDialog = false })
                            Spacer(Modifier.width(8.dp))
                            Text(name, fontWeight = if (state.prefs.lang == code) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLangDialog = false }) { Text(strings.close) } }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(strings.logout) },
            text = { Text("Hisobingizdan chiqmoqchimisiz?") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text(strings.logout, color = StatusDanger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showLogoutDialog = false }) { Text(strings.cancel) } }
        )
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
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = UchqunTheme.colors.subtleText)
            }
        }
        if (trailing != null) trailing()
        else Icon(Icons.Default.ChevronRight, contentDescription = null, tint = UchqunTheme.colors.subtleText, modifier = Modifier.size(20.dp))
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text(strings.appearance, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.6.dp)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Live chat preview
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (ext.isDark) Color(0xFF0C1015) else Color(0xFFE9EEF4),
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 4.dp))
                            .background(ext.bubbleIn)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("Salom! Qalaysiz?", color = ext.bubbleInContent, style = MaterialTheme.typography.bodyLarge)
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.End)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp))
                            .background(ext.bubbleOut)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("Yaxshi, rahmat!", color = Color.White, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            GlassCard(cornerRadius = 16.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Til / Language / Язык", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("uz" to "O‘zbek", "ru" to "Русский", "en" to "English").forEach { (k, label) ->
                            FilterChip(selected = prefs.lang == k, onClick = { onLangChange(k) }, label = { Text(label) })
                        }
                    }
                }
            }
            GlassCard(cornerRadius = 16.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(strings.theme, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("system" to strings.themeSystem, "light" to strings.themeLight, "dark" to strings.themeDark).forEach { (k, label) ->
                            FilterChip(selected = prefs.themeMode == k, onClick = { onThemeChange(k) }, label = { Text(label) })
                        }
                    }
                }
            }
            GlassCard(cornerRadius = 16.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(strings.accentColor, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AccentOption.entries.forEach { opt ->
                            val sel = prefs.accent == opt.key
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(opt.color)
                                    .border(if (sel) 3.dp else 0.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                                    .clickable { onAccentChange(opt.key) }
                                    .testTag("accent_${opt.key}")
                            )
                        }
                    }
                }
            }
            GlassCard(cornerRadius = 16.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(strings.fontLabel, fontWeight = FontWeight.SemiBold)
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
            GlassCard(cornerRadius = 16.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Chat foni", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    val wps = listOf("plain" to "Oddiy", "aurora" to "Tungi", "day" to "Yorug‘", "suzani" to "Suzani", "atlas" to "Atlas", "islimi" to "Islimi", "doppi" to "Do‘ppi")
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        wps.forEach { (k, label) ->
                            FilterChip(selected = prefs.wallpaper == k, onClick = { onWallpaperChange(k) }, label = { Text(label) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(onClick = onPickCustomWallpaper) {
                        Icon(Icons.Outlined.Photo, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.customPhoto)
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text(strings.extraSettings, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.6.dp)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(cornerRadius = 16.dp) {
                val toggles = listOf(
                    Triple("edited", "Tahrirlangan belgisi", prefs.showEdited),
                    Triple("deleted", "O‘chirilgan xabarlarni saqlash", prefs.showDeleted),
                    Triple("pinbar", "Mahkamlangan xabar paneli", prefs.showPinBar),
                    Triple("musicbar", "Musiqa mini-pleyer paneli", prefs.showMusicBar),
                    Triple("sound", "Bildirishnoma ovozi", prefs.soundEnabled),
                    Triple("preview", "Xabar matnini ko‘rsatish", prefs.previewEnabled),
                    Triple("compact", "Ixcham chatlar ro‘yxati", prefs.compactMode),
                    Triple("saver", "Trafik tejash rejimi", prefs.dataSaver),
                    Triple("hidemine", "Profil ma’lumotlarini xiralashtirish", prefs.hideMine),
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
                    if (idx < toggles.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }

            GlassCard(cornerRadius = 16.dp) {
                SettingsRow(Icons.Outlined.Pin, ext.accent, if (prefs.pinHash.isEmpty()) strings.setPin else strings.removePin) {
                    if (prefs.pinHash.isEmpty()) onRequestSetPin() else onRemovePin()
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 62.dp))
                SettingsRow(Icons.Outlined.VisibilityOff, StatusGhost, strings.hiddenPassword) { hiddenPassDialog = true }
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text(strings.about, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(40.dp))
        Box(
            modifier = Modifier.size(80.dp).clip(CircleShape).background(ext.accent),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.ChatBubble, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text("Uchqun", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("v3.0", color = ext.subtleText, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(22.dp))
        GlassCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Muallif: @nodirbekofficcial", fontWeight = FontWeight.SemiBold)
                Text(
                    "Sodda, tez va qulay messenjer. Avtojavob, tez javoblar, Sharpa rejim, yashirin chatlar, PIN kod va musiqa pleyeri bilan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.subtleText
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = StatusDanger),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("logout_btn")
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(strings.logout, fontWeight = FontWeight.SemiBold)
        }
    }
}
