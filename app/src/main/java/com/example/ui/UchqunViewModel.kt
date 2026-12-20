package com.example.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

enum class LoginStep { PHONE, CODE, PASSWORD }

data class MainUiState(
    val prefs: AppPrefs = AppPrefs(),
    val screen: AppScreen = AppScreen.Loading,
    val backStack: List<AppScreen> = emptyList(),
    val tab: MainTab = MainTab.CHATS,
    val loginStep: LoginStep = LoginStep.PHONE,
    val authLoading: Boolean = false,
    val authError: String? = null,
    val me: MeInfo = MeInfo(),
    val isAdmin: Boolean = false,
    val ghostMode: Boolean = false,
    val isLocked: Boolean = false,
    val hiddenUnlocked: Boolean = false,
    val showArchived: Boolean = false,
    val showHidden: Boolean = false,
    val folder: ChatFolder = ChatFolder.ALL,
    val searchQuery: String = "",
    val dialogs: List<DialogItem> = emptyList(),
    val archivedDialogs: List<DialogItem> = emptyList(),
    val contacts: List<DialogItem> = emptyList(),
    val globalResults: List<DialogItem> = emptyList(),
    val globalSearching: Boolean = false,
    val dialogsLoading: Boolean = false,
    val isOnline: Boolean = true,
    val stories: List<StoryGroup> = emptyList(),
    val ads: List<AdItem> = emptyList(),
    // Active Chat
    val activeMessages: List<ChatMessage> = emptyList(),
    val messagesLoading: Boolean = false,
    val pinnedMessages: List<PinnedMessage> = emptyList(),
    val scheduledMessages: List<ScheduledMessage> = emptyList(),
    val replyingTo: ChatMessage? = null,
    val editingMessage: ChatMessage? = null,
    val stickerRecent: List<StickerItem> = emptyList(),
    val stickerSets: List<StickerSetInfo> = emptyList(),
    val activeStickerSet: List<StickerItem> = emptyList(),
    val chatSearchHits: List<SearchHit> = emptyList(),
    val transcriptions: Map<Int, String> = emptyMap(),
    val uploadProgress: UploadProgress = UploadProgress(),
    // Music
    val musicResults: List<MusicTrack> = emptyList(),
    val musicBotResults: List<MusicTrack> = emptyList(),
    val musicSaved: List<MusicTrack> = emptyList(),
    val musicLoading: Boolean = false,
    // Toast banner
    val toast: String? = null,
    val toastIsError: Boolean = false,
)

class UchqunViewModel(application: Application) : AndroidViewModel(application) {
    private val appCtx = application.applicationContext
    val cookieJar = PersistentCookieJar(appCtx)
    val prefsStore = PrefsStore(appCtx)
    val api = UchqunApiClient(cookieJar)
    val db = UchqunDatabase.get(appCtx)
    val player = AudioPlayerManager(appCtx, cookieJar) { _ui.value.prefs.serverUrl }
    val recorder = VoiceRecorderManager(appCtx)
    val productivity = ProductivityStore(appCtx)

    private val _ui = MutableStateFlow(MainUiState())
    val ui: StateFlow<MainUiState> = _ui.asStateFlow()

    private var sseJob: Job? = null
    private var toastJob: Job? = null
    private var searchJob: Job? = null
    private var musicJob: Job? = null
    private var uploadCancelFlag = AtomicBoolean(false)
    private var lastBackgroundAt = 0L
    @Volatile private var isAppForeground = true
    private var initialized = false

    val s: I18n.Strings get() = I18n.of(_ui.value.prefs.lang)

    init {
        viewModelScope.launch {
            prefsStore.prefsFlow.collect { p ->
                val urlChanged = api.baseUrl != p.serverUrl
                api.baseUrl = p.serverUrl
                _ui.update { it.copy(prefs = p) }
                if (!initialized) {
                    initialized = true
                    if (p.pinHash.isNotEmpty()) {
                        _ui.update { it.copy(isLocked = true) }
                    }
                    bootstrap()
                } else if (urlChanged && _ui.value.screen is AppScreen.Main) {
                    refreshAll()
                }
            }
        }
    }

