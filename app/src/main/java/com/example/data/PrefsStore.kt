package com.example.data

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.uchqunDataStore: DataStore<Preferences> by preferencesDataStore(name = "uchqun_prefs")

class PrefsStore(private val context: Context) {

    private object Keys {
        val SERVER_URL = stringPreferencesKey("server_url")
        val LANG = stringPreferencesKey("lang")
        val THEME = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent")
        val FONT = stringPreferencesKey("font")
        val FONT_SIZE = floatPreferencesKey("font_size")
        val WALLPAPER = stringPreferencesKey("wallpaper")
        val CUSTOM_WP = stringPreferencesKey("custom_wp")
        val SHOW_EDITED = booleanPreferencesKey("show_edited")
        val SHOW_DELETED = booleanPreferencesKey("show_deleted")
        val SHOW_PINBAR = booleanPreferencesKey("show_pinbar")
        val SHOW_MUSICBAR = booleanPreferencesKey("show_musicbar")
        val SOUND = booleanPreferencesKey("sound")
        val PREVIEW = booleanPreferencesKey("preview")
        val COMPACT = booleanPreferencesKey("compact")
        val CALM = booleanPreferencesKey("calm")
        val DATA_SAVER = booleanPreferencesKey("data_saver")
        val HIDE_MINE = booleanPreferencesKey("hide_mine")
        val AUTO_LOCK = booleanPreferencesKey("auto_lock")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val HIDDEN_HASH = stringPreferencesKey("hidden_hash")
        val HIDDEN_IDS = stringSetPreferencesKey("hidden_ids")
    }

    private val draftsPrefs = context.getSharedPreferences("uchqun_drafts", Context.MODE_PRIVATE)

    val prefsFlow: Flow<AppPrefs> = context.uchqunDataStore.data.map { p ->
        AppPrefs(
            serverUrl = normalizeServerUrl(p[Keys.SERVER_URL] ?: AppPrefs.DEFAULT_SERVER_URL),
            lang = p[Keys.LANG] ?: "uz",
            themeMode = p[Keys.THEME] ?: "dark",
            accent = p[Keys.ACCENT] ?: "indigo",
            font = p[Keys.FONT] ?: "jakarta",
            fontSizeSp = p[Keys.FONT_SIZE] ?: 15.5f,
            wallpaper = p[Keys.WALLPAPER] ?: "aurora",
            customWallpaperUri = p[Keys.CUSTOM_WP] ?: "",
            showEdited = p[Keys.SHOW_EDITED] ?: true,
            showDeleted = p[Keys.SHOW_DELETED] ?: true,
            showPinBar = p[Keys.SHOW_PINBAR] ?: true,
            showMusicBar = p[Keys.SHOW_MUSICBAR] ?: true,
            soundEnabled = p[Keys.SOUND] ?: true,
            previewEnabled = p[Keys.PREVIEW] ?: true,
            compactMode = p[Keys.COMPACT] ?: false,
            calmMode = p[Keys.CALM] ?: false,
            dataSaver = p[Keys.DATA_SAVER] ?: false,
            hideMine = p[Keys.HIDE_MINE] ?: false,
            autoLockEnabled = p[Keys.AUTO_LOCK] ?: false,
            pinHash = p[Keys.PIN_HASH] ?: "",
            hiddenPassHash = p[Keys.HIDDEN_HASH] ?: "",
            hiddenChatIds = p[Keys.HIDDEN_IDS] ?: emptySet(),
        )
    }

    suspend fun updateServerUrl(url: String) {
        val clean = normalizeServerUrl(url)
        context.uchqunDataStore.edit { it[Keys.SERVER_URL] = clean }
    }

    suspend fun updateLang(lang: String) {
        context.uchqunDataStore.edit { it[Keys.LANG] = lang }
    }

    suspend fun updateTheme(mode: String) {
        context.uchqunDataStore.edit { it[Keys.THEME] = mode }
    }

