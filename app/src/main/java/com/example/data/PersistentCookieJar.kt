package com.example.data

import android.content.Context
import android.content.SharedPreferences
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

/**
 * Thread-safe SharedPreferences-backed CookieJar that persists HttpOnly `sid` and `tok`
 * session cookies across app restarts and shares them with Coil and MediaPlayer.
 */
class PersistentCookieJar(context: Context) : CookieJar {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("uchqun_cookies", Context.MODE_PRIVATE)
    private val store = ConcurrentHashMap<String, MutableList<Cookie>>()

    init {
        loadFromPrefs()
    }

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (cookies.isEmpty()) return
        val host = url.host
        val list = store.getOrPut(host) { mutableListOf() }
        synchronized(list) {
            for (cookie in cookies) {
                list.removeAll { it.name == cookie.name && it.path == cookie.path }
                if (cookie.expiresAt > System.currentTimeMillis() && cookie.value.isNotEmpty()) {
                    list.add(cookie)
                }
            }
        }
        persistToPrefs()
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val now = System.currentTimeMillis()
        val list = store[url.host] ?: return emptyList()
        val valid: List<Cookie>
        synchronized(list) {
            list.removeAll { it.expiresAt <= now }
            valid = list.filter { it.matches(url) }
        }
        return valid
    }

    fun cookieHeaderFor(url: HttpUrl): String {
        return loadForRequest(url).joinToString("; ") { "${it.name}=${it.value}" }
    }

    fun hasSession(url: HttpUrl): Boolean {
        return loadForRequest(url).any { it.name == "sid" || it.name == "tok" }
    }

    fun clearAll() {
        store.clear()
        prefs.edit().remove("jar").apply()
    }

    private fun persistToPrefs() {
        val root = JSONObject()
        for ((host, list) in store) {
            val arr = JSONArray()
            synchronized(list) {
                for (c in list) {
                    val o = JSONObject()
                    o.put("n", c.name)
                    o.put("v", c.value)
                    o.put("d", c.domain)
                    o.put("p", c.path)
                    o.put("e", c.expiresAt)
                    o.put("s", c.secure)
                    o.put("h", c.httpOnly)
                    arr.put(o)
                }
            }
            root.put(host, arr)
        }
        prefs.edit().putString("jar", root.toString()).apply()
    }

    private fun loadFromPrefs() {
        val raw = prefs.getString("jar", null) ?: return
        runCatching {
            val root = JSONObject(raw)
            val now = System.currentTimeMillis()
            val keys = root.keys()
            while (keys.hasNext()) {
                val host = keys.next()
                val arr = root.getJSONArray(host)
                val list = mutableListOf<Cookie>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val exp = o.optLong("e", 0L)
                    if (exp <= now) continue
                    val b = Cookie.Builder()
                        .name(o.getString("n"))
                        .value(o.getString("v"))
                        .domain(o.getString("d"))
                        .path(o.optString("p", "/"))
                        .expiresAt(exp)
                    if (o.optBoolean("s")) b.secure()
                    if (o.optBoolean("h")) b.httpOnly()
                    list.add(b.build())
                }
                if (list.isNotEmpty()) store[host] = list
            }
        }
    }
}
