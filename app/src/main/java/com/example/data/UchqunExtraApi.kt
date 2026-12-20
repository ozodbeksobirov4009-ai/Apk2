package com.example.data

import android.net.Uri
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject

// Extension API methods covering Stickers, Stories, Music, Comments, Transcribe,
// Profile, Channel Manage, Privacy, Devices, Business, Gifts, Ads & Owner Admin.

suspend fun UchqunApiClient.getStickers(): Pair<List<StickerItem>, List<StickerSetInfo>> {
    val o = getJson("/api/stickers")
    val recent = parseStickers(o.optJSONArray("recent") ?: JSONArray())
    val setsArr = o.optJSONArray("sets") ?: JSONArray()
    val sets = (0 until setsArr.length()).map { i ->
        val s = setsArr.getJSONObject(i)
        StickerSetInfo(s.optString("id"), s.optString("title"))
    }
    return recent to sets
}

suspend fun UchqunApiClient.getStickerSet(setId: String): List<StickerItem> =
    parseStickers(getArray("/api/stickers/${Uri.encode(setId)}"))

private fun parseStickers(arr: JSONArray): List<StickerItem> =
    (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        StickerItem(o.optString("id"), o.optString("alt"), o.optString("mime"))
    }

suspend fun UchqunApiClient.sendSticker(chatId: String, docId: String) {
    postJson("/api/sticker/${Uri.encode(chatId)}", JSONObject().put("doc", docId))
}

// ---- Stories ----
suspend fun UchqunApiClient.getStories(): List<StoryGroup> {
    val raw = getRaw("/api/stories").trim()
    val arr = if (raw.startsWith("{")) {
        JSONObject(raw).optJSONArray("stories") ?: JSONObject(raw).optJSONArray("peerStories") ?: JSONArray()
    } else {
        JSONArray(raw)
    }
    val groups = (0 until arr.length()).mapNotNull { i ->
        val o = arr.getJSONObject(i)
        val sArr = o.optJSONArray("items") ?: o.optJSONArray("stories") ?: JSONArray()
        val items = (0 until sArr.length()).map { j ->
            val x = sArr.getJSONObject(j)
            StoryItem(
                id = x.optInt("id"),
                date = x.optLong("date"),
                expire = x.optLong("expire"),
                caption = x.optString("caption"),
                media = x.optString("media", "photo"),
                seen = x.optBoolean("seen"),
                views = x.optInt("views"),
            )
        }
        if (items.isEmpty()) return@mapNotNull null
        StoryGroup(
            id = o.optString("id"),
            name = o.optString("name").ifBlank { "Foydalanuvchi" },
            self = o.optBoolean("own", o.optBoolean("self", false)),
            unseen = items.any { !it.seen },
            stories = items,
        )
    }
    // Own story first, then unseen stories, then seen stories (Telegram order)
    return groups.sortedWith(compareByDescending<StoryGroup> { it.self }.thenByDescending { it.unseen })
}

suspend fun UchqunApiClient.markStoryRead(chatId: String, storyId: Int) {
    runCatching { postJson("/api/story-read/${Uri.encode(chatId)}", JSONObject().put("n", storyId)) }
}

suspend fun UchqunApiClient.getStoryViews(storyId: Int): Triple<Int, Int, List<StoryViewer>> {
    val o = getJson("/api/story-views/$storyId")
    val arr = o.optJSONArray("views") ?: JSONArray()
    val list = (0 until arr.length()).map { i ->
        val v = arr.getJSONObject(i)
        val likeRaw = v.opt("like")
        val likeEmoji = when (likeRaw) {
            is String -> likeRaw
            is Boolean -> if (likeRaw) "❤️" else ""
            else -> ""
        }
        StoryViewer(
            id = v.optString("id"),
            name = v.optString("name").ifBlank { "Nomsiz" },
            date = v.optLong("date"),
            like = likeEmoji.isNotBlank(),
            likeEmoji = likeEmoji,
        )
    }
    return Triple(o.optInt("count", list.size), o.optInt("likes"), list)
}

suspend fun UchqunApiClient.uploadStory(jpegBytes: ByteArray, caption: String = "") {
    val b64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
    postJson(
        "/api/upload/story/new",
        JSONObject().put("data", "data:image/jpeg;base64,$b64").put("caption", caption)
    )
}

// ---- Comments & Voice Transcribe ----
suspend fun UchqunApiClient.getThread(chatId: String, msgId: Int): Pair<String, List<ThreadComment>> {
    val o = getJson("/api/thread/${Uri.encode(chatId)}/$msgId")
    val arr = o.optJSONArray("list") ?: JSONArray()
    val list = (0 until arr.length()).map { i ->
        val x = arr.getJSONObject(i)
        ThreadComment(x.optBoolean("out"), x.optString("who"), x.optLong("date"), x.optString("text"))
    }
    return o.optString("name") to list
}

