package com.gusdlcj.amatl

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private fun spA(c: Context) = c.getSharedPreferences("amatl_ai", Context.MODE_PRIVATE)

fun autoName(c: Context, p: Prov): String {
    val s = spA(c).getString("auto_" + p.id, "") ?: ""
    return if (s.isBlank()) "Automático" else s
}

fun forgetModel(c: Context, p: Prov) {
    spA(c).edit().remove("auto_" + p.id).apply()
}

private fun getJson(url: String, heads: Map<String, String>): JSONObject {
    val con = URL(url).openConnection() as HttpURLConnection
    heads.forEach { (k, v) -> con.setRequestProperty(k, v) }
    con.connectTimeout = 15000
    con.readTimeout = 20000
    if (con.responseCode !in 200..299) throw Exception("sin acceso")
    return JSONObject(con.inputStream.bufferedReader().readText())
}

private val HARD = listOf("embed", "whisper", "tts", "audio", "image", "imagen", "moderation", "realtime", "transcribe", "guard", "veo", "aqa")
private val SOFT = listOf("preview", "exp", "thinking", "live", "vision", "search", "gemma", "learnlm", "computer", "robotics", "omni")

private fun prefsOf(id: String): List<String> = when (id) {
    "gemini" -> listOf("flash-lite", "flash")
    "claude" -> listOf("haiku", "sonnet")
    "openai" -> listOf("mini", "gpt-4o")
    "deepseek" -> listOf("chat")
    "groq" -> listOf("8b", "70b", "llama")
    "mistral" -> listOf("small", "medium", "large")
    else -> listOf("mini", "grok")
}

private fun pick(ids: List<String>, prefs: List<String>): String? {
    for (strict in listOf(true, false)) {
        for (p in prefs) {
            val c = ids.filter { id ->
                val l = id.lowercase()
                l.contains(p) && HARD.none { l.contains(it) } && (!strict || SOFT.none { l.contains(it) })
            }.sortedDescending()
            if (c.isNotEmpty()) return c[0]
        }
    }
    return null
}

private fun detect(p: Prov, k: String): String? {
    val ids = ArrayList<String>()
    when (p.id) {
        "gemini" -> {
            val j = getJson("https://generativelanguage.googleapis.com/v1beta/models?pageSize=200", mapOf("x-goog-api-key" to k))
            val a = j.getJSONArray("models")
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                val m = o.optJSONArray("supportedGenerationMethods")
                var ok = false
                if (m != null) for (x in 0 until m.length()) if (m.getString(x) == "generateContent") ok = true
                if (ok) ids.add(o.getString("name").removePrefix("models/"))
            }
        }
        "claude" -> {
            val j = getJson("https://api.anthropic.com/v1/models?limit=100", mapOf("x-api-key" to k, "anthropic-version" to "2023-06-01"))
            val a = j.getJSONArray("data")
            for (i in 0 until a.length()) ids.add(a.getJSONObject(i).getString("id"))
        }
        else -> {
            val base = when (p.id) {
                "openai" -> "https://api.openai.com/v1"
                "deepseek" -> "https://api.deepseek.com"
                "groq" -> "https://api.groq.com/openai/v1"
                "mistral" -> "https://api.mistral.ai/v1"
                else -> "https://api.x.ai/v1"
            }
            val a = getJson(base + "/models", mapOf("Authorization" to "Bearer " + k)).getJSONArray("data")
            for (i in 0 until a.length()) ids.add(a.getJSONObject(i).getString("id"))
        }
    }
    return pick(ids, prefsOf(p.id))
}

fun resolveModel(c: Context, p: Prov): String {
    val cached = spA(c).getString("auto_" + p.id, "") ?: ""
    if (cached.isNotBlank()) return cached
    val found = try { detect(p, AI.key(c, p)) } catch (e: Exception) { null }
    if (found != null) spA(c).edit().putString("auto_" + p.id, found).apply()
    return found ?: p.models[0]
}