    fun showToast(message: String, isError: Boolean = false) {
        toastJob?.cancel()
        _ui.update { it.copy(toast = message, toastIsError = isError) }
        toastJob = viewModelScope.launch {
            delay(3200L)
            _ui.update { it.copy(toast = null) }
        }
    }

    fun showError(e: Throwable) {
        val code = if (e is ApiException) e.code else "NETWORK_ERROR"
        if (code == "LOGIN_REQUIRED") {
            stopSse()
            _ui.update { it.copy(screen = AppScreen.Login, backStack = emptyList(), loginStep = LoginStep.PHONE) }
        }
        showToast(I18n.localizeError(code, _ui.value.prefs.lang), isError = true)
    }

    fun onAppBackground() {
        isAppForeground = false
        lastBackgroundAt = System.currentTimeMillis()
    }

    fun onAppForeground() {
        isAppForeground = true
        val prefs = _ui.value.prefs
        if (prefs.pinHash.isNotEmpty() && prefs.autoLockEnabled && lastBackgroundAt > 0L) {
            if (System.currentTimeMillis() - lastBackgroundAt > 60_000L) {
                _ui.update { it.copy(isLocked = true) }
            }
        }
    }

    fun unlockWithPin(pin: String): Boolean {
        val ok = PrefsStore.verifySecret(pin, _ui.value.prefs.pinHash)
        if (ok) _ui.update { it.copy(isLocked = false) }
        return ok
    }

    fun lockNow() {
        if (_ui.value.prefs.pinHash.isNotEmpty()) {
            _ui.update { it.copy(isLocked = true) }
        }
    }

    fun unlockHiddenChats(password: String): Boolean {
        val hash = _ui.value.prefs.hiddenPassHash
        if (hash.isEmpty()) {
            _ui.update { it.copy(hiddenUnlocked = true, showHidden = true) }
            return true
        }
        val ok = PrefsStore.verifySecret(password, hash)
        if (ok) _ui.update { it.copy(hiddenUnlocked = true, showHidden = true) }
        return ok
    }

    fun closeHiddenChats() {
        _ui.update { it.copy(showHidden = false, hiddenUnlocked = false) }
    }

    // ---- Navigation ----
    fun navigate(screen: AppScreen) {
        val cur = _ui.value.screen
        if (cur == screen) return
        _ui.update {
            val nextStack = if (cur is AppScreen.Loading || cur is AppScreen.Login) emptyList() else it.backStack + cur
            it.copy(screen = screen, backStack = nextStack)
        }
        if (screen is AppScreen.Chat) {
            openChatLoad(screen.dialog)
        } else if (screen is AppScreen.Music) {
            loadSavedMusic()
        }
    }

    fun goBack(): Boolean {
        val st = _ui.value.backStack
        if (st.isEmpty()) {
            if (_ui.value.showArchived) {
                _ui.update { it.copy(showArchived = false) }
                return true
            }
            if (_ui.value.showHidden) {
                closeHiddenChats()
                return true
            }
            return false
        }
        val prev = st.last()
        _ui.update {
            it.copy(
                screen = prev,
                backStack = st.dropLast(1),
                replyingTo = if (prev !is AppScreen.Chat) null else it.replyingTo,
                editingMessage = if (prev !is AppScreen.Chat) null else it.editingMessage,
                chatSearchHits = emptyList(),
            )
        }
        if (prev is AppScreen.Main) {
            refreshDialogs()
        }
        return true
    }

    fun setTab(tab: MainTab) {
        _ui.update { it.copy(tab = tab) }
        if (tab == MainTab.CONTACTS && _ui.value.contacts.isEmpty()) {
            loadContacts()
        }
    }

    fun setFolder(folder: ChatFolder) {
        _ui.update { it.copy(folder = folder) }
    }

