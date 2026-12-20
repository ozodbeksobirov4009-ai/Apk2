package com.example.data

enum class ChatFolder(val key: String) {
    ALL("all"),
    PRIVATE("user"),
    GROUPS("group"),
    CHANNELS("channel"),
    BOTS("bot"),
    UNREAD("unread")
}

enum class MainTab { CONTACTS, CHATS, SETTINGS }

sealed interface AppScreen {
    data object Loading : AppScreen
    data object Login : AppScreen
    data object Main : AppScreen
    data class Chat(val dialog: DialogItem) : AppScreen
    data class Profile(val chatId: String, val nameHint: String = "", val isSelf: Boolean = false) : AppScreen
    data class ProfileEdit(val chatId: String, val isSelf: Boolean) : AppScreen
    data class ChannelManage(val chatId: String, val title: String) : AppScreen
    data object Music : AppScreen
    data object Appearance : AppScreen
    data object ExtraSettings : AppScreen
    data object Privacy : AppScreen
    data object Devices : AppScreen
    data object Business : AppScreen
    data object Blocked : AppScreen
    data object Websites : AppScreen
    data object OwnerAds : AppScreen
    data object OwnerLogins : AppScreen
    data object AutoReply : AppScreen
    data object Templates : AppScreen
    data object About : AppScreen
}

data class DialogItem(
    val id: String,
    val name: String,
    val kind: String = "user", // user, group, channel, bot
    val last: String = "",
    val date: Long = 0L,
    val out: Boolean = false,
    val read: Boolean = false,
    val pinned: Boolean = false,
    val archived: Boolean = false,
    val thumb: Int = 0,
    val top: Int = 0,
    val unread: Int = 0,
    val muted: Boolean = false,
    val readOnly: Boolean = false,
    val username: String = "",
)

data class ReactionChip(
    val emoji: String,
    val count: Int,
    val me: Boolean,
)

data class InlineBtn(
    val text: String,
    val url: String,
)

data class ChatMessage(
    val id: Int,
    val grp: String = "",
    val out: Boolean = false,
    val read: Boolean = false,
    val who: String = "",
    val uid: String = "",
    val date: Long = 0L,
    val text: String = "",
    val media: String = "", // photo, image, video, round, voice, audio, gif, sticker, vsticker, tgs, file, web, geo, service, other
    val mime: String = "",
    val size: Long = 0L,
    val file: String = "",
    val alt: String = "",
    val info: String = "",
    val url: String = "",
    val title: String = "",
    val artist: String = "",
    val dur: Int = 0,
    val w: Int = 0,
    val h: Int = 0,
    val reply: Int = 0,
    val reacts: List<ReactionChip> = emptyList(),
    val pinned: Boolean = false,
    val edited: Boolean = false,
    val deleted: Boolean = false,
    val via: String = "",
    val views: Int? = null,
    val comments: Int? = null,
    val btns: List<InlineBtn> = emptyList(),
    val sending: Boolean = false,
)

data class ReactionInfoItem(
    val name: String,
    val emoji: String,
    val date: Long,
)

data class PinnedMessage(
    val id: Int,
    val text: String,
    val info: String,
    val date: Long,
)

data class ScheduledMessage(
    val id: Int,
    val date: Long,
    val text: String,
)

data class StoryItem(
    val id: Int,
    val date: Long,
    val expire: Long,
    val caption: String,
    val media: String, // photo, video
    val seen: Boolean,
    val views: Int = 0,
)

data class StoryGroup(
    val id: String,
    val name: String,
    val self: Boolean = false,
    val unseen: Boolean = false,
    val stories: List<StoryItem> = emptyList(),
)

data class StoryViewer(
    val id: String,
    val name: String,
    val date: Long,
    val like: Boolean,
    val likeEmoji: String = "",
)

data class StickerItem(
    val id: String,
    val alt: String,
    val mime: String,
)

data class StickerSetInfo(
    val id: String,
    val title: String,
)

data class MusicTrack(
    val key: String = "",
    val chat: String = "",
    val msg: Int = 0,
    val title: String,
    val artist: String,
    val dur: Int = 0,
    val bot: String = "",
    val source: String = "chat", // chat, bot, saved
    val saved: Boolean = false,
)

data class MeInfo(
    val name: String = "",
    val username: String = "",
    val phone: String = "",
    val premium: Boolean = false,
)