suspend fun UchqunApiClient.postThreadComment(chatId: String, msgId: Int, text: String) {
    postJson("/api/thread/${Uri.encode(chatId)}/$msgId", JSONObject().put("text", text))
}

suspend fun UchqunApiClient.startTranscribe(chatId: String, msgId: Int): Triple<String, String, Boolean> {
    val o = postJson("/api/transcribe/${Uri.encode(chatId)}/$msgId")
    return Triple(o.optString("id"), o.optString("text"), o.optBoolean("pending"))
}

suspend fun UchqunApiClient.pollTranscribe(tid: String): Pair<String, Boolean> {
    val o = getJson("/api/transcribe/${Uri.encode(tid)}")
    return o.optString("text") to o.optBoolean("pending")
}

// ---- Music ----
suspend fun UchqunApiClient.searchMusicChats(query: String): List<MusicTrack> =
    parseTracks(getArray("/api/music?q=${Uri.encode(query)}"), "chat")

suspend fun UchqunApiClient.searchMusicBots(query: String): List<MusicTrack> =
    parseTracks(getArray("/api/music-bots?q=${Uri.encode(query)}"), "bot")

suspend fun UchqunApiClient.getSavedMusic(): List<MusicTrack> =
    parseTracks(getArray("/api/music-saved"), "saved")

suspend fun UchqunApiClient.fetchMusicFromBot(key: String): Pair<String, Int> {
    val o = postJson("/api/music-get", JSONObject().put("key", key))
    return o.optString("chat", "bot") to o.optInt("msg")
}

suspend fun UchqunApiClient.saveMusicTrack(key: String = "", chat: String = "", msg: Int = 0) {
    val body = JSONObject()
    if (key.isNotEmpty()) body.put("key", key)
    else body.put("chat", chat).put("msg", msg)
    postJson("/api/music-save", body)
}

private fun parseTracks(arr: JSONArray, source: String): List<MusicTrack> =
    (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        MusicTrack(
            key = o.optString("key"),
            chat = o.optString("chat"),
            msg = o.optInt("msg"),
            title = o.optString("title").ifBlank { o.optString("file", "Audio") },
            artist = o.optString("artist", o.optString("performer")),
            dur = o.optInt("dur"),
            bot = o.optString("bot"),
            source = source,
            saved = source == "saved" || o.optBoolean("saved"),
        )
    }

// ---- Profile, Members, Shared Media & Gifts ----
suspend fun UchqunApiClient.getProfile(chatId: String): ProfileInfo {
    val o = getJson("/api/profile/${Uri.encode(chatId)}")
    return ProfileInfo(
        id = o.optString("id", chatId),
        name = o.optString("name"),
        firstName = o.optString("first", o.optString("firstName")),
        lastName = o.optString("last", o.optString("lastName")),
        title = o.optString("title", o.optString("name")),
        username = o.optString("username"),
        phone = o.optString("phone"),
        bio = o.optString("bio", o.optString("about")),
        kind = o.optString("kind", "user"),
        status = o.optString("status"),
        count = o.optInt("count", o.optInt("members")),
        verified = o.optBoolean("verified"),
        scam = o.optBoolean("scam"),
        fake = o.optBoolean("fake"),
        premium = o.optBoolean("premium"),
        contact = o.optBoolean("contact"),
        blocked = o.optBoolean("blocked"),
        canEdit = o.optBoolean("canEdit"),
        canManage = o.optBoolean("canManage"),
        self = o.optBoolean("self") || chatId == "me",
        link = o.optString("link"),
        birthday = o.optString("birthday"),
        commonCount = o.optInt("common"),
        color = if (o.has("color") && !o.isNull("color")) o.optInt("color") else null,
        personalChannel = o.optString("personal"),
    )
}

suspend fun UchqunApiClient.saveProfile(chatId: String, payload: JSONObject) {
    postJson("/api/profile/${Uri.encode(chatId)}", payload)
}

suspend fun UchqunApiClient.checkUsername(chatId: String, username: String): Boolean =
    getJson("/api/username-check/${Uri.encode(chatId)}?u=${Uri.encode(username)}").optBoolean("ok", false)

suspend fun UchqunApiClient.peerAction(chatId: String, action: String) {
    postJson("/api/peer/${Uri.encode(chatId)}", JSONObject().put("do", action))
}

suspend fun UchqunApiClient.addContact(chatId: String, firstName: String, lastName: String = "") {
    val body = JSONObject()
        .put("do", "addContact")
        .put("first", firstName.trim().ifBlank { "Nomsiz" })
        .put("last", lastName.trim())
    postJson("/api/peer/${Uri.encode(chatId)}", body)
}

