package com.gusdlcj.amatl

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class GBook(val id: Int, val title: String, val author: String, val epub: String, val cover: String, val lang: String)
class GPage(val items: List<GBook>, val next: String?)

object Store {
    var dir: File? = null
    var base = "https://gutendex.com/"
    val mem = java.util.concurrent.ConcurrentHashMap<String, String>()
    val covers = java.util.concurrent.ConcurrentHashMap<String, Bitmap>()

    fun open(u: String): HttpURLConnection {
        val c = URL(u).openConnection() as HttpURLConnection
        c.setRequestProperty("User-Agent", "Amatl/0.1 (https://github.com/Gusdlcj/amatl)")
        c.connectTimeout = 20000
        c.readTimeout = 40000
        c.instanceFollowRedirects = true
        return c
    }

    fun url(q: String, lang: String): String {
        var u = base + "books/?"
        if (lang.isNotEmpty()) u += "languages=" + lang + "&"
        if (q.isNotBlank()) u += "search=" + URLEncoder.encode(q.trim(), "UTF-8")
        return u
    }

    private fun flip(n: String): String {
        val p = n.split(",")
        return if (p.size == 2) p[1].trim() + " " + p[0].trim() else n.trim()
    }

    private fun raw(u: String): String {
        mem[u]?.let { return it }
        val f = dir?.let { File(it, "g_" + Math.abs(u.hashCode()) + ".json") }
        if (f != null && f.exists()) {
            if (System.currentTimeMillis() - f.lastModified() > 3600000L) StoreWarm.refresh(u, f)
            val t = f.readText()
            mem[u] = t
            return t
        }
        try {
            val c = open(u)
            if (c.responseCode !in 200..299) throw Exception("Error " + c.responseCode)
            val t = c.inputStream.bufferedReader().readText()
            mem[u] = t
            try { f?.writeText(t) } catch (e: Exception) { }
            return t
        } catch (e: Exception) {
            if (f != null && f.exists()) return f.readText()
            throw e
        }
    }

    fun fetch(u: String): GPage {
        val want = Regex("languages=([a-z]+)").find(u)?.groupValues?.get(1) ?: ""
        val j = JSONObject(raw(u))
        val a = j.getJSONArray("results")
        val out = ArrayList<GBook>()
        for (i in 0 until a.length()) {
            val o = a.getJSONObject(i)
            val f = o.optJSONObject("formats") ?: continue
            val ep = f.optString("application/epub+zip", "")
            if (ep.isEmpty()) continue
            val ls = o.optJSONArray("languages")
            val lang = if (ls != null && ls.length() > 0) ls.getString(0) else ""
            if (want.isNotEmpty() && lang != want) continue
            val au = o.optJSONArray("authors")
            val name = if (au != null && au.length() > 0) flip(au.getJSONObject(0).optString("name", "")) else ""
            out.add(GBook(o.getInt("id"), o.optString("title", "Sin título"), name, ep, f.optString("image/jpeg", ""), lang))
        }
        val nx = if (j.isNull("next")) "" else j.optString("next", "")
        return GPage(out, if (nx.isEmpty()) null else nx.replaceFirst("http://", "https://"))
    }

    fun cover(u: String): Bitmap? {
        if (u.isEmpty()) return null
        covers[u]?.let { return it }
        val f = dir?.let { File(it, "gc_" + Math.abs(u.hashCode()) + ".jpg") }
        if (f != null && f.exists()) {
            val d = BitmapFactory.decodeFile(f.path)
            if (d != null) {
                covers[u] = d
                return d
            }
        }
        return try {
            val bytes = open(u).inputStream.use { it.readBytes() }
            try { f?.writeBytes(bytes) } catch (e: Exception) { }
            val b = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            if (b != null) {
                if (covers.size > 60) covers.clear()
                covers[u] = b
            }
            b
        } catch (e: Exception) { null }
    }

    fun download(ctx: Context, g: GBook): File? {
        val f = File(ctx.cacheDir, "dl_" + g.id + ".epub")
        return try {
            val c = open(g.epub)
            if (c.responseCode !in 200..299) return null
            c.inputStream.use { i -> f.outputStream().use { o -> i.copyTo(o) } }
            if (f.length() < 2000L) {
                f.delete()
                null
            } else f
        } catch (e: Exception) {
            f.delete()
            null
        }
    }
}
