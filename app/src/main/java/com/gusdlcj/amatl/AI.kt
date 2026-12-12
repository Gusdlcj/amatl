package com.gusdlcj.amatl

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Prov(val id: String, val name: String, val models: List<String>, val keyHint: String, val url: String)

val PROVS = listOf(
    Prov("gemini", "Google Gemini", listOf("gemini-2.5-flash", "gemini-2.5-flash-lite"), "aistudio.google.com", "https://aistudio.google.com/apikey"),
    Prov("claude", "Anthropic Claude", listOf("claude-haiku-5-5", "claude-sonnet-5-5"), "console.anthropic.com", "https://console.anthropic.com/"),
    Prov("openai", "OpenAI", listOf("gpt-4o-mini", "gpt-4o"), "platform.openai.com", "https://platform.openai.com/api-keys"),
    Prov("deepseek", "DeepSeek", listOf("deepseek-chat"), "platform.deepseek.com", "https://platform.deepseek.com/api_keys"),
    Prov("groq", "Groq", listOf("llama-3.3-70b-versatile", "llama-3.1-8b-instant"), "console.groq.com", "https://console.groq.com/keys"),
    Prov("mistral", "Mistral", listOf("mistral-small-latest", "mistral-large-latest"), "console.mistral.ai", "https://console.mistral.ai/api-keys"),
    Prov("xai", "xAI Grok", listOf("grok-3-mini"), "console.x.ai", "https://console.x.ai/")
)

object AI {
    const val DEF_PROMPT = "Eres un bibliotecario experto. Escribes sinopsis claras, sin spoilers y sin inventar datos."

    private fun sp(c: Context) = c.getSharedPreferences("amatl_ai", Context.MODE_PRIVATE)
    fun prov(c: Context): Prov = PROVS.firstOrNull { it.id == sp(c).getString("prov", "gemini") } ?: PROVS[0]
    fun setProv(c: Context, id: String) { sp(c).edit().putString("prov", id).apply() }
    fun key(c: Context, p: Prov = prov(c)): String = sp(c).getString("key_" + p.id, "") ?: ""
    fun setKey(c: Context, k: String) { sp(c).edit().putString("key_" + prov(c).id, k.trim()).apply() }
    fun model(c: Context, p: Prov = prov(c)): String = sp(c).getString("model_" + p.id, p.models[0]) ?: p.models[0]
    fun setModel(c: Context, m: String) { sp(c).edit().putString("model_" + prov(c).id, m.trim()).apply() }
    fun safe(c: Context): Boolean = sp(c).getBoolean("safe", true)
    fun setSafe(c: Context, v: Boolean) { sp(c).edit().putBoolean("safe", v).apply() }
    fun sys(c: Context): String = sp(c).getString("sys", DEF_PROMPT) ?: DEF_PROMPT
    fun setSys(c: Context, s: String) { sp(c).edit().putString("sys", s).apply() }
    fun usage(c: Context): LongArray = longArrayOf(sp(c).getLong("u_in", 0L), sp(c).getLong("u_out", 0L))

    fun log(c: Context): List<String> = try {
        val a = JSONArray(sp(c).getString("log", "[]"))
        (0 until a.length()).map { a.getString(it) }
    } catch (e: Exception) { emptyList() }

    fun clearLog(c: Context) { sp(c).edit().remove("log").putLong("u_in", 0L).putLong("u_out", 0L).apply() }

    private fun record(c: Context, p: Prov, m: String, tin: Long, tout: Long, res: String) {
        val a = JSONArray()
        a.put(SimpleDateFormat("d MMM HH:mm", Locale.getDefault()).format(Date()) + " · " + p.name + " · " + m +
            " · " + tin + "→" + tout + " · " + res)
        log(c).take(29).forEach { a.put(it) }
        sp(c).edit().putString("log", a.toString())
            .putLong("u_in", usage(c)[0] + tin).putLong("u_out", usage(c)[1] + tout).apply()
    }

    private fun descFile(c: Context, b: Book) = File(File(c.filesDir, "desc").apply { mkdirs() }, b.id + ".txt")
    fun cached(c: Context, b: Book): String? {
        val f = descFile(c, b)
        return if (f.exists()) f.readText() else null
    }

    private fun excerpt(c: Context, b: Book): String {
        if (b.format != "epub") return ""
        val doc = openEpub(Library.bookFile(c, b)) ?: return ""
        return try {
            val sb = StringBuilder()
            for (p in doc.spine.drop(minOf(2, doc.spine.size - 1))) {
                val e = doc.zip.getEntry(p) ?: continue
                val html = doc.zip.getInputStream(e).bufferedReader().readText()
                val t = html.replace(Regex("(?s)<(script|style)[^>]*>.*?</\\1>"), " ")
                    .replace(Regex("<[^>]+>"), " ")
                    .replace(Regex("&[a-z#0-9]+;"), " ")
                    .replace(Regex("\\s+"), " ").trim()
                if (t.length > 200) {
                    sb.append(t.take(2500))
                    break
                }
            }
            sb.toString()
        } catch (e: Exception) { "" } finally {
            try { doc.zip.close() } catch (e: Exception) { }
        }
    }

