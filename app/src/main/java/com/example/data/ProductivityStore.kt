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
    val targetFilter: String = "all", // all, only_selected, except_selected
    val selectedChatIds: Set<String> = emptySet(),
    val selectedChatNames: Map<String, String> = emptyMap(),
    val presenceMode: String = "any", // any, offline, online
    val mode: String = "always", // always, schedule
    val startHour: Int = 22,
    val endHour: Int = 8,
    val cooldownMin: Int = 15,
    val defaultReply: String = "Assalomu alaykum! Hozir bandman, tez orada javob beraman.",
    val useDefaultWhenNoRule: Boolean = true,
    val rules: List<AutoReplyRule> = listOf(
        AutoReplyRule(keyword = "salom", reply = "Va alaykum assalom! Qanday yordam bera olaman?"),
        AutoReplyRule(keyword = "qayerdasan", reply = "Hozir yo‘ldaman, tez orada aloqaga chiqaman."),
    ),
)

data class QuickTemplate(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val text: String,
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

    fun updateAutoReply(transform: (AutoReplyConfig) -> AutoReplyConfig) {
        val next = transform(_autoReply.value)
        _autoReply.value = next
        saveAutoReply(next)
    }

    fun matchReply(chatId: String, chatKind: String, text: String, isUserOnline: Boolean = false): String? {
        val cfg = _autoReply.value
        if (!cfg.enabled) return null

        // Target filter (selected users / exclude selected users)
        when (cfg.targetFilter) {
            "only_selected" -> if (!cfg.selectedChatIds.contains(chatId)) return null
            "except_selected" -> if (cfg.selectedChatIds.contains(chatId)) return null
        }

        // Chat scope filter (skip only_selected users check so explicitly picked chats always work)
        if (cfg.targetFilter != "only_selected") {
            when (cfg.scope) {
                "private" -> if (chatKind != "user") return null
                "groups" -> if (chatKind != "group") return null
                else -> if (chatKind == "channel" || chatKind == "bot") return null
            }
        }

        // Presence filter (online / offline / any)
        when (cfg.presenceMode) {
            "offline" -> if (isUserOnline) return null
            "online" -> if (!isUserOnline) return null
        }

        // Schedule time window
        if (cfg.mode == "schedule") {
            val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val inRange = if (cfg.startHour <= cfg.endHour) {
                h in cfg.startHour until cfg.endHour
            } else {
                h >= cfg.startHour || h < cfg.endHour
            }
            if (!inRange) return null
        }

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
        val reply = matched?.reply
            ?: if (cfg.useDefaultWhenNoRule && cfg.defaultReply.isNotBlank()) cfg.defaultReply else return null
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

    private fun saveAutoReply(cfg: AutoReplyConfig) {
        val selIds = JSONArray().apply { cfg.selectedChatIds.forEach { put(it) } }
        val selNames = JSONObject().apply { cfg.selectedChatNames.forEach { (k, v) -> put(k, v) } }
        val o = JSONObject()
            .put("on", cfg.enabled)
            .put("scope", cfg.scope)
            .put("tfilter", cfg.targetFilter)
            .put("selIds", selIds)
            .put("selNames", selNames)
            .put("pmode", cfg.presenceMode)
            .put("mode", cfg.mode)
            .put("start", cfg.startHour)
            .put("end", cfg.endHour)
            .put("cd", cfg.cooldownMin)
            .put("def", cfg.defaultReply)
            .put("useDef", cfg.useDefaultWhenNoRule)
        val arr = JSONArray()
        cfg.rules.forEach { r ->
            arr.put(
                JSONObject()
                    .put("id", r.id)
                    .put("k", r.keyword)
                    .put("r", r.reply)
                    .put("ex", r.exact)
                    .put("on", r.enabled)
            )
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
            val selArr = o.optJSONArray("selIds") ?: JSONArray()
            val selIds = (0 until selArr.length()).mapNotNull { selArr.optString(it).takeIf(String::isNotBlank) }.toSet()
            val namesObj = o.optJSONObject("selNames") ?: JSONObject()
            val selNames = mutableMapOf<String, String>()
            namesObj.keys().forEach { k -> selNames[k] = namesObj.optString(k, k) }

            AutoReplyConfig(
                enabled = o.optBoolean("on", false),
                scope = o.optString("scope", "private"),
                targetFilter = o.optString("tfilter", "all"),
                selectedChatIds = selIds,
                selectedChatNames = selNames,
                presenceMode = o.optString("pmode", "any"),
                mode = o.optString("mode", "always"),
                startHour = o.optInt("start", 22),
                endHour = o.optInt("end", 8),
                cooldownMin = o.optInt("cd", 15),
                defaultReply = o.optString("def", "Assalomu alaykum! Hozir bandman, tez orada javob beraman."),
                useDefaultWhenNoRule = o.optBoolean("useDef", true),
                rules = rules,
            )
        }.getOrDefault(AutoReplyConfig())
    }

    private fun saveLogs(list: List<AutoReplyLogEntry>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(
                JSONObject()
                    .put("id", e.id)
                    .put("c", e.chatId)
                    .put("n", e.chatName)
                    .put("i", e.incoming)
                    .put("r", e.replySent)
                    .put("t", e.atSec)
            )
        }
        prefs.edit().putString("ar_logs", arr.toString()).apply()
    }

    private fun loadLogs(): List<AutoReplyLogEntry> {
        val raw = prefs.getString("ar_logs", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                AutoReplyLogEntry(
                    o.optString("id"),
                    o.optString("c"),
                    o.optString("n"),
                    o.optString("i"),
                    o.optString("r"),
                    o.optLong("t")
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveTemplates(list: List<QuickTemplate>) {
        val arr = JSONArray()
        list.forEach { t ->
            arr.put(JSONObject().put("id", t.id).put("ti", t.title).put("tx", t.text))
        }
        prefs.edit().putString("templates", arr.toString()).apply()
    }

    private fun loadTemplates(): List<QuickTemplate> {
        val raw = prefs.getString("templates", null) ?: return listOf(
            QuickTemplate(title = "Salom", text = "Assalomu alaykum! Yaxshimisiz?"),
            QuickTemplate(title = "Bandman", text = "Hozir biroz bandman, tez orada yozaman."),
            QuickTemplate(title = "Rahmat", text = "Katta rahmat!"),
        )
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                QuickTemplate(o.optString("id"), o.optString("ti"), o.optString("tx"))
            }
        }.getOrDefault(emptyList())
    }
}
