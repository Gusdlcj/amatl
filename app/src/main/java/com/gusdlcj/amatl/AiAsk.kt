package com.gusdlcj.amatl

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object AI2 {
    private fun bad(s: String): Boolean {
        val l = s.lowercase()
        return l.contains("fragmento") || l.contains("no se reconoce") || l.contains("no puedo") || l.contains("no es posible")
    }

    private fun dir(c: Context, n: String) = File(c.filesDir, n).apply { mkdirs() }

    fun cached(c: Context, b: Book): String? {
        val s = AI.cached(c, b)
        return if (s == null || bad(s)) null else s
    }

    fun cachedRec(c: Context, b: Book): String? {
        val f = File(dir(c, "rec"), b.id + ".txt")
        return if (f.exists()) f.readText() else null
    }

    private fun call(c: Context, prompt: String, maxTok: Int): String {
        val p = AI.prov(c)
        val k = AI.key(c, p)
        if (k.isBlank()) throw Exception("Falta la clave de API")
        val m = resolveModel(c, p)
        val sysT = AI.sys(c) + " Responde siempre en " + Lang.aiName + ", sin disculpas ni avisos sobre falta de información."
        try {
            val r: Triple<String, Long, Long> = when (p.id) {
                "gemini" -> {
                    val body = JSONObject()
                        .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", sysT))))
                        .put("contents", JSONArray().put(JSONObject().put("role", "user")
                            .put("parts", JSONArray().put(JSONObject().put("text", prompt)))))
                        .put("generationConfig", JSONObject().put("maxOutputTokens", maxTok))
                    val j = AI.post("https://generativelanguage.googleapis.com/v1beta/models/" + m + ":generateContent",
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
                    val j = AI.post("https://api.anthropic.com/v1/messages",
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
                    val j = AI.post(AI.base(p.id) + "/chat/completions", mapOf("Authorization" to "Bearer " + k), body)
                    val u = j.optJSONObject("usage")
                    Triple(j.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content"),
                        u?.optLong("prompt_tokens") ?: 0L, u?.optLong("completion_tokens") ?: 0L)
                }
            }
            val out = r.first.trim()
            if (out.isEmpty()) throw Exception("Respuesta vacía")
            AI.record(c, p, m, r.second, r.third, "OK")
            return out
        } catch (e: Exception) {
            forgetModel(c, p)
            AI.record(c, p, m, 0L, 0L, e.message ?: "Error")
            throw (if (e is java.io.IOException) Exception("Sin conexión o el servidor no respondió") else e)
        }
    }

    private fun who(b: Book) = "«" + b.title + "»" + (if (b.author.isNotBlank()) " de " + b.author else "")

    fun describe(c: Context, b: Book): Result<String> = try {
        val ex = AI.excerpt(c, b).take(if (AI.safe(c)) 500 else 2000)
        val prompt = "Escribe en " + Lang.aiName + " una sinopsis de 3 a 4 frases, sin spoilers, del libro " + who(b) +
            ". Usa lo que sabes del libro. Si no estás seguro de cuál es, describe con cautela lo que sugieren el título y el autor, sin inventar personajes ni hechos. Nunca menciones fragmentos, registros ni falta de información. Responde solo con la sinopsis." +
            (if (ex.isNotBlank()) "\n\nContexto opcional, inicio del libro:\n" + ex else "")
        val out = call(c, prompt, 2048)
        File(dir(c, "desc"), b.id + ".txt").writeText(out)
        Result.success(out)
    } catch (e: Exception) { Result.failure(e) }

    fun recommend(c: Context, b: Book): Result<String> = try {
        val prompt = "Recomienda 4 libros parecidos a " + who(b) +
            ". Una línea por libro con este formato: Título — Autor: motivo en pocas palabras. Sin numerar y sin introducción."
        val out = call(c, prompt, 2048)
        File(dir(c, "rec"), b.id + ".txt").writeText(out)
        Result.success(out)
    } catch (e: Exception) { Result.failure(e) }
}
