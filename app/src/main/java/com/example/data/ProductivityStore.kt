package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

data class AutoReplyRule(
    val id: String = UUID.randomUUID().toString(),
    val keyword: String,
    val reply: String,
    val exact: Boolean = false,
    val enabled: Boolean = true,
)

data class AutoReplyLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val chatId: String,
    val chatName: String,
    val incoming: String,
    val replySent: String,
    val atSec: Long,
)

data class AutoReplyConfig(
    val enabled: Boolean = false,
    val scope: String = "private", // private, groups, all
    val mode: String = "always", // always, schedule
    val startHour: Int = 22,
    val endHour: Int = 8,
    val cooldownMin: Int = 15,
    val defaultReply: String = "Assalomu alaykum! Hozir bandman, tez orada javob beraman ⚡",
    val useDefaultWhenNoRule: Boolean = true,
    val rules: List<AutoReplyRule> = listOf(
        AutoReplyRule(keyword = "salom", reply = "Va alaykum assalom! Qanday yordam bera olaman? 😊"),
        AutoReplyRule(keyword = "qayerdasan", reply = "Hozir yo‘ldaman, tez orada aloqaga chiqaman!"),
        AutoReplyRule(keyword = "narx", reply = "Batafsil ma‘lumotni hozir ko‘rib yozib yuboraman."),
    ),
)

data class QuickTemplate(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val text: String,
)

data class QuickNote(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val updatedAt: Long = System.currentTimeMillis() / 1000L,
)

enum class CrmTag(val key: String, val label: String, val colorHex: Long) {
    NEW("new", "Yangi", 0xFF38BDF8),
    PAYMENT("payment", "To‘lov", 0xFFFFB703),
    VIP("vip", "VIP", 0xFFB565FF),
    DONE("done", "Yetkazildi", 0xFF10F5A0),
    LATER("later", "Keyinroq", 0xFFFB7185);

    companion object {
        fun fromKey(key: String): CrmTag? = entries.find { it.key == key }
    }
}

data class ChatCrmInfo(
    val chatId: String,
    val tagKey: String = "",
    val note: String = "",
)

data class ChatTaskCard(
    val id: String = UUID.randomUUID().toString(),
    val chatId: String,
    val msgId: Int = 0,
    val text: String,
    val done: Boolean = false,
    val createdAt: Long = System.currentTimeMillis() / 1000L,
)

class ProductivityStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("uchqun_plus", Context.MODE_PRIVATE)
    private val lastReplyMap = mutableMapOf<String, Long>()

    private val _autoReply = MutableStateFlow(loadAutoReply())
    val autoReply: StateFlow<AutoReplyConfig> = _autoReply.asStateFlow()

    private val _logs = MutableStateFlow(loadLogs())
    val logs: StateFlow<List<AutoReplyLogEntry>> = _logs.asStateFlow()

    private val _templates = MutableStateFlow(loadTemplates())
    val templates: StateFlow<List<QuickTemplate>> = _templates.asStateFlow()

    private val _notes = MutableStateFlow(loadNotes())
    val notes: StateFlow<List<QuickNote>> = _notes.asStateFlow()

    private val _crmMap = MutableStateFlow(loadCrm())
    val crmMap: StateFlow<Map<String, ChatCrmInfo>> = _crmMap.asStateFlow()

    private val _tasks = MutableStateFlow(loadTasks())
    val tasks: StateFlow<List<ChatTaskCard>> = _tasks.asStateFlow()

    fun setChatCrm(chatId: String, tagKey: String, note: String) {
        val next = _crmMap.value.toMutableMap()
        if (tagKey.isBlank() && note.isBlank()) next.remove(chatId)
        else next[chatId] = ChatCrmInfo(chatId, tagKey, note.trim())
        _crmMap.value = next
        saveCrm(next)
    }

    fun addChatTask(chatId: String, msgId: Int, text: String) {
        val clean = text.trim().take(200)
        if (clean.isEmpty()) return
        val next = listOf(ChatTaskCard(chatId = chatId, msgId = msgId, text = clean)) + _tasks.value
        _tasks.value = next
        saveTasks(next)
    }

    fun toggleChatTask(taskId: String) {
        val next = _tasks.value.map { if (it.id == taskId) it.copy(done = !it.done) else it }
        _tasks.value = next
        saveTasks(next)
    }

    fun deleteChatTask(taskId: String) {
        val next = _tasks.value.filterNot { it.id == taskId }
        _tasks.value = next
        saveTasks(next)
    }

    fun updateAutoReply(transform: (AutoReplyConfig) -> AutoReplyConfig) {
        val next = transform(_autoReply.value)
        _autoReply.value = next
        saveAutoReply(next)
    }

    fun matchReply(chatId: String, chatKind: String, text: String): String? {
        val cfg = _autoReply.value
        if (!cfg.enabled) return null

        // Scope filter
        when (cfg.scope) {
            "private" -> if (chatKind != "user") return null
            "groups" -> if (chatKind != "group") return null
            else -> if (chatKind == "channel" || chatKind == "bot") return null
        }

        // Schedule filter
        if (cfg.mode == "schedule") {
            val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val inRange = if (cfg.startHour <= cfg.endHour) {
                h in cfg.startHour until cfg.endHour
            } else {
                h >= cfg.startHour || h < cfg.endHour
            }
            if (!inRange) return null
        }

        // Cooldown filter
        val now = System.currentTimeMillis()
        val last = lastReplyMap[chatId] ?: 0L
        if (now - last < cfg.cooldownMin * 60_000L) return null

        val lower = text.trim().lowercase()
        val matched = cfg.rules.firstOrNull { rule ->
            if (!rule.enabled || rule.keyword.isBlank()) false
            else {
                val kw = rule.keyword.trim().lowercase()
                if (rule.exact) lower == kw else lower.contains(kw)
            }
        }
        val reply = matched?.reply ?: if (cfg.useDefaultWhenNoRule && cfg.defaultReply.isNotBlank()) cfg.defaultReply else return null
        lastReplyMap[chatId] = now
        return reply
    }

    fun recordAutoReplyLog(chatId: String, chatName: String, incoming: String, replySent: String) {
        val entry = AutoReplyLogEntry(
            chatId = chatId,
            chatName = chatName.ifBlank { chatId },
            incoming = incoming.take(80),
            replySent = replySent.take(120),
            atSec = System.currentTimeMillis() / 1000L
        )
        val next = (listOf(entry) + _logs.value).take(40)
        _logs.value = next
        saveLogs(next)
    }

    fun clearLogs() {
        _logs.value = emptyList()
        prefs.edit().remove("ar_logs").apply()
    }

    fun addTemplate(title: String, text: String) {
        val next = _templates.value + QuickTemplate(title = title.trim(), text = text.trim())
        _templates.value = next
        saveTemplates(next)
    }

    fun deleteTemplate(id: String) {
        val next = _templates.value.filterNot { it.id == id }
        _templates.value = next
        saveTemplates(next)
    }

    fun addOrUpdateNote(title: String, body: String, existingId: String? = null) {
        val now = System.currentTimeMillis() / 1000L
        val next = if (existingId != null) {
            _notes.value.map { if (it.id == existingId) it.copy(title = title, body = body, updatedAt = now) else it }
        } else {
            listOf(QuickNote(title = title, body = body, updatedAt = now)) + _notes.value
        }
        _notes.value = next
        saveNotes(next)
    }

    fun deleteNote(id: String) {
        val next = _notes.value.filterNot { it.id == id }
        _notes.value = next
        saveNotes(next)
    }

    private fun saveAutoReply(cfg: AutoReplyConfig) {
        val o = JSONObject()
            .put("on", cfg.enabled)
            .put("scope", cfg.scope)
            .put("mode", cfg.mode)
            .put("start", cfg.startHour)
            .put("end", cfg.endHour)
            .put("cd", cfg.cooldownMin)
            .put("def", cfg.defaultReply)
            .put("useDef", cfg.useDefaultWhenNoRule)
        val arr = JSONArray()
        cfg.rules.forEach { r ->
            arr.put(JSONObject().put("id", r.id).put("k", r.keyword).put("r", r.reply).put("ex", r.exact).put("on", r.enabled))
        }
        o.put("rules", arr)
        prefs.edit().putString("ar_cfg", o.toString()).apply()
    }

    private fun loadAutoReply(): AutoReplyConfig {
        val raw = prefs.getString("ar_cfg", null) ?: return AutoReplyConfig()
        return runCatching {
            val o = JSONObject(raw)
            val arr = o.optJSONArray("rules") ?: JSONArray()
            val rules = (0 until arr.length()).map { i ->
                val x = arr.getJSONObject(i)
                AutoReplyRule(
                    id = x.optString("id", UUID.randomUUID().toString()),
                    keyword = x.optString("k"),
                    reply = x.optString("r"),
                    exact = x.optBoolean("ex"),
                    enabled = x.optBoolean("on", true),
                )
            }
            AutoReplyConfig(
                enabled = o.optBoolean("on", false),
                scope = o.optString("scope", "private"),
                mode = o.optString("mode", "always"),
                startHour = o.optInt("start", 22),
                endHour = o.optInt("end", 8),
                cooldownMin = o.optInt("cd", 15),
                defaultReply = o.optString("def", "Assalomu alaykum! Hozir bandman, tez orada javob beraman ⚡"),
                useDefaultWhenNoRule = o.optBoolean("useDef", true),
                rules = rules,
            )
        }.getOrDefault(AutoReplyConfig())
    }

    private fun saveLogs(list: List<AutoReplyLogEntry>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(JSONObject().put("id", e.id).put("c", e.chatId).put("n", e.chatName).put("i", e.incoming).put("r", e.replySent).put("t", e.atSec))
        }
        prefs.edit().putString("ar_logs", arr.toString()).apply()
    }

    private fun loadLogs(): List<AutoReplyLogEntry> {
        val raw = prefs.getString("ar_logs", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                AutoReplyLogEntry(o.optString("id"), o.optString("c"), o.optString("n"), o.optString("i"), o.optString("r"), o.optLong("t"))
            }
        }.getOrDefault(emptyList())
    }

    private fun saveTemplates(list: List<QuickTemplate>) {
        val arr = JSONArray()
        list.forEach { t -> arr.put(JSONObject().put("id", t.id).put("ti", t.title).put("tx", t.text)) }
        prefs.edit().putString("templates", arr.toString()).apply()
    }

    private fun loadTemplates(): List<QuickTemplate> {
        val raw = prefs.getString("templates", null) ?: return listOf(
            QuickTemplate(title = "Salom", text = "Assalomu alaykum! Yaxshimisiz? 😊"),
            QuickTemplate(title = "Bandman", text = "Hozir biroz bandman, birozdan keyin yozaman."),
            QuickTemplate(title = "Rahmat", text = "Katta rahmat! Juda foydali bo‘ldi 🙏"),
            QuickTemplate(title = "Aloqa", text = "Savollaringiz bo‘lsa bemalol yozavering ⚡"),
        )
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                QuickTemplate(o.optString("id"), o.optString("ti"), o.optString("tx"))
            }
        }.getOrDefault(emptyList())
    }

    private fun saveNotes(list: List<QuickNote>) {
        val arr = JSONArray()
        list.forEach { n -> arr.put(JSONObject().put("id", n.id).put("ti", n.title).put("b", n.body).put("u", n.updatedAt)) }
        prefs.edit().putString("notes", arr.toString()).apply()
    }

    private fun loadNotes(): List<QuickNote> {
        val raw = prefs.getString("notes", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                QuickNote(o.optString("id"), o.optString("ti"), o.optString("b"), o.optLong("u"))
            }
        }.getOrDefault(emptyList())
    }

    private fun saveCrm(map: Map<String, ChatCrmInfo>) {
        val arr = JSONArray()
        map.values.forEach { c ->
            arr.put(JSONObject().put("id", c.chatId).put("tag", c.tagKey).put("note", c.note))
        }
        prefs.edit().putString("crm_map", arr.toString()).apply()
    }

    private fun loadCrm(): Map<String, ChatCrmInfo> {
        val raw = prefs.getString("crm_map", null) ?: return emptyMap()
        return runCatching {
            val arr = JSONArray(raw)
            buildMap {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val id = o.optString("id")
                    if (id.isNotBlank()) {
                        put(id, ChatCrmInfo(chatId = id, tagKey = o.optString("tag"), note = o.optString("note")))
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun saveTasks(list: List<ChatTaskCard>) {
        val arr = JSONArray()
        list.forEach { t ->
            arr.put(
                JSONObject()
                    .put("id", t.id)
                    .put("c", t.chatId)
                    .put("m", t.msgId)
                    .put("tx", t.text)
                    .put("d", t.done)
                    .put("ca", t.createdAt)
            )
        }
        prefs.edit().putString("chat_tasks", arr.toString()).apply()
    }

    private fun loadTasks(): List<ChatTaskCard> {
        val raw = prefs.getString("chat_tasks", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ChatTaskCard(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    chatId = o.optString("c"),
                    msgId = o.optInt("m", 0),
                    text = o.optString("tx"),
                    done = o.optBoolean("d", false),
                    createdAt = o.optLong("ca", 0L),
                )
            }
        }.getOrDefault(emptyList())
    }
}
