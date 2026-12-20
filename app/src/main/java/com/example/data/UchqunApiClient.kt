package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

class ApiException(val code: String, val httpCode: Int = 0) : Exception(code)

class UchqunApiClient(
    val cookieJar: PersistentCookieJar,
    @Volatile var baseUrl: String = AppPrefs.DEFAULT_SERVER_URL,
) {
    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val sseClient: OkHttpClient = httpClient.newBuilder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val octetMedia = "application/octet-stream".toMediaType()

    private fun url(path: String): String = baseUrl.trimEnd('/') + path

    fun photoUrl(chatId: String, big: Boolean = false): String =
        url("/api/photo/${Uri.encode(chatId)}" + if (big) "?big=1" else "")

    fun thumbUrl(chatId: String, msgId: Int): String =
        url("/api/thumb/${Uri.encode(chatId)}/$msgId")

    fun mediaUrl(chatId: String, msgId: Int): String =
        url("/api/media/${Uri.encode(chatId)}/$msgId")

    fun fileUrl(chatId: String, msgId: Int): String =
        url("/api/file/${Uri.encode(chatId)}/$msgId")

    fun stickerUrl(docId: String): String =
        url("/api/sticker/${Uri.encode(docId)}")

    fun storyUrl(chatId: String, storyId: Int): String =
        url("/api/story/${Uri.encode(chatId)}/$storyId")

    internal suspend fun getRaw(path: String): String = withContext(Dispatchers.IO) {
        val req = Request.Builder().url(url(path)).get().build()
        execute(req)
    }

    internal suspend fun getJson(path: String): JSONObject = JSONObject(getRaw(path))
    internal suspend fun getArray(path: String): JSONArray = JSONArray(getRaw(path))

    internal suspend fun postJson(path: String, body: JSONObject = JSONObject()): JSONObject =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url(url(path))
                .post(body.toString().toRequestBody(jsonMedia))
                .build()
            val raw = execute(req)
            if (raw.isBlank()) JSONObject() else JSONObject(raw)
        }

    internal suspend fun postArray(path: String, body: JSONObject = JSONObject()): JSONArray =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url(url(path))
                .post(body.toString().toRequestBody(jsonMedia))
                .build()
            JSONArray(execute(req))
        }

    private fun execute(request: Request): String {
        val resp = try {
            httpClient.newCall(request).execute()
        } catch (e: Exception) {
            throw ApiException("NETWORK_ERROR")
        }
        return resp.use { r ->
            val body = r.body?.string().orEmpty()
            if (!r.isSuccessful) {
                val errCode = runCatching {
                    JSONObject(body).optString("error")
                }.getOrDefault("").ifBlank { "HTTP_${r.code}" }
                throw ApiException(errCode, r.code)
            }
            body
        }
    }

    // ---- Health & Auth ----
    suspend fun healthCheck(): Boolean = runCatching {
        getJson("/healthz").optBoolean("ok", false)
    }.getOrDefault(false)

    suspend fun sendHello() {
        runCatching { postJson("/api/hello", JSONObject().put("app", "ilova")) }
    }

    suspend fun sendCode(phone: String): JSONObject =
        postJson("/api/send-code", JSONObject().put("phone", phone))

    suspend fun submitCode(code: String): Boolean {
        val r = postJson("/api/code", JSONObject().put("code", code))
        return r.optBoolean("password", false)
    }

    suspend fun submitPassword(password: String) {
        postJson("/api/password", JSONObject().put("password", password))
    }

    suspend fun logout() {
        runCatching { postJson("/api/logout") }
        cookieJar.clearAll()
    }

    suspend fun getMe(): MeInfo {
        val o = getJson("/api/me")
        return MeInfo(
            name = o.optString("name"),
            username = o.optString("username"),
            phone = o.optString("phone"),
            premium = o.optBoolean("premium"),
        )
    }

    // ---- Dialogs, Contacts & Search ----
    suspend fun getDialogs(): List<DialogItem> = parseDialogs(getArray("/api/dialogs"))

    suspend fun getArchived(): List<DialogItem> = parseDialogs(getArray("/api/archived"))

    suspend fun getContacts(): List<DialogItem> {
        val arr = getArray("/api/contacts")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            DialogItem(id = o.optString("id"), name = o.optString("name"), kind = "user")
        }
    }

    suspend fun globalSearch(query: String): List<DialogItem> {
        if (query.trim().length < 2) return emptyList()
        val arr = getArray("/api/search?q=${Uri.encode(query.trim())}")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            DialogItem(
                id = o.optString("id"),
                name = o.optString("name"),
                kind = o.optString("kind", "user"),
                username = o.optString("username"),
                readOnly = o.optBoolean("readOnly"),
            )
        }
    }

    private fun parseDialogs(arr: JSONArray): List<DialogItem> =
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            DialogItem(
                id = o.optString("id"),
                name = o.optString("name"),
                kind = o.optString("kind", "user"),
                last = o.optString("last"),
                date = o.optLong("date"),
                out = o.optBoolean("out"),
                read = o.optBoolean("read"),
                pinned = o.optBoolean("pinned"),
                archived = o.optBoolean("archived"),
                thumb = o.optInt("thumb"),
                top = o.optInt("top"),
                unread = o.optInt("unread"),
                muted = o.optBoolean("muted"),
                readOnly = o.optBoolean("readOnly"),
            )
        }

    suspend fun muteChat(chatId: String, mute: Boolean) {
        postJson("/api/mute/${Uri.encode(chatId)}", JSONObject().put("on", mute))
    }

    suspend fun archiveChat(chatId: String, archive: Boolean) {
        postJson("/api/archive/${Uri.encode(chatId)}", JSONObject().put("on", archive))
    }

    suspend fun deleteDialog(chatId: String, leave: Boolean = false) {
        postJson("/api/dialog-delete/${Uri.encode(chatId)}", JSONObject().put("leave", leave))
    }

    // ---- Messages ----
    suspend fun getMessages(chatId: String): List<ChatMessage> =
        parseMessages(getArray("/api/messages/${Uri.encode(chatId)}"))

    suspend fun getAround(chatId: String, msgId: Int? = null, date: Long? = null): Pair<Int, List<ChatMessage>> {
        val qs = buildString {
            if (msgId != null) append("msg=$msgId")
            if (date != null) {
                if (isNotEmpty()) append("&")
                append("date=$date")
            }
        }
        val o = getJson("/api/around/${Uri.encode(chatId)}?$qs")
        return o.optInt("target") to parseMessages(o.optJSONArray("list") ?: JSONArray())
    }

    suspend fun chatSearch(chatId: String, query: String): List<SearchHit> {
        val o = getJson("/api/chat-search/${Uri.encode(chatId)}?q=${Uri.encode(query)}")
        val arr = o.optJSONArray("items") ?: JSONArray()
        return (0 until arr.length()).map { i ->
            val x = arr.getJSONObject(i)
            SearchHit(x.optInt("id"), x.optLong("date"), x.optString("who"), x.optString("text"))
        }
    }

    suspend fun getFirstMessage(chatId: String): Pair<Long, String> {
        val o = getJson("/api/first/${Uri.encode(chatId)}")
        return o.optLong("date") to o.optString("text")
    }

    private fun parseMessages(arr: JSONArray): List<ChatMessage> =
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val reactsArr = o.optJSONArray("reacts") ?: JSONArray()
            val reacts = (0 until reactsArr.length()).map { j ->
                val r = reactsArr.getJSONObject(j)
                ReactionChip(r.optString("e"), r.optInt("n"), r.optBoolean("me"))
            }
            val btnsArr = o.optJSONArray("btns") ?: JSONArray()
            val btns = (0 until btnsArr.length()).map { j ->
                val b = btnsArr.getJSONObject(j)
                InlineBtn(b.optString("t"), b.optString("u"))
            }
            ChatMessage(
                id = o.optInt("id"),
                grp = o.optString("grp"),
                out = o.optBoolean("out"),
                read = o.optBoolean("read"),
                who = o.optString("who"),
                uid = o.optString("uid"),
                date = o.optLong("date"),
                text = o.optString("text"),
                media = o.optString("media"),
                mime = o.optString("mime"),
                size = o.optLong("size"),
                file = o.optString("file"),
                alt = o.optString("alt"),
                info = o.optString("info"),
                url = o.optString("url"),
                title = o.optString("title"),
                artist = o.optString("artist"),
                dur = o.optInt("dur"),
                w = o.optInt("w"),
                h = o.optInt("h"),
                reply = o.optInt("reply"),
                reacts = reacts,
                pinned = o.optBoolean("pinned"),
                edited = o.optBoolean("edited"),
                deleted = o.optBoolean("deleted"),
                via = o.optString("via"),
                views = if (o.has("views") && !o.isNull("views")) o.optInt("views") else null,
                comments = if (o.has("comments") && !o.isNull("comments")) o.optInt("comments") else null,
                btns = btns,
            )
        }

    suspend fun sendMessage(chatId: String, text: String, replyTo: Int = 0, scheduleAt: Long = 0L) {
        val body = JSONObject().put("text", text)
        if (replyTo > 0) body.put("reply", replyTo)
        if (scheduleAt > 0L) body.put("at", scheduleAt)
        postJson("/api/messages/${Uri.encode(chatId)}", body)
    }

    suspend fun editMessage(chatId: String, msgId: Int, text: String) {
        postJson("/api/edit/${Uri.encode(chatId)}", JSONObject().put("msg", msgId).put("text", text))
    }

    suspend fun deleteMessage(chatId: String, msgId: Int, forAll: Boolean) {
        postJson("/api/delete/${Uri.encode(chatId)}", JSONObject().put("msg", msgId).put("all", forAll))
    }

    suspend fun markRead(chatId: String) {
        runCatching { postJson("/api/read/${Uri.encode(chatId)}") }
    }

    suspend fun toggleReaction(chatId: String, msgId: Int, emoji: String) {
        postJson("/api/react/${Uri.encode(chatId)}", JSONObject().put("msg", msgId).put("emoji", emoji))
    }

    suspend fun getReactionInfo(chatId: String, msgId: Int): List<ReactionInfoItem> {
        val arr = getArray("/api/reactinfo/${Uri.encode(chatId)}/$msgId")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            ReactionInfoItem(
                name = o.optString("name", o.optString("who")),
                emoji = o.optString("e", o.optString("emoji")),
                date = o.optLong("date"),
            )
        }
    }

    suspend fun getPinnedMessages(chatId: String): List<PinnedMessage> {
        val arr = getArray("/api/pinned/${Uri.encode(chatId)}")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            PinnedMessage(o.optInt("id"), o.optString("text"), o.optString("info"), o.optLong("date"))
        }
    }

    suspend fun pinMessage(chatId: String, msgId: Int, on: Boolean) {
        postJson("/api/pin/${Uri.encode(chatId)}", JSONObject().put("msg", msgId).put("on", on))
    }

    suspend fun forwardMessage(fromChatId: String, msgId: Int, toChatId: String, anon: Boolean) {
        postJson(
            "/api/forward/${Uri.encode(fromChatId)}",
            JSONObject().put("msg", msgId).put("to", toChatId).put("anon", anon)
        )
    }

    suspend fun saveMessage(chatId: String, msgId: Int) {
        postJson("/api/save/${Uri.encode(chatId)}", JSONObject().put("msg", msgId))
    }

    suspend fun getScheduled(chatId: String): List<ScheduledMessage> {
        val arr = getArray("/api/scheduled/${Uri.encode(chatId)}")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            ScheduledMessage(o.optInt("id"), o.optLong("date"), o.optString("text"))
        }
    }

    suspend fun manageScheduled(chatId: String, msgId: Int, sendNow: Boolean) {
        postJson("/api/scheduled/${Uri.encode(chatId)}", JSONObject().put("msg", msgId).put("now", sendNow))
    }

    // ---- Media & Chunked Uploads ----
    suspend fun uploadBase64Photo(chatId: String, fileName: String, bytes: ByteArray, caption: String, asFile: Boolean) {
        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        val fileObj = JSONObject().put("name", fileName).put("data", "data:image/jpeg;base64,$b64")
        val body = JSONObject()
            .put("files", JSONArray().put(fileObj))
            .put("caption", caption)
            .put("asFile", asFile)
        postJson("/api/upload/${Uri.encode(chatId)}", body)
    }

    suspend fun uploadVoiceNote(chatId: String, fileName: String, bytes: ByteArray, durSec: Int) {
        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        val body = JSONObject()
            .put("name", fileName)
            .put("data", "data:audio/mp4;base64,$b64")
            .put("voice", true)
            .put("dur", durSec)
        postJson("/api/upload/${Uri.encode(chatId)}", body)
    }

    suspend fun uploadFileChunked(
        context: Context,
        chatId: String,
        uri: Uri,
        fileName: String,
        mime: String,
        size: Long,
        caption: String,
        cancelled: AtomicBoolean,
        onProgress: (UploadProgress) -> Unit,
    ) = withContext(Dispatchers.IO) {
        val chunkSize = 4 * 1024 * 1024
        val startBody = JSONObject()
            .put("name", fileName)
            .put("size", size)
            .put("mime", mime)
            .put("caption", caption)
        val started = postJson("/api/up/start/${Uri.encode(chatId)}", startBody)
        val uid = started.optString("uid")
        if (uid.isBlank()) throw ApiException("UPLOAD_START_FAILED")

        val stream: InputStream = context.contentResolver.openInputStream(uri)
            ?: throw ApiException("FILE_READ_ERROR")
        stream.use { input ->
            val buf = ByteArray(chunkSize)
            var index = 0
            var sent = 0L
            while (true) {
                if (cancelled.get()) {
                    runCatching { postJson("/api/up/cancel/${Uri.encode(uid)}") }
                    return@withContext
                }
                var filled = 0
                while (filled < chunkSize) {
                    val read = input.read(buf, filled, chunkSize - filled)
                    if (read <= 0) break
                    filled += read
                }
                if (filled <= 0) break
                val part = if (filled == buf.size) buf else buf.copyOf(filled)
                val req = Request.Builder()
                    .url(url("/api/up/chunk/${Uri.encode(uid)}?n=$index"))
                    .put(part.toRequestBody(octetMedia))
                    .build()
                execute(req)
                sent += filled
                index++
                val pct = if (size > 0) ((sent * 100) / size).toInt().coerceIn(0, 99) else 50
                onProgress(UploadProgress(uid, fileName, pct, sent, size, true))
            }
        }
        postJson("/api/up/done/${Uri.encode(uid)}", JSONObject().put("caption", caption))
        onProgress(UploadProgress(uid, fileName, 100, size, size, false))
    }

    suspend fun cancelUpload(uid: String) {
        if (uid.isNotBlank()) runCatching { postJson("/api/up/cancel/${Uri.encode(uid)}") }
    }

    // ---- Ghost Mode ----
    suspend fun getGhostMode(): Boolean = getJson("/api/ghost").optBoolean("on", false)
    suspend fun setGhostMode(on: Boolean): Boolean =
        postJson("/api/ghost", JSONObject().put("on", on)).optBoolean("on", false)

    // ---- SSE Live Events ----
    fun streamEvents(
        onChatChanged: (String) -> Unit,
        onIncoming: (String, String) -> Unit,
        isCancelled: () -> Boolean,
    ) {
        val req = Request.Builder()
            .url(url("/api/events"))
            .header("Accept", "text/event-stream")
            .get()
            .build()
        runCatching {
            sseClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return
                val source = resp.body?.byteStream() ?: return
                val reader = BufferedReader(InputStreamReader(source, Charsets.UTF_8))
                var currentEvent = ""
                while (!isCancelled()) {
                    val line = reader.readLine() ?: break
                    when {
                        line.startsWith("event:") -> currentEvent = line.removePrefix("event:").trim()
                        line.startsWith("data:") -> {
                            val data = line.removePrefix("data:").trim()
                            if (currentEvent == "in") {
                                runCatching {
                                    val o = JSONObject(data)
                                    onIncoming(o.optString("id"), o.optString("text"))
                                }
                            } else if (data.isNotEmpty()) {
                                onChatChanged(data)
                            }
                            currentEvent = ""
                        }
                        line.isEmpty() -> currentEvent = ""
                    }
                }
            }
        }
    }
}