suspend fun UchqunApiClient.getMembers(chatId: String): List<MemberItem> {
    val raw = getRaw("/api/members/${Uri.encode(chatId)}")
    val arr = if (raw.trimStart().startsWith("{")) {
        JSONObject(raw).optJSONArray("members") ?: JSONArray()
    } else {
        JSONArray(raw)
    }
    return (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        MemberItem(
            id = o.optString("id"),
            name = o.optString("name"),
            username = o.optString("username"),
            role = o.optString("role", ""),
            status = o.optString("status"),
        )
    }
}

suspend fun UchqunApiClient.getSharedCounters(chatId: String): Map<String, Int> {
    val o = getJson("/api/shared/${Uri.encode(chatId)}")
    val keys = listOf("photo", "video", "voice", "music", "file", "link", "gif")
    return keys.associateWith { o.optInt(it, 0) }
}

suspend fun UchqunApiClient.getSharedMedia(chatId: String, kind: String): List<SharedMediaItem> {
    val arr = getArray("/api/shared/${Uri.encode(chatId)}?kind=${Uri.encode(kind)}")
    return (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        SharedMediaItem(
            id = o.optInt("id"),
            kind = o.optString("media", o.optString("kind", kind)),
            date = o.optLong("date"),
            text = o.optString("text"),
            file = o.optString("file"),
            title = o.optString("title"),
            artist = o.optString("artist"),
            dur = o.optInt("dur"),
            url = o.optString("url"),
            size = o.optLong("size"),
        )
    }
}

suspend fun UchqunApiClient.getGifts(chatId: String): Pair<Int, List<GiftItem>> {
    val raw = getRaw("/api/gifts/${Uri.encode(chatId)}")
    val trimmed = raw.trimStart()
    val count: Int
    val arr: JSONArray
    if (trimmed.startsWith("{")) {
        val obj = JSONObject(raw)
        arr = obj.optJSONArray("gifts") ?: JSONArray()
        count = obj.optInt("count", arr.length())
    } else {
        arr = JSONArray(raw)
        count = arr.length()
    }
    val items = (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        val fromObj = o.optJSONObject("from")
        val fromName = fromObj?.optString("name").orEmpty().ifBlank { o.optString("from") }
        GiftItem(
            id = o.optString("id", "$i"),
            alt = o.optString("alt", "🎁").ifBlank { "🎁" },
            title = o.optString("title", "Hadya").ifBlank { "Hadya" },
            stars = o.optLong("stars"),
            date = o.optLong("date"),
            from = fromName,
            message = o.optString("text", o.optString("message")),
        )
    }
    return count to items
}

// ---- Channel Manage ----
suspend fun UchqunApiClient.getChannelSettings(chatId: String): ChannelSettings {
    val o = getJson("/api/channel-settings/${Uri.encode(chatId)}")
    return ChannelSettings(
        username = o.optString("username"),
        link = o.optString("link"),
        color = if (o.has("color") && !o.isNull("color")) o.optInt("color") else null,
        noForwards = o.optBoolean("noforwards"),
        reactionsMode = o.optString("reactions", "all"),
        ttl = o.optInt("ttl"),
        autoTranslate = o.optBoolean("translate"),
        directMessages = o.optBoolean("direct"),
    )
}

suspend fun UchqunApiClient.getDiscussion(chatId: String): DiscussionInfo {
    val o = getJson("/api/discussion/${Uri.encode(chatId)}")
    val cur = o.optJSONObject("current")
    val list = o.optJSONArray("list") ?: JSONArray()
    val candidates = (0 until list.length()).map { i ->
        val g = list.getJSONObject(i)
        DialogItem(id = g.optString("id"), name = g.optString("name"), kind = "group")
    }
    return DiscussionInfo(cur?.optString("id"), cur?.optString("name"), candidates)
}

suspend fun UchqunApiClient.manageChannel(chatId: String, payload: JSONObject): JSONObject =
    postJson("/api/upload/manage/${Uri.encode(chatId)}", payload)

// ---- Privacy, Devices, Business ----
suspend fun UchqunApiClient.getPrivacy(): PrivacyState {
    val o = getJson("/api/privacy")
    val arr = o.optJSONArray("items") ?: JSONArray()
    val items = (0 until arr.length()).map { i ->
        val x = arr.getJSONObject(i)
        PrivacyItem(x.optString("k"), x.optString("label", x.optString("k")), x.optString("level", "everybody"))
    }
    return PrivacyState(
        items = items,
        password = o.optBoolean("password"),
        ttlDays = o.optInt("accountTtl", o.optInt("days")),
        msgTtlSec = o.optInt("ttl"),
        blockedCount = o.optInt("blocked"),
        websitesCount = o.optInt("websites"),
    )
}

suspend fun UchqunApiClient.setPrivacy(key: String, level: String) {
    postJson("/api/privacy", JSONObject().put("k", key).put("level", level))
}