    suspend fun updateAccent(accent: String) {
        context.uchqunDataStore.edit { it[Keys.ACCENT] = accent }
    }

    suspend fun updateFont(font: String) {
        context.uchqunDataStore.edit { it[Keys.FONT] = font }
    }

    suspend fun updateFontSize(sizeSp: Float) {
        context.uchqunDataStore.edit { it[Keys.FONT_SIZE] = sizeSp.coerceIn(13f, 21f) }
    }

    suspend fun updateWallpaper(wp: String, customUri: String? = null) {
        context.uchqunDataStore.edit {
            it[Keys.WALLPAPER] = wp
            if (customUri != null) it[Keys.CUSTOM_WP] = customUri
        }
    }

    suspend fun updateToggle(key: String, value: Boolean) {
        context.uchqunDataStore.edit {
            when (key) {
                "edited" -> it[Keys.SHOW_EDITED] = value
                "deleted" -> it[Keys.SHOW_DELETED] = value
                "pinbar" -> it[Keys.SHOW_PINBAR] = value
                "musicbar" -> it[Keys.SHOW_MUSICBAR] = value
                "sound" -> it[Keys.SOUND] = value
                "preview" -> it[Keys.PREVIEW] = value
                "compact" -> it[Keys.COMPACT] = value
                "calm" -> it[Keys.CALM] = value
                "saver" -> it[Keys.DATA_SAVER] = value
                "hidemine" -> it[Keys.HIDE_MINE] = value
                "autolock" -> it[Keys.AUTO_LOCK] = value
            }
        }
    }

    suspend fun setPin(pin: String?) {
        context.uchqunDataStore.edit {
            it[Keys.PIN_HASH] = if (pin.isNullOrEmpty()) "" else hashSecret(pin)
        }
    }

    suspend fun setHiddenPassword(pass: String?) {
        context.uchqunDataStore.edit {
            it[Keys.HIDDEN_HASH] = if (pass.isNullOrEmpty()) "" else hashSecret(pass)
        }
    }

    suspend fun toggleHiddenChat(chatId: String, hide: Boolean) {
        context.uchqunDataStore.edit {
            val cur = it[Keys.HIDDEN_IDS] ?: emptySet()
            it[Keys.HIDDEN_IDS] = if (hide) cur + chatId else cur - chatId
        }
    }

    fun saveDraft(chatId: String, text: String) {
        if (text.isBlank()) draftsPrefs.edit().remove(chatId).apply()
        else draftsPrefs.edit().putString(chatId, text).apply()
    }

    fun getDraft(chatId: String): String = draftsPrefs.getString(chatId, "") ?: ""

    companion object {
        fun normalizeServerUrl(raw: String): String {
            val trimmed = raw.trim().trimEnd('/')
            if (trimmed.isEmpty()) return AppPrefs.DEFAULT_SERVER_URL
            return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) trimmed
            else "https://$trimmed"
        }

        fun hashSecret(secret: String): String {
            val salt = ByteArray(16)
            SecureRandom().nextBytes(salt)
            val spec = PBEKeySpec(secret.toCharArray(), salt, 12000, 256)
            val hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            return "${Base64.encodeToString(salt, Base64.NO_WRAP)}:${Base64.encodeToString(hash, Base64.NO_WRAP)}"
        }

        fun verifySecret(secret: String, stored: String): Boolean {
            if (stored.isBlank() || !stored.contains(":")) return false
            return runCatching {
                val (sB64, hB64) = stored.split(":", limit = 2)
                val salt = Base64.decode(sB64, Base64.NO_WRAP)
                val expected = Base64.decode(hB64, Base64.NO_WRAP)
                val spec = PBEKeySpec(secret.toCharArray(), salt, 12000, 256)
                val actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
                actual.contentEquals(expected)
            }.getOrDefault(false)
        }
    }
}
