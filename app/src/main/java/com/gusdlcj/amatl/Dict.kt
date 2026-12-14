package com.gusdlcj.amatl

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.zip.GZIPInputStream

class DefRes(val src: String, val text: String)

object Dict {
    private val cache = HashMap<String, SDict>()

    fun root(c: Context): File = File(c.filesDir, "dicts").apply { mkdirs() }

    fun bookName(d: File): String {
        val ifo = d.listFiles()?.firstOrNull { it.name.endsWith(".ifo") } ?: return d.name
        val n = ifo.readLines().firstOrNull { it.startsWith("bookname=") }?.substringAfter('=')?.trim()
        return if (n.isNullOrEmpty()) d.name else n
    }

    fun list(c: Context): List<SDict> =
        (root(c).listFiles() ?: emptyArray()).filter { it.isDirectory }.sortedBy { it.name }
            .map { d -> cache.getOrPut(d.name) { SDict(d, bookName(d)) } }

    fun remove(d: SDict) {
        cache.remove(d.dir.name)
        d.dir.deleteRecursively()
    }

    fun online(c: Context): Boolean = c.getSharedPreferences("amatl", Context.MODE_PRIVATE).getBoolean("dict_online", true)

    fun setOnline(c: Context, v: Boolean) {
        c.getSharedPreferences("amatl", Context.MODE_PRIVATE).edit().putBoolean("dict_online", v).apply()
    }

    private fun fileName(c: Context, u: Uri): String {
        val n = c.contentResolver.query(u, null, null, null, null)?.use {
            if (it.moveToFirst()) {
                val i = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (i >= 0) it.getString(i) else null
            } else null
        }
        return (n ?: "x").lowercase()
    }

    fun import(c: Context, uris: List<Uri>): String {
        val names = uris.map { fileName(c, it) }
        val ifo = names.firstOrNull { it.endsWith(".ifo") } ?: return "Falta el archivo .ifo."
        val dn = ifo.removeSuffix(".ifo").replace(Regex("[^a-z0-9_.-]"), "_")
        val dir = File(root(c), dn)
        dir.deleteRecursively()
        dir.mkdirs()
        cache.remove(dn)
        try {
            uris.forEachIndexed { i, u ->
                val n = names[i]
                val out = when {
                    n.endsWith(".ifo") -> "d.ifo"
                    n.endsWith(".idx") || n.endsWith(".idx.gz") -> "d.idx"
                    n.endsWith(".dict") || n.endsWith(".dict.dz") -> "d.dict"
                    else -> null
                }
                if (out != null) {
                    val gz = n.endsWith(".gz") || n.endsWith(".dz")
                    c.contentResolver.openInputStream(u)?.use { ins ->
                        val src = if (gz) GZIPInputStream(ins) else ins
                        File(dir, out).outputStream().use { o -> src.copyTo(o) }
                    }
                }
            }
        } catch (e: Exception) {
            dir.deleteRecursively()
            return "No se pudo leer: " + (e.message ?: "error")
        }
        val ok = File(dir, "d.ifo").exists() && File(dir, "d.idx").exists() && File(dir, "d.dict").exists()
        if (!ok) {
            dir.deleteRecursively()
            return "Faltan archivos: se necesitan .ifo, .idx y .dict o .dict.dz."
        }
        return "Importado: " + bookName(dir)
    }

    private fun wikt(word: String): String? {
        val q = URLEncoder.encode(word.trim(), "UTF-8")
        val url = "https://es.wiktionary.org/w/api.php?action=query&prop=extracts&explaintext=1" +
            "&exsectionformat=plain&redirects=1&format=json&titles=" + q
        val con = URL(url).openConnection() as HttpURLConnection
        con.setRequestProperty("User-Agent", "Amatl/0.1 (https://github.com/Gusdlcj/amatl)")
        con.connectTimeout = 10000
        con.readTimeout = 15000
        if (con.responseCode !in 200..299) return null
        val pages = JSONObject(con.inputStream.bufferedReader().readText()).getJSONObject("query").getJSONObject("pages")
        val p = pages.getJSONObject(pages.keys().next())
        val t = p.optString("extract", "").trim()
        return if (t.isEmpty()) null else t.take(1800)
    }

    fun lookup(c: Context, raw: String, online: Boolean): List<DefRes> {
        val w = raw.trim().trim { !it.isLetterOrDigit() }
        val out = ArrayList<DefRes>()
        if (w.isEmpty()) return out
        val l = w.lowercase()
        val tries = ArrayList<String>()
        tries.add(l)
        tries.add(w)
        if (l.length > 3 && l.endsWith("es")) tries.add(l.dropLast(2))
        if (l.length > 2 && l.endsWith("s")) tries.add(l.dropLast(1))
        val uniq = tries.distinct()
        for (d in list(c)) {
            for (t in uniq) {
                val r = try { d.find(t) } catch (e: Exception) { null }
                if (r != null) {
                    out.add(DefRes(d.name, r))
                    break
                }
            }
        }
        if (out.isEmpty() && online) {
            for (t in uniq) {
                val r = try { wikt(t) } catch (e: Exception) { null }
                if (r != null) {
                    out.add(DefRes("Wikcionario", r))
                    break
                }
            }
        }
        return out
    }
}