    fun toggleShowArchived() {
        val next = !_ui.value.showArchived
        _ui.update { it.copy(showArchived = next, showHidden = false) }
        if (next) loadArchived()
    }

    fun setSearchQuery(q: String) {
        _ui.update { it.copy(searchQuery = q) }
        searchJob?.cancel()
        if (q.trim().length < 2) {
            _ui.update { it.copy(globalResults = emptyList(), globalSearching = false) }
            return
        }
        _ui.update { it.copy(globalSearching = true) }
        searchJob = viewModelScope.launch {
            delay(380L)
            runCatching { api.globalSearch(q.trim()) }
                .onSuccess { list -> _ui.update { it.copy(globalResults = list, globalSearching = false) } }
                .onFailure { _ui.update { it.copy(globalSearching = false) } }
        }
    }

    // ---- Bootstrap & Auth ----
    private fun bootstrap() {
        viewModelScope.launch {
            // Load cached dialogs immediately for instant UI
            val cached = runCatching { db.cacheDao().getDialogs().map { it.toModel() } }.getOrDefault(emptyList())
            if (cached.isNotEmpty()) {
                _ui.update { it.copy(dialogs = cached) }
            }
            try {
                val dialogs = api.getDialogs()
                _ui.update { it.copy(dialogs = dialogs, screen = AppScreen.Main, isOnline = true) }
                db.cacheDao().upsertDialogs(dialogs.map { it.toEntity() })
                afterLoginSetup()
            } catch (e: ApiException) {
                if (e.code == "LOGIN_REQUIRED") {
                    _ui.update { it.copy(screen = AppScreen.Login, loginStep = LoginStep.PHONE) }
                } else {
                    if (cached.isNotEmpty()) {
                        _ui.update { it.copy(screen = AppScreen.Main, isOnline = false) }
                        showToast(I18n.localizeError(e.code, _ui.value.prefs.lang), isError = true)
                    } else {
                        _ui.update { it.copy(screen = AppScreen.Login, loginStep = LoginStep.PHONE) }
                    }
                }
            }
        }
    }

    fun sendCode(phone: String) {
        viewModelScope.launch {
            _ui.update { it.copy(authLoading = true, authError = null) }
            try {
                api.sendCode(phone.trim())
                _ui.update { it.copy(authLoading = false, loginStep = LoginStep.CODE) }
            } catch (e: ApiException) {
                _ui.update { it.copy(authLoading = false, authError = I18n.localizeError(e.code, it.prefs.lang)) }
            }
        }
    }

    fun submitCode(code: String) {
        viewModelScope.launch {
            _ui.update { it.copy(authLoading = true, authError = null) }
            try {
                val needPassword = api.submitCode(code.trim())
                if (needPassword) {
                    _ui.update { it.copy(authLoading = false, loginStep = LoginStep.PASSWORD) }
                } else {
                    _ui.update { it.copy(authLoading = false, screen = AppScreen.Main, backStack = emptyList()) }
                    refreshAll()
                    afterLoginSetup()
                }
            } catch (e: ApiException) {
                _ui.update { it.copy(authLoading = false, authError = I18n.localizeError(e.code, it.prefs.lang)) }
            }
        }
    }

    fun submitPassword(password: String) {
        viewModelScope.launch {
            _ui.update { it.copy(authLoading = true, authError = null) }
            try {
                api.submitPassword(password)
                _ui.update { it.copy(authLoading = false, screen = AppScreen.Main, backStack = emptyList()) }
                refreshAll()
                afterLoginSetup()
            } catch (e: ApiException) {
                _ui.update { it.copy(authLoading = false, authError = I18n.localizeError(e.code, it.prefs.lang)) }
            }
        }
    }

    fun resetLoginStep() {
        _ui.update { it.copy(loginStep = LoginStep.PHONE, authError = null) }
    }