suspend fun UchqunApiClient.setMessageTtl(periodSec: Int) {
    postJson("/api/ttl", JSONObject().put("period", periodSec))
}

suspend fun UchqunApiClient.setAccountTtl(days: Int) {
    postJson("/api/account-ttl", JSONObject().put("days", days))
}

suspend fun UchqunApiClient.getBlockedUsers(): List<DialogItem> {
    val arr = getArray("/api/blocked")
    return (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        DialogItem(id = o.optString("id"), name = o.optString("name"))
    }
}

suspend fun UchqunApiClient.unblockUser(userId: String) {
    postJson("/api/unblock/${Uri.encode(userId)}")
}

suspend fun UchqunApiClient.getWebsites(): List<WebAuth> {
    val arr = getArray("/api/websites")
    return (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        WebAuth(o.optString("hash"), o.optString("name"))
    }
}

suspend fun UchqunApiClient.revokeWebsite(hash: String) {
    postJson("/api/websites", JSONObject().put("hash", hash))
}

suspend fun UchqunApiClient.getDevices(): Pair<Int, List<DeviceInfo>> {
    val o = getJson("/api/devices")
    val arr = o.optJSONArray("list") ?: JSONArray()
    val list = (0 until arr.length()).map { i ->
        val d = arr.getJSONObject(i)
        DeviceInfo(
            hash = d.optString("hash"),
            current = d.optBoolean("current"),
            device = d.optString("device"),
            system = d.optString("system"),
            app = d.optString("app"),
            ip = d.optString("ip"),
            place = d.optString("place"),
            created = d.optLong("created"),
            active = d.optLong("active"),
        )
    }
    return o.optInt("ttl", 180) to list
}

suspend fun UchqunApiClient.endDevice(hash: String) {
    postJson("/api/devices/end", JSONObject().put("hash", hash))
}

suspend fun UchqunApiClient.endAllOtherDevices() {
    postJson("/api/devices/end-all")
}

suspend fun UchqunApiClient.setDevicesTtl(days: Int) {
    postJson("/api/devices/ttl", JSONObject().put("days", days))
}

suspend fun UchqunApiClient.getBusiness(): BusinessState {
    val o = getJson("/api/business")
    val intro = o.optJSONObject("intro")
    return BusinessState(
        introTitle = intro?.optString("title").orEmpty(),
        introMessage = intro?.optString("message").orEmpty(),
        address = o.optString("address"),
        greeting = o.optString("greeting"),
        away = o.optString("away"),
        hoursOpen = o.has("hours") && !o.isNull("hours"),
        link = o.optString("link"),
    )
}

suspend fun UchqunApiClient.saveBusiness(payload: JSONObject) {
    postJson("/api/business", payload)
}

// ---- Ads & Owner Admin ----
suspend fun UchqunApiClient.getAds(): List<AdItem> = parseAds(getArray("/api/ads"))

suspend fun UchqunApiClient.trackAdEvent(id: String, event: String) {
    runCatching { postJson("/api/ads/event", JSONObject().put("id", id).put("e", event)) }
}

suspend fun UchqunApiClient.checkAdmin(): Boolean = runCatching {
    getJson("/api/admin/check").optBoolean("ok", false)
}.getOrDefault(false)

suspend fun UchqunApiClient.getAdminAds(): List<AdItem> = parseAds(getArray("/api/admin/ads"))

suspend fun UchqunApiClient.adminAdsAction(payload: JSONObject): JSONObject =
    postJson("/api/admin/ads", payload)

suspend fun UchqunApiClient.getAdminLogins(): List<VisitorLog> {
    val arr = getArray("/api/admin/logins")
    return (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        val devArr = o.optJSONArray("devices") ?: JSONArray()
        val devs = (0 until devArr.length()).map { devArr.optString(it) }
        VisitorLog(
            id = o.optString("id"),
            name = o.optString("name"),
            username = o.optString("username"),
            phone = o.optString("phone"),
            seen = o.optLong("seen"),
            online = o.optBoolean("online"),
            logins = o.optInt("logins", 1),
            app = o.optString("app"),
            devices = devs,
        )
    }
}

private fun parseAds(arr: JSONArray): List<AdItem> =
    (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        AdItem(
            id = o.optString("id"),
            type = o.optString("type", "ad"),
            title = o.optString("title"),
            text = o.optString("text"),
            button = o.optString("button"),
            url = o.optString("url"),
            on = o.optBoolean("on", true),
            priority = o.optInt("priority"),
            status = o.optString("status", "active"),
            views = o.optInt("views"),
            clicks = o.optInt("clicks"),
            startsAt = o.optLong("startsAt"),
            expiresAt = o.optLong("expiresAt"),
        )
    }
