package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.Coil
import coil.ImageLoader
import com.example.data.AppScreen
import com.example.data.DialogItem
import com.example.data.I18n
import com.example.ui.UchqunViewModel
import com.example.ui.components.AuroraBackground
import com.example.ui.components.PinLockOverlay
import com.example.ui.screens.*
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.UchqunAppTheme
import com.example.ui.theme.UchqunTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val vm: UchqunViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Share authenticated OkHttpClient (with PersistentCookieJar) with Coil
        Coil.setImageLoader(
            ImageLoader.Builder(applicationContext)
                .okHttpClient { vm.api.httpClient }
                .crossfade(true)
                .build()
        )

        setContent {
            val state by vm.ui.collectAsStateWithLifecycle()
            val playerState by vm.player.state.collectAsStateWithLifecycle()
            val recordingState by vm.recorder.state.collectAsStateWithLifecycle()
            val autoReplyConfig by vm.productivity.autoReply.collectAsStateWithLifecycle()
            val autoReplyLogs by vm.productivity.logs.collectAsStateWithLifecycle()
            val templates by vm.productivity.templates.collectAsStateWithLifecycle()
            val strings = remember(state.prefs.lang) { I18n.of(state.prefs.lang) }
            val scope = rememberCoroutineScope()

            var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
            var showMusicPlayer by remember { mutableStateOf(false) }
            var showSetPinOverlay by remember { mutableStateOf(false) }
            var showHiddenPassPrompt by remember { mutableStateOf(false) }
            var hiddenInput by remember { mutableStateOf("") }
            var hiddenError by remember { mutableStateOf(false) }

            val photoPickerForChat = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                if (uri != null) pendingPhotoUri = uri
            }
            val photoPickerForStory = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                if (uri != null) vm.uploadStoryUri(uri)
            }
            val photoPickerForWallpaper = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                if (uri != null) {
                    scope.launch { vm.prefsStore.updateWallpaper("custom", uri.toString()) }
                }
            }
            val filePickerForChat = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                val active = state.screen
                if (uri != null && active is AppScreen.Chat) {
                    vm.uploadDocument(active.dialog.id, uri)
                }
            }
            val micPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                if (granted) vm.recorder.start()
                else vm.showToast("Mikrofon ruxsati berilmadi", isError = true)
            }

            BackHandler(enabled = state.backStack.isNotEmpty() || state.showArchived || state.showHidden || pendingPhotoUri != null || showSetPinOverlay) {
                when {
                    showSetPinOverlay -> showSetPinOverlay = false
                    pendingPhotoUri != null -> pendingPhotoUri = null
                    else -> vm.goBack()
                }
            }

            UchqunAppTheme(
                themeMode = state.prefs.themeMode,
                accentKey = state.prefs.accent,
                fontKey = state.prefs.font,
                fontSizeSp = state.prefs.fontSizeSp,
            ) {
                AuroraBackground(
                    wallpaper = state.prefs.wallpaper,
                    customWallpaperUri = state.prefs.customWallpaperUri,
                    calmMode = false,
                ) {
                    AnimatedContent(
                        targetState = state.screen,
                        transitionSpec = {
                            val forward = targetState !is AppScreen.Main && targetState !is AppScreen.Login
                            val enter = if (forward) {
                                slideInHorizontally(tween(280)) { it / 5 } + fadeIn(tween(220)) + scaleIn(tween(280), initialScale = 0.97f)
                            } else {
                                slideInHorizontally(tween(260)) { -it / 6 } + fadeIn(tween(220)) + scaleIn(tween(260), initialScale = 0.98f)
                            }
                            val exit = if (forward) {
                                slideOutHorizontally(tween(260)) { -it / 6 } + fadeOut(tween(180)) + scaleOut(tween(260), targetScale = 0.97f)
                            } else {
                                slideOutHorizontally(tween(260)) { it / 5 } + fadeOut(tween(180)) + scaleOut(tween(260), targetScale = 0.97f)
                            }
                            enter togetherWith exit
                        },
                        contentKey = { screen ->
                            when (screen) {
                                is AppScreen.Chat -> "chat_${screen.dialog.id}"
                                is AppScreen.Profile -> "profile_${screen.chatId}"
                                is AppScreen.ProfileEdit -> "edit_${screen.chatId}"
                                is AppScreen.ChannelManage -> "ch_${screen.chatId}"
                                else -> screen::class.simpleName ?: "s"
                            }
                        },
                        label = "screenTransition"
                    ) { sc ->
                    when (sc) {
                        is AppScreen.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Default.ChatBubble,
                                        contentDescription = strings.appName,
                                        tint = UchqunTheme.colors.accent,
                                        modifier = Modifier.size(56.dp)
                                    )
                                    Spacer(Modifier.height(14.dp))
                                    CircularProgressIndicator()
                                }
                            }
                        }

                        is AppScreen.Login -> {
                            LoginScreen(
                                state = state,
                                strings = strings,
                                onLangChange = { lang -> scope.launch { vm.prefsStore.updateLang(lang) } },
                                onThemeToggle = {
                                    val next = if (state.prefs.themeMode == "dark") "light" else "dark"
                                    scope.launch { vm.prefsStore.updateTheme(next) }
                                },
                                onSendCode = vm::sendCode,
                                onSubmitCode = vm::submitCode,
                                onSubmitPassword = vm::submitPassword,
                                onResetStep = vm::resetLoginStep,
                                onOpenAppearance = { vm.navigate(AppScreen.Appearance) },
                            )
                        }

                        is AppScreen.Main -> {
                            MainHomeScreen(
                                state = state,
                                strings = strings,
                                api = vm.api,
                                playerState = playerState,
                                autoReplyConfig = autoReplyConfig,
                                autoReplyLogsCount = autoReplyLogs.size,
                                templatesCount = templates.size,
                                onTabChange = vm::setTab,
                                onFolderChange = vm::setFolder,
                                onSearchChange = vm::setSearchQuery,
                                onOpenChat = { dlg -> vm.navigate(AppScreen.Chat(dlg)) },
                                onRefresh = vm::refreshAll,
                                onToggleArchiveView = vm::toggleShowArchived,
                                onToggleGhost = vm::toggleGhostMode,
                                onToggleAutoReplyQuick = {
                                    val nextOn = !autoReplyConfig.enabled
                                    vm.productivity.updateAutoReply { it.copy(enabled = nextOn) }
                                    vm.showToast(if (nextOn) "Avtojavob yoqildi ✓" else "Avtojavob o‘chirildi")
                                },
                                onLockApp = vm::lockNow,
                                onOpenHiddenRequest = {
                                    if (state.prefs.hiddenPassHash.isEmpty()) vm.unlockHiddenChats("")
                                    else { hiddenInput = ""; hiddenError = false; showHiddenPassPrompt = true }
                                },
                                onCloseHidden = vm::closeHiddenChats,
                                onToggleMute = vm::toggleMute,
                                onToggleArchive = vm::toggleArchive,
                                onDeleteDialog = vm::deleteDialog,
                                onToggleHideChat = vm::toggleHideChat,
                                onPickStory = {
                                    photoPickerForStory.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                onOpenScreen = vm::navigate,
                                onOpenMusicPlayer = { showMusicPlayer = true },
                                onTogglePlayPause = vm.player::togglePlayPause,
                                onOpenSavedMessages = {
                                    vm.navigate(AppScreen.Chat(DialogItem("me", strings.savedMessages, kind = "user")))
                                },
                                onToggleSetting = { k, v -> scope.launch { vm.prefsStore.updateToggle(k, v) } },
                                onLangChange = { lang -> scope.launch { vm.prefsStore.updateLang(lang) } },
                                onClearCache = {
                                    scope.launch {
                                        val loader = Coil.imageLoader(applicationContext)
                                        loader.memoryCache?.clear()
                                        withContext(Dispatchers.IO) { loader.diskCache?.clear() }
                                        vm.showToast("Rasm keshi tozalandi ✓")
                                    }
                                },
                                onLogout = vm::logout,
                                onRefreshContacts = vm::loadContacts,
                                onShowToast = { vm.showToast(it) },
                            )
                        }

                        is AppScreen.Chat -> {
                            ChatScreen(
                                dialog = sc.dialog,
                                state = state,
                                strings = strings,
                                api = vm.api,
                                playerState = playerState,
                                recordingState = recordingState,
                                templates = templates,
                                initialDraft = vm.prefsStore.getDraft(sc.dialog.id),
                                onDraftChange = { d -> vm.prefsStore.saveDraft(sc.dialog.id, d) },
                                onBack = { vm.goBack() },
                                onOpenProfile = { vm.navigate(AppScreen.Profile(sc.dialog.id, sc.dialog.name)) },
                                onOpenTemplates = { vm.navigate(AppScreen.Templates) },
                                onOpenAutoReply = { vm.navigate(AppScreen.AutoReply) },
                                onSendMessage = { txt, at -> vm.sendMessage(sc.dialog.id, txt, at) },
                                onReply = vm::setReplyingTo,
                                onEdit = vm::setEditingMessage,
                                onDelete = { id, all -> vm.deleteMessage(sc.dialog.id, id, all) },
                                onReact = { id, e -> vm.toggleReaction(sc.dialog.id, id, e) },
                                onPin = { id, on -> vm.togglePin(sc.dialog.id, id, on) },
                                onForward = { id, to, anon -> vm.forwardMessage(sc.dialog.id, id, to, anon) },
                                onSave = { id -> vm.saveMessage(sc.dialog.id, id) },
                                onTranscribe = { id -> vm.transcribeVoice(sc.dialog.id, id) },
                                onLoadStickers = vm::loadStickers,
                                onSelectStickerSet = vm::openStickerSet,
                                onSendSticker = { doc -> vm.sendSticker(sc.dialog.id, doc) },
                                onPickPhoto = {
                                    photoPickerForChat.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                onPickFile = { filePickerForChat.launch(arrayOf("*/*")) },
                                onStartVoice = {
                                    val ok = ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                    if (ok) vm.recorder.start()
                                    else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                                onStopVoice = {
                                    vm.recorder.stopAndGetFile()?.let { (f, dur) -> vm.uploadVoiceFile(sc.dialog.id, f, dur) }
                                },
                                onCancelVoice = vm.recorder::cancel,
                                onCancelUpload = vm::cancelUpload,
                                onSearchInChat = { q -> vm.searchInChat(sc.dialog.id, q) },
                                onJumpFirst = { vm.jumpToFirstMessage(sc.dialog.id) },
                                onManageScheduled = { id, now -> vm.manageScheduled(sc.dialog.id, id, now) },
                                onPlayTrack = vm::playMusicTrack,
                                onTogglePlayPause = vm.player::togglePlayPause,
                                onOpenMusicPlayer = { showMusicPlayer = true },
                                onSendGif = { fromChat, msgId -> vm.forwardMessage(fromChat, msgId, sc.dialog.id, anon = true) },
                                onOpenMention = { username ->
                                    scope.launch {
                                        runCatching { vm.api.globalSearch(username) }
                                            .onSuccess { hits ->
                                                val match = hits.firstOrNull { it.username.equals(username, ignoreCase = true) } ?: hits.firstOrNull()
                                                if (match != null) vm.navigate(AppScreen.Chat(match))
                                                else vm.showToast("@$username topilmadi", isError = true)
                                            }
                                            .onFailure { vm.showToast("@$username topilmadi", isError = true) }
                                    }
                                },
                            )
                        }

                        is AppScreen.Profile -> {
                            val matchedStory = state.stories.firstOrNull {
                                (sc.isSelf && it.self) || it.id == sc.chatId
                            }
                            ProfileScreen(
                                chatId = sc.chatId,
                                nameHint = sc.nameHint,
                                isSelf = sc.isSelf,
                                api = vm.api,
                                strings = strings,
                                onBack = { vm.goBack() },
                                onEditProfile = { vm.navigate(AppScreen.ProfileEdit(sc.chatId, sc.isSelf)) },
                                onManageChannel = { t -> vm.navigate(AppScreen.ChannelManage(sc.chatId, t)) },
                                onOpenMemberChat = { d -> vm.navigate(AppScreen.Chat(d)) },
                                onPlayTrack = vm::playMusicTrack,
                                onShowMessage = { vm.showToast(it) },
                                storyGroup = matchedStory,
                            )
                        }

                        is AppScreen.ProfileEdit -> {
                            ProfileEditScreen(
                                chatId = sc.chatId,
                                isSelf = sc.isSelf,
                                api = vm.api,
                                strings = strings,
                                onBack = { vm.goBack() },
                                onSaved = { vm.showToast(it) },
                            )
                        }

                        is AppScreen.ChannelManage -> {
                            ChannelManageScreen(
                                chatId = sc.chatId,
                                title = sc.title,
                                api = vm.api,
                                strings = strings,
                                onBack = { vm.goBack() },
                                onMessage = { vm.showToast(it) },
                            )
                        }

                        is AppScreen.Music -> {
                            MusicScreen(
                                state = state,
                                strings = strings,
                                playerState = playerState,
                                onBack = { vm.goBack() },
                                onSearch = vm::searchMusic,
                                onPlay = vm::playMusicTrack,
                                onSave = vm::toggleSaveMusic,
                                onOpenPlayer = { showMusicPlayer = true },
                            )
                        }

                        is AppScreen.Appearance -> {
                            AppearanceScreen(
                                prefs = state.prefs,
                                strings = strings,
                                onBack = { vm.goBack() },
                                onLangChange = { scope.launch { vm.prefsStore.updateLang(it) } },
                                onThemeChange = { scope.launch { vm.prefsStore.updateTheme(it) } },
                                onAccentChange = { scope.launch { vm.prefsStore.updateAccent(it) } },
                                onFontChange = { scope.launch { vm.prefsStore.updateFont(it) } },
                                onFontSizeChange = { scope.launch { vm.prefsStore.updateFontSize(it) } },
                                onWallpaperChange = { scope.launch { vm.prefsStore.updateWallpaper(it) } },
                                onPickCustomWallpaper = {
                                    photoPickerForWallpaper.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                            )
                        }

                        is AppScreen.ExtraSettings -> {
                            ExtraSettingsScreen(
                                prefs = state.prefs,
                                strings = strings,
                                onBack = { vm.goBack() },
                                onToggle = { k, v -> scope.launch { vm.prefsStore.updateToggle(k, v) } },
                                onRequestSetPin = { showSetPinOverlay = true },
                                onRemovePin = { scope.launch { vm.prefsStore.setPin(null); vm.showToast("✓") } },
                                onSetHiddenPass = { p -> scope.launch { vm.prefsStore.setHiddenPassword(p); vm.showToast("✓") } },
                            )
                        }

                        is AppScreen.Privacy -> PrivacyScreen(
                            api = vm.api, strings = strings, onBack = { vm.goBack() },
                            onOpenBlocked = { vm.navigate(AppScreen.Blocked) },
                            onOpenWebsites = { vm.navigate(AppScreen.Websites) },
                            onMessage = { vm.showToast(it) },
                        )

                        is AppScreen.Blocked -> BlockedUsersScreen(
                            api = vm.api, strings = strings, onBack = { vm.goBack() },
                            onMessage = { vm.showToast(it) },
                        )

                        is AppScreen.Websites -> WebsitesScreen(
                            api = vm.api, strings = strings, onBack = { vm.goBack() },
                            onMessage = { vm.showToast(it) },
                        )

                        is AppScreen.Devices -> DevicesScreen(
                            api = vm.api, strings = strings, onBack = { vm.goBack() },
                            onMessage = { vm.showToast(it) },
                        )

                        is AppScreen.Business -> BusinessScreen(
                            api = vm.api, strings = strings, onBack = { vm.goBack() },
                            onMessage = { vm.showToast(it) },
                        )

                        is AppScreen.OwnerAds -> OwnerAdsScreen(
                            api = vm.api, strings = strings, onBack = { vm.goBack() },
                            onMessage = { vm.showToast(it) },
                        )

                        is AppScreen.OwnerLogins -> OwnerLoginsScreen(
                            api = vm.api, strings = strings, onBack = { vm.goBack() },
                        )

                        is AppScreen.AutoReply -> AutoReplyScreen(
                            config = autoReplyConfig,
                            logs = autoReplyLogs,
                            dialogs = state.dialogs,
                            contacts = state.contacts,
                            api = vm.api,
                            strings = strings,
                            onBack = { vm.goBack() },
                            onUpdateConfig = vm.productivity::updateAutoReply,
                            onClearLogs = vm.productivity::clearLogs,
                            onOpenBusiness = { vm.navigate(AppScreen.Business) },
                        )

                        is AppScreen.Templates -> TemplatesScreen(
                            templates = templates,
                            strings = strings,
                            onBack = { vm.goBack() },
                            onAdd = vm.productivity::addTemplate,
                            onDelete = vm.productivity::deleteTemplate,
                        )

                        is AppScreen.About -> AboutScreen(
                            strings = strings,
                            onBack = { vm.goBack() },
                            onLogout = vm::logout,
                        )
                    }
                    }

                    // Photo Editor Modal
                    pendingPhotoUri?.let { uri ->
                        val active = state.screen
                        PhotoEditorDialog(
                            uri = uri,
                            strings = strings,
                            onDismiss = { pendingPhotoUri = null },
                            onSend = { bytes, caption, asFile ->
                                pendingPhotoUri = null
                                if (active is AppScreen.Chat) {
                                    vm.uploadPhotoBytes(active.dialog.id, bytes, caption, asFile)
                                }
                            }
                        )
                    }

                    // Full Music Player Sheet
                    if (showMusicPlayer && playerState.isActive) {
                        MusicPlayerSheet(
                            playerState = playerState,
                            onTogglePlayPause = vm.player::togglePlayPause,
                            onSeek = vm.player::seekTo,
                            onSkipBy = vm.player::skipBy,
                            onPrev = vm.player::prev,
                            onNext = vm.player::next,
                            onCycleSpeed = vm.player::cycleSpeed,
                            onStop = vm.player::stop,
                            onDismiss = { showMusicPlayer = false },
                        )
                    }

                    // Hidden Chats Password Prompt
                    if (showHiddenPassPrompt) {
                        AlertDialog(
                            onDismissRequest = { showHiddenPassPrompt = false },
                            title = { Text(strings.hiddenPassword) },
                            text = {
                                Column {
                                    OutlinedTextField(
                                        value = hiddenInput,
                                        onValueChange = { hiddenInput = it; hiddenError = false },
                                        visualTransformation = PasswordVisualTransformation(),
                                        singleLine = true,
                                        isError = hiddenError,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (hiddenError) Text(strings.wrongPin, color = StatusDanger, style = MaterialTheme.typography.bodySmall)
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    if (vm.unlockHiddenChats(hiddenInput)) showHiddenPassPrompt = false
                                    else hiddenError = true
                                }) { Text(strings.confirm) }
                            },
                            dismissButton = {
                                TextButton(onClick = { showHiddenPassPrompt = false }) { Text(strings.cancel) }
                            }
                        )
                    }

                    // Set PIN Overlay
                    if (showSetPinOverlay) {
                        PinLockOverlay(
                            title = strings.setPin,
                            wrongMessage = strings.wrongPin,
                            onVerify = { true },
                            modeSet = true,
                            onSetPin = { pin ->
                                scope.launch {
                                    vm.prefsStore.setPin(pin)
                                    vm.showToast("✓ PIN")
                                }
                                showSetPinOverlay = false
                            },
                            onCancel = { showSetPinOverlay = false },
                        )
                    }

                    // App Lock Overlay
                    if (state.isLocked && state.prefs.pinHash.isNotEmpty()) {
                        PinLockOverlay(
                            title = strings.enterPin,
                            wrongMessage = strings.wrongPin,
                            onVerify = vm::unlockWithPin,
                        )
                    }

                    // Floating Frosted Glass Toast Banner
                    AnimatedVisibility(
                        visible = !state.toast.isNullOrBlank(),
                        enter = slideInVertically(tween(240)) { -it } + fadeIn(tween(200)),
                        exit = slideOutVertically(tween(200)) { -it } + fadeOut(tween(180)),
                        modifier = Modifier.align(Alignment.TopCenter).safeDrawingPadding().padding(top = 12.dp, start = 20.dp, end = 20.dp)
                    ) {
                        val toastShape = RoundedCornerShape(22.dp)
                        Surface(
                            shape = toastShape,
                            color = if (state.toastIsError) StatusDanger.copy(alpha = 0.88f) else UchqunTheme.colors.glassSurfaceStrong,
                            border = BorderStroke(
                                0.9.dp,
                                if (state.toastIsError) Color.White.copy(alpha = 0.35f) else UchqunTheme.colors.glassBorderTop
                            ),
                            shadowElevation = 10.dp
                        ) {
                            Text(
                                text = state.toast.orEmpty(),
                                color = if (state.toastIsError) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 11.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        vm.onAppBackground()
    }

    override fun onStart() {
        super.onStart()
        vm.onAppForeground()
    }
}