    fun logout() {
        viewModelScope.launch {
            stopSse()
            player.stop()
            api.logout()
            runCatching {
                db.cacheDao().clearDialogs()
                db.cacheDao().clearAllMessages()
            }
            _ui.update {
                MainUiState(prefs = it.prefs, screen = AppScreen.Login, loginStep = LoginStep.PHONE)
            }
        }
    }

    private fun afterLoginSetup() {
        viewModelScope.launch { api.sendHello() }
        viewModelScope.launch { runCatching { api.getMe() }.onSuccess { m -> _ui.update { it.copy(me = m) } } }
        viewModelScope.launch { runCatching { api.checkAdmin() }.onSuccess { ok -> _ui.update { it.copy(isAdmin = ok) } } }
        viewModelScope.launch { runCatching { api.getGhostMode() }.onSuccess { on -> _ui.update { it.copy(ghostMode = on) } } }
        viewModelScope.launch { runCatching { api.getStories() }.onSuccess { st -> _ui.update { it.copy(stories = st) } } }
        viewModelScope.launch { runCatching { api.getAds() }.onSuccess { a -> _ui.update { it.copy(ads = a) } } }
        startSse()
    }

    // ---- SSE Live Updates ----
    private fun startSse() {
        stopSse()
        sseJob = viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                api.streamEvents(
                    onChatChanged = { chatId ->
                        viewModelScope.launch {
                            refreshDialogs(silent = true)
                            val active = _ui.value.screen
                            if (active is AppScreen.Chat && active.dialog.id == chatId) {
                                refreshActiveMessages(chatId, silent = true)
                            }
                        }
                    },
                    onIncoming = { chatId, incomingText ->
                        viewModelScope.launch {
                            refreshDialogs(silent = true)
                            // Smart Auto-Reply Engine
                            if (chatId.isNotBlank() && chatId != "me") {
                                val dialog = _ui.value.dialogs.find { it.id == chatId }
                                val kind = dialog?.kind ?: "user"
                                val reply = productivity.matchReply(chatId, kind, incomingText, isUserOnline = isAppForeground)
                                if (reply != null) {
                                    delay(900L) // Natural slight delay before sending
                                    runCatching { api.sendMessage(chatId, reply) }
                                        .onSuccess {
                                            productivity.recordAutoReplyLog(
                                                chatId = chatId,
                                                chatName = dialog?.name ?: "Foydalanuvchi",
                                                incoming = incomingText,
                                                replySent = reply
                                            )
                                            val active = _ui.value.screen
                                            if (active is AppScreen.Chat && active.dialog.id == chatId) {
                                                refreshActiveMessages(chatId, silent = true)
                                            }
                                        }
                                }
                            }
                        }
                    },
                    isCancelled = { !isActive }
                )
                delay(4000L)
            }
        }
    }

    private fun stopSse() {
        sseJob?.cancel()
        sseJob = null
    }

    // ---- Dialogs & Contacts ----
    fun refreshAll() {
        refreshDialogs()
        viewModelScope.launch { runCatching { api.getStories() }.onSuccess { st -> _ui.update { it.copy(stories = st) } } }
        viewModelScope.launch { runCatching { api.getAds() }.onSuccess { a -> _ui.update { it.copy(ads = a) } } }
    }

    fun refreshDialogs(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) _ui.update { it.copy(dialogsLoading = true) }
            try {
                val list = api.getDialogs()
                _ui.update { it.copy(dialogs = list, dialogsLoading = false, isOnline = true) }
                db.cacheDao().upsertDialogs(list.map { it.toEntity() })
            } catch (e: ApiException) {
                _ui.update { it.copy(dialogsLoading = false, isOnline = false) }
                if (!silent) showError(e)
            }
        }
    }

    fun loadArchived() {
        viewModelScope.launch {
            runCatching { api.getArchived() }
                .onSuccess { list -> _ui.update { it.copy(archivedDialogs = list) } }
                .onFailure { showError(it) }
        }
    }

    fun loadContacts() {
        viewModelScope.launch {
            runCatching { api.getContacts() }
                .onSuccess { list -> _ui.update { it.copy(contacts = list) } }
                .onFailure { showError(it) }
        }
    }

    fun toggleGhostMode() {
        viewModelScope.launch {
            val next = !_ui.value.ghostMode
            runCatching { api.setGhostMode(next) }
                .onSuccess { on ->
                    _ui.update { it.copy(ghostMode = on) }
                    showToast(if (on) s.ghostOn else s.ghostOff)
                }
                .onFailure { showError(it) }
        }
    }

    fun toggleMute(dialog: DialogItem) {
        viewModelScope.launch {
            runCatching { api.muteChat(dialog.id, !dialog.muted) }
                .onSuccess { refreshDialogs(silent = true) }
                .onFailure { showError(it) }
        }
    }

    fun toggleArchive(dialog: DialogItem) {
        viewModelScope.launch {
            runCatching { api.archiveChat(dialog.id, !dialog.archived) }
                .onSuccess {
                    refreshDialogs(silent = true)
                    if (_ui.value.showArchived) loadArchived()
                }
                .onFailure { showError(it) }
        }
    }

    fun deleteDialog(dialog: DialogItem) {
        viewModelScope.launch {
            runCatching { api.deleteDialog(dialog.id, leave = dialog.kind != "user") }
                .onSuccess { refreshDialogs(silent = true) }
                .onFailure { showError(it) }
        }
    }

    fun toggleHideChat(chatId: String) {
        viewModelScope.launch {
            val hidden = _ui.value.prefs.hiddenChatIds.contains(chatId)
            prefsStore.toggleHiddenChat(chatId, !hidden)
        }
    }

    // ---- Chat Operations ----
    private fun openChatLoad(dialog: DialogItem) {
        _ui.update {
            it.copy(
                activeMessages = emptyList(),
                messagesLoading = true,
                pinnedMessages = emptyList(),
                scheduledMessages = emptyList(),
                replyingTo = null,
                editingMessage = null,
                chatSearchHits = emptyList(),
            )
        }
        viewModelScope.launch {
            val cached = runCatching { db.cacheDao().getMessages(dialog.id).map { it.toModel() } }.getOrDefault(emptyList())
            if (cached.isNotEmpty()) {
                _ui.update { it.copy(activeMessages = cached, messagesLoading = false) }
            }
            refreshActiveMessages(dialog.id, silent = cached.isNotEmpty())
            runCatching { api.getPinnedMessages(dialog.id) }.onSuccess { p -> _ui.update { it.copy(pinnedMessages = p) } }
            runCatching { api.getScheduled(dialog.id) }.onSuccess { sc -> _ui.update { it.copy(scheduledMessages = sc) } }
        }
    }

    fun refreshActiveMessages(chatId: String, silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) _ui.update { it.copy(messagesLoading = true) }
            try {
                val list = api.getMessages(chatId)
                val cur = _ui.value.screen
                if (cur is AppScreen.Chat && cur.dialog.id == chatId) {
                    _ui.update { it.copy(activeMessages = list, messagesLoading = false) }
                }
                db.cacheDao().upsertMessages(list.takeLast(60).map { it.toEntity(chatId) })
            } catch (e: ApiException) {
                _ui.update { it.copy(messagesLoading = false) }
                if (!silent) showError(e)
            }
        }
    }

    fun sendMessage(chatId: String, text: String, scheduleAt: Long = 0L) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val edit = _ui.value.editingMessage
        val reply = _ui.value.replyingTo
        _ui.update { it.copy(replyingTo = null, editingMessage = null) }
        prefsStore.saveDraft(chatId, "")

        if (edit != null) {
            viewModelScope.launch {
                runCatching { api.editMessage(chatId, edit.id, trimmed) }
                    .onSuccess { refreshActiveMessages(chatId, silent = true) }
                    .onFailure { showError(it) }
            }
            return
        }

        if (scheduleAt == 0L) {
            val tempId = -(System.currentTimeMillis() and 0xFFFFFF).toInt()
            val optimistic = ChatMessage(
                id = tempId, out = true, date = System.currentTimeMillis() / 1000,
                text = trimmed, reply = reply?.id ?: 0, sending = true
            )
            _ui.update { it.copy(activeMessages = it.activeMessages + optimistic) }
        }

        viewModelScope.launch {
            runCatching { api.sendMessage(chatId, trimmed, reply?.id ?: 0, scheduleAt) }
                .onSuccess {
                    if (scheduleAt > 0L) {
                        runCatching { api.getScheduled(chatId) }.onSuccess { sc -> _ui.update { it.copy(scheduledMessages = sc) } }
                        showToast("✓ ${s.scheduledMsgs}")
                    } else {
                        refreshActiveMessages(chatId, silent = true)
                    }
                }
                .onFailure { showError(it) }
        }
    }

    fun setReplyingTo(msg: ChatMessage?) = _ui.update { it.copy(replyingTo = msg, editingMessage = null) }
    fun setEditingMessage(msg: ChatMessage?) = _ui.update { it.copy(editingMessage = msg, replyingTo = null) }

    fun deleteMessage(chatId: String, msgId: Int, forAll: Boolean) {
        viewModelScope.launch {
            runCatching { api.deleteMessage(chatId, msgId, forAll) }
                .onSuccess { refreshActiveMessages(chatId, silent = true) }
                .onFailure { showError(it) }
        }
    }

    fun toggleReaction(chatId: String, msgId: Int, emoji: String) {
        viewModelScope.launch {
            runCatching { api.toggleReaction(chatId, msgId, emoji) }
                .onSuccess { refreshActiveMessages(chatId, silent = true) }
                .onFailure { showError(it) }
        }
    }

    fun togglePin(chatId: String, msgId: Int, on: Boolean) {
        viewModelScope.launch {
            runCatching { api.pinMessage(chatId, msgId, on) }
                .onSuccess {
                    runCatching { api.getPinnedMessages(chatId) }.onSuccess { p -> _ui.update { it.copy(pinnedMessages = p) } }
                    refreshActiveMessages(chatId, silent = true)
                }
                .onFailure { showError(it) }
        }
    }

    fun forwardMessage(fromChatId: String, msgId: Int, toChatId: String, anon: Boolean) {
        viewModelScope.launch {
            runCatching { api.forwardMessage(fromChatId, msgId, toChatId, anon) }
                .onSuccess {
                    if (toChatId == (_ui.value.screen as? AppScreen.Chat)?.dialog?.id) {
                        refreshActiveMessages(toChatId, silent = true)
                    }
                    showToast("✓")
                }
                .onFailure { showError(it) }
        }
    }

    fun saveMessage(chatId: String, msgId: Int) {
        viewModelScope.launch {
            runCatching { api.saveMessage(chatId, msgId) }
                .onSuccess { showToast("✓ ${s.savedMessages}") }
                .onFailure { showError(it) }
        }
    }

    fun transcribeVoice(chatId: String, msgId: Int) {
        viewModelScope.launch {
            runCatching { api.startTranscribe(chatId, msgId) }
                .onSuccess { (tid, text, pending) ->
                    if (text.isNotBlank()) {
                        _ui.update { it.copy(transcriptions = it.transcriptions + (msgId to text)) }
                    }
                    if (pending && tid.isNotBlank()) {
                        repeat(15) {
                            delay(1500L)
                            val (t, p) = runCatching { api.pollTranscribe(tid) }.getOrDefault("" to false)
                            if (t.isNotBlank()) _ui.update { it.copy(transcriptions = it.transcriptions + (msgId to t)) }
                            if (!p) return@repeat
                        }
                    }
                }
                .onFailure { showError(it) }
        }
    }

    fun loadStickers() {
        if (_ui.value.stickerRecent.isNotEmpty() || _ui.value.stickerSets.isNotEmpty()) return
        viewModelScope.launch {
            runCatching { api.getStickers() }
                .onSuccess { (recent, sets) ->
                    _ui.update { it.copy(stickerRecent = recent, stickerSets = sets, activeStickerSet = recent) }
                }
        }
    }

    fun openStickerSet(setId: String?) {
        if (setId == null) {
            _ui.update { it.copy(activeStickerSet = it.stickerRecent) }
            return
        }
        viewModelScope.launch {
            runCatching { api.getStickerSet(setId) }
                .onSuccess { list -> _ui.update { it.copy(activeStickerSet = list) } }
        }
    }

    fun sendSticker(chatId: String, docId: String) {
        viewModelScope.launch {
            runCatching { api.sendSticker(chatId, docId) }
                .onSuccess { refreshActiveMessages(chatId, silent = true) }
                .onFailure { showError(it) }
        }
    }

    fun searchInChat(chatId: String, query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                _ui.update { it.copy(chatSearchHits = emptyList()) }
                return@launch
            }
            runCatching { api.chatSearch(chatId, query) }
                .onSuccess { hits -> _ui.update { it.copy(chatSearchHits = hits) } }
        }
    }

    fun jumpToFirstMessage(chatId: String) {
        viewModelScope.launch {
            runCatching { api.getFirstMessage(chatId) }
                .onSuccess { (date, _) ->
                    if (date > 0L) {
                        val (_, msgs) = api.getAround(chatId, date = date)
                        if (msgs.isNotEmpty()) _ui.update { it.copy(activeMessages = msgs) }
                    }
                }
        }
    }

    fun manageScheduled(chatId: String, msgId: Int, sendNow: Boolean) {
        viewModelScope.launch {
            runCatching { api.manageScheduled(chatId, msgId, sendNow) }
                .onSuccess {
                    runCatching { api.getScheduled(chatId) }.onSuccess { sc -> _ui.update { it.copy(scheduledMessages = sc) } }
                    if (sendNow) refreshActiveMessages(chatId, silent = true)
                }
                .onFailure { showError(it) }
        }
    }

    fun uploadPhotoBytes(chatId: String, bytes: ByteArray, caption: String, asFile: Boolean) {
        viewModelScope.launch {
            _ui.update { it.copy(uploadProgress = UploadProgress(fileName = "photo.jpg", percent = 40, active = true)) }
            runCatching { api.uploadBase64Photo(chatId, "uchqun_${System.currentTimeMillis()}.jpg", bytes, caption, asFile) }
                .onSuccess {
                    _ui.update { it.copy(uploadProgress = UploadProgress()) }
                    refreshActiveMessages(chatId, silent = true)
                }
                .onFailure {
                    _ui.update { it.copy(uploadProgress = UploadProgress()) }
                    showError(it)
                }
        }
    }

    fun uploadVoiceFile(chatId: String, file: File, durSec: Int) {
        viewModelScope.launch {
            val bytes = withContext(Dispatchers.IO) { file.readBytes() }
            file.delete()
            runCatching { api.uploadVoiceNote(chatId, "voice_${System.currentTimeMillis()}.m4a", bytes, durSec) }
                .onSuccess { refreshActiveMessages(chatId, silent = true) }
                .onFailure { showError(it) }
        }
    }

    fun uploadDocument(chatId: String, uri: Uri) {
        viewModelScope.launch {
            uploadCancelFlag.set(false)
            val meta = withContext(Dispatchers.IO) { resolveFileMeta(appCtx, uri) }
            _ui.update {
                it.copy(uploadProgress = UploadProgress(fileName = meta.first, totalBytes = meta.second, active = true))
            }
            try {
                api.uploadFileChunked(
                    context = appCtx, chatId = chatId, uri = uri,
                    fileName = meta.first, mime = meta.third, size = meta.second,
                    caption = "", cancelled = uploadCancelFlag,
                    onProgress = { prog -> _ui.update { it.copy(uploadProgress = prog) } }
                )
                refreshActiveMessages(chatId, silent = true)
            } catch (e: Throwable) {
                showError(e)
            } finally {
                _ui.update { it.copy(uploadProgress = UploadProgress()) }
            }
        }
    }

    fun cancelUpload() {
        uploadCancelFlag.set(true)
        val uid = _ui.value.uploadProgress.uid
        viewModelScope.launch { api.cancelUpload(uid) }
        _ui.update { it.copy(uploadProgress = UploadProgress()) }
    }

    fun uploadStoryUri(uri: Uri) {
        viewModelScope.launch {
            val bytes = withContext(Dispatchers.IO) { compressImageUri(appCtx, uri, 1280) } ?: return@launch
            runCatching { api.uploadStory(bytes) }
                .onSuccess {
                    showToast("✓ ${s.stories}")
                    runCatching { api.getStories() }.onSuccess { st -> _ui.update { it.copy(stories = st) } }
                }
                .onFailure { showError(it) }
        }
    }

    // ---- Music ----
    fun loadSavedMusic() {
        viewModelScope.launch {
            runCatching { api.getSavedMusic() }
                .onSuccess { list -> _ui.update { it.copy(musicSaved = list) } }
        }
    }

    fun searchMusic(query: String) {
        musicJob?.cancel()
        if (query.trim().length < 2) {
            _ui.update { it.copy(musicResults = emptyList(), musicBotResults = emptyList()) }
            return
        }
        musicJob = viewModelScope.launch {
            _ui.update { it.copy(musicLoading = true) }
            delay(350L)
            launch {
                runCatching { api.searchMusicChats(query) }
                    .onSuccess { r -> _ui.update { it.copy(musicResults = r, musicLoading = false) } }
            }
            launch {
                runCatching { api.searchMusicBots(query) }
                    .onSuccess { r -> _ui.update { it.copy(musicBotResults = r, musicLoading = false) } }
            }
        }
    }

    fun playMusicTrack(track: MusicTrack, queue: List<MusicTrack>) {
        if (track.chat.isNotEmpty() && track.msg > 0) {
            player.playTrack(track, queue)
            return
        }
        if (track.key.isNotEmpty()) {
            viewModelScope.launch {
                runCatching { api.fetchMusicFromBot(track.key) }
                    .onSuccess { (chat, msg) ->
                        val resolved = track.copy(chat = chat, msg = msg)
                        player.playTrack(resolved, listOf(resolved))
                    }
                    .onFailure { showError(it) }
            }
        }
    }

    fun toggleSaveMusic(track: MusicTrack) {
        viewModelScope.launch {
            runCatching { api.saveMusicTrack(key = track.key, chat = track.chat, msg = track.msg) }
                .onSuccess {
                    showToast("✓ ${s.musicSaved}")
                    loadSavedMusic()
                }
                .onFailure { showError(it) }
        }
    }

    private fun resolveFileMeta(ctx: Context, uri: Uri): Triple<String, Long, String> {
        var name = "file_${System.currentTimeMillis()}"
        var size = 0L
        ctx.contentResolver.query(uri, null, null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val ni = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val si = c.getColumnIndex(OpenableColumns.SIZE)
                if (ni >= 0) name = c.getString(ni) ?: name
                if (si >= 0) size = c.getLong(si)
            }
        }
        val mime = ctx.contentResolver.getType(uri) ?: "application/octet-stream"
        return Triple(name, size, mime)
    }

    private fun compressImageUri(ctx: Context, uri: Uri, maxDim: Int): ByteArray? = runCatching {
        val raw = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return null
        val scale = (maxDim.toFloat() / maxOf(raw.width, raw.height)).coerceAtMost(1f)
        val bmp = if (scale < 1f) {
            Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt(), (raw.height * scale).toInt(), true)
        } else raw
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 86, out)
        out.toByteArray()
    }.getOrNull()

    override fun onCleared() {
        super.onCleared()
        stopSse()
        player.stop()
        recorder.cancel()
    }
}