    private fun post(url: String, heads: Map<String, String>, body: JSONObject): JSONObject {
        val con = URL(url).openConnection() as HttpURLConnection
        con.requestMethod = "POST"
        heads.forEach { (k, v) -> con.setRequestProperty(k, v) }
        con.setRequestProperty("content-type", "application/json")
        con.connectTimeout = 15000
        con.readTimeout = 45000
        con.doOutput = true
        con.outputStream.use { it.write(body.toString().toByteArray()) }
        val code = con.responseCode
        val txt = (if (code in 200..299) con.inputStream else con.errorStream)?.bufferedReader()?.readText() ?: ""
        if (code !in 200..299) throw Exception(
            when (code) {
                400 -> "Solicitud rechazada (revisa el modelo)"
                401, 403 -> "Clave inválida o sin permiso"
                404 -> "Modelo no encontrado"
                429 -> "Límite de uso alcanzado"
                else -> "Error " + code
            }
        )
        return JSONObject(txt)
    }

    private fun base(id: String): String = when (id) {
        "openai" -> "https://api.openai.com/v1"
        "deepseek" -> "https://api.deepseek.com"
        "groq" -> "https://api.groq.com/openai/v1"
        "mistral" -> "https://api.mistral.ai/v1"
        else -> "https://api.x.ai/v1"
    }

    fun describe(c: Context, b: Book): Result<String> {
        val p = prov(c)
        val m = resolveModel(c, p)
        return try {
            val k = key(c, p)
            if (k.isBlank()) throw Exception("Falta la clave de API")
            val safe = safe(c)
            val prompt = "Escribe en español una sinopsis breve (" + (if (safe) "2 a 3" else "3 a 5") +
                " frases, sin spoilers) del libro \"" + b.title + "\"" +
                (if (b.author.isNotBlank()) " de " + b.author else "") +
                ". Si no lo reconoces con seguridad, básate solo en este fragmento y no inventes datos. Responde solo con la sinopsis.\n\nFragmento:\n" +
                excerpt(c, b).take(if (safe) 600 else 2500)
            val maxTok = if (safe) 300 else 700
            val sysT = sys(c)
            val r: Triple<String, Long, Long> = when (p.id) {
                "gemini" -> {
                    val body = JSONObject()
                        .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", sysT))))
                        .put("contents", JSONArray().put(JSONObject().put("role", "user")
                            .put("parts", JSONArray().put(JSONObject().put("text", prompt)))))
                        .put("generationConfig", JSONObject().put("maxOutputTokens", 1024))
                    val j = post("https://generativelanguage.googleapis.com/v1beta/models/" + m + ":generateContent",
                        mapOf("x-goog-api-key" to k), body)
                    val parts = j.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts")
                    val sb = StringBuilder()
                    for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text", ""))
                    val u = j.optJSONObject("usageMetadata")
                    Triple(sb.toString(), u?.optLong("promptTokenCount") ?: 0L,
                        (u?.optLong("candidatesTokenCount") ?: 0L) + (u?.optLong("thoughtsTokenCount") ?: 0L))
                }
                "claude" -> {
                    val body = JSONObject().put("model", m).put("max_tokens", maxTok).put("system", sysT)
                        .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
                    val j = post("https://api.anthropic.com/v1/messages",
                        mapOf("x-api-key" to k, "anthropic-version" to "2023-06-01"), body)
                    val u = j.optJSONObject("usage")
                    Triple(j.getJSONArray("content").getJSONObject(0).getString("text"),
                        u?.optLong("input_tokens") ?: 0L, u?.optLong("output_tokens") ?: 0L)
                }
                else -> {
                    val body = JSONObject().put("model", m).put("max_tokens", maxTok)
                        .put("messages", JSONArray()
                            .put(JSONObject().put("role", "system").put("content", sysT))
                            .put(JSONObject().put("role", "user").put("content", prompt)))
                    val j = post(base(p.id) + "/chat/completions", mapOf("Authorization" to "Bearer " + k), body)
                    val u = j.optJSONObject("usage")
                    Triple(j.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content"),
                        u?.optLong("prompt_tokens") ?: 0L, u?.optLong("completion_tokens") ?: 0L)
                }
            }
            val out = r.first.trim()
            if (out.isEmpty()) throw Exception("Respuesta vacía")
            descFile(c, b).writeText(out)
            record(c, p, m, r.second, r.third, "OK")
            Result.success(out)
        } catch (e: Exception) {
            forgetModel(c, p); record(c, p, m, 0L, 0L, e.message ?: "Error")
            Result.failure(e)
        }
    }
}