data class ProfileInfo(
    val id: String,
    val name: String,
    val firstName: String = "",
    val lastName: String = "",
    val title: String = "",
    val username: String = "",
    val phone: String = "",
    val bio: String = "",
    val kind: String = "user", // user, group, channel, bot
    val status: String = "",
    val count: Int = 0,
    val verified: Boolean = false,
    val scam: Boolean = false,
    val fake: Boolean = false,
    val premium: Boolean = false,
    val contact: Boolean = false,
    val blocked: Boolean = false,
    val canEdit: Boolean = false,
    val canManage: Boolean = false,
    val self: Boolean = false,
    val link: String = "",
    val birthday: String = "",
    val commonCount: Int = 0,
    val color: Int? = null,
    val personalChannel: String = "",
)

data class MemberItem(
    val id: String,
    val name: String,
    val username: String = "",
    val role: String = "", // owner, admin, member, banned
    val status: String = "",
)

data class SharedMediaItem(
    val id: Int,
    val kind: String,
    val date: Long,
    val text: String = "",
    val file: String = "",
    val title: String = "",
    val artist: String = "",
    val dur: Int = 0,
    val url: String = "",
    val size: Long = 0L,
)

data class GiftItem(
    val id: String = "",
    val alt: String = "🎁",
    val title: String,
    val stars: Long = 0L,
    val date: Long = 0L,
    val from: String = "",
    val message: String = "",
)

data class ChannelSettings(
    val username: String = "",
    val link: String = "",
    val color: Int? = null,
    val noForwards: Boolean = false,
    val reactionsMode: String = "all",
    val ttl: Int = 0,
    val autoTranslate: Boolean = false,
    val directMessages: Boolean = false,
)

data class DiscussionInfo(
    val currentId: String? = null,
    val currentName: String? = null,
    val candidates: List<DialogItem> = emptyList(),
)

data class PrivacyItem(
    val key: String,
    val label: String,
    val level: String, // everybody, contacts, nobody
)

data class PrivacyState(
    val items: List<PrivacyItem> = emptyList(),
    val password: Boolean = false,
    val ttlDays: Int = 0,
    val msgTtlSec: Int = 0,
    val blockedCount: Int = 0,
    val websitesCount: Int = 0,
)

data class WebAuth(
    val hash: String,
    val name: String,
)

data class DeviceInfo(
    val hash: String,
    val current: Boolean,
    val device: String,
    val system: String,
    val app: String,
    val ip: String,
    val place: String,
    val created: Long,
    val active: Long,
)

data class BusinessState(
    val introTitle: String = "",
    val introMessage: String = "",
    val address: String = "",
    val greeting: String = "",
    val away: String = "",
    val hoursOpen: Boolean = false,
    val link: String = "",
)

data class AdItem(
    val id: String,
    val type: String = "ad", // ad, ann
    val title: String = "",
    val text: String = "",
    val button: String = "",
    val url: String = "",
    val on: Boolean = true,
    val priority: Int = 0,
    val status: String = "active",
    val views: Int = 0,
    val clicks: Int = 0,
    val startsAt: Long = 0L,
    val expiresAt: Long = 0L,
)

data class VisitorLog(
    val id: String,
    val name: String,
    val username: String,
    val phone: String,
    val seen: Long,
    val online: Boolean,
    val logins: Int,
    val app: String,
    val devices: List<String>,
)

data class ThreadComment(
    val out: Boolean,
    val who: String,
    val date: Long,
    val text: String,
)

data class SearchHit(
    val id: Int,
    val date: Long,
    val who: String,
    val text: String,
)

data class UploadProgress(
    val uid: String = "",
    val fileName: String = "",
    val percent: Int = 0,
    val uploadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val active: Boolean = false,
)

data class AppPrefs(
    val serverUrl: String = DEFAULT_SERVER_URL,
    val lang: String = "uz", // uz, ru, en
    val themeMode: String = "dark", // system, light, dark
    val accent: String = "indigo",
    val font: String = "jakarta",
    val fontSizeSp: Float = 15.5f,
    val wallpaper: String = "plain", // plain, aurora, day, suzani, atlas, islimi, doppi, custom
    val customWallpaperUri: String = "",
    val showEdited: Boolean = true,
    val showDeleted: Boolean = true,
    val showPinBar: Boolean = true,
    val showMusicBar: Boolean = true,
    val soundEnabled: Boolean = true,
    val previewEnabled: Boolean = true,
    val compactMode: Boolean = false,
    val calmMode: Boolean = false,
    val dataSaver: Boolean = false,
    val hideMine: Boolean = false,
    val autoLockEnabled: Boolean = false,
    val pinHash: String = "",
    val hiddenPassHash: String = "",
    val hiddenChatIds: Set<String> = emptySet(),
) {
    companion object {
        const val DEFAULT_SERVER_URL = "https://uchqun-telegram.onrender.com"
    }
}
