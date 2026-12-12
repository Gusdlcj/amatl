package com.gusdlcj.amatl

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object AI {
    const val MODEL = "claude-haiku-5-5"

    private fun sp(c: Context) = c.getSharedPreferences("amatl_ai", Context.MODE_PRIVATE)
    fun key(c: Context): String = sp(c).getString("key", "") ?: ""
    fun setKey(c: Context, k: String) { sp(c).edit().putString("key", k.trim()).apply() }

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
                    sb.append(t.take(1500))
                    break
                }
            }
            sb.toString()
        } catch (e: Exception) { "" } finally {
            try { doc.zip.close() } catch (e: Exception) { }
        }
    }

    fun describe(c: Context, b: Book): Result<String> = try {
        val prompt = "Escribe en español una sinopsis breve (3 a 4 frases, sin spoilers) del libro \"" + b.title + "\"" +
            (if (b.author.isNotBlank()) " de " + b.author else "") +
            ". Si no lo reconoces con seguridad, básate solo en este fragmento y no inventes datos. Responde solo con la sinopsis.\n\nFragmento:\n" +
            excerpt(c, b)
        val body = JSONObject().put("model", MODEL).put("max_tokens", 400)
            .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
        val con = URL("https://api.anthropic.com/v1/messages").openConnection() as HttpURLConnection
        con.requestMethod = "POST"
        con.setRequestProperty("x-api-key", key(c))
        con.setRequestProperty("anthropic-version", "2023-06-01")
        con.setRequestProperty("content-type", "application/json")
        con.connectTimeout = 15000
        con.readTimeout = 40000
        con.doOutput = true
        con.outputStream.use { it.write(body.toString().toByteArray()) }
        val code = con.responseCode
        val stream = if (code in 200..299) con.inputStream else con.errorStream
        val txt = stream?.bufferedReader()?.readText() ?: ""
        if (code !in 200..299) throw Exception(if (code == 401) "Clave inválida" else "Error " + code)
        val out = JSONObject(txt).getJSONArray("content").getJSONObject(0).getString("text").trim()
        descFile(c, b).writeText(out)
        Result.success(out)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
