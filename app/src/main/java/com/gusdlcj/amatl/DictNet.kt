package com.gusdlcj.amatl

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import org.tukaani.xz.XZInputStream
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream

class DictItem(val name: String, val title: String, val url: String, val size: Long)

object DictNet {
    private val L = mapOf(
        "spa" to "Español", "eng" to "Inglés", "fra" to "Francés", "deu" to "Alemán", "ita" to "Italiano",
        "por" to "Portugués", "cat" to "Catalán", "lat" to "Latín", "nld" to "Neerlandés", "rus" to "Ruso"
    )

    private fun title(n: String): String = n.split("-").joinToString(" → ") { L[it] ?: it }

    private fun open(u: String): HttpURLConnection {
        val c = URL(u).openConnection() as HttpURLConnection
        c.setRequestProperty("User-Agent", "Amatl/0.1 (https://github.com/Gusdlcj/amatl)")
        c.connectTimeout = 20000
        c.readTimeout = 60000
        return c
    }

    fun catalog(): List<DictItem> {
        val c = open("https://freedict.org/freedict-database.json")
        if (c.responseCode !in 200..299) throw Exception("Error " + c.responseCode)
        val txt = c.inputStream.bufferedReader().readText()
        val arr = if (txt.trimStart().startsWith("[")) JSONArray(txt)
        else JSONObject(txt).optJSONArray("dictionaries") ?: JSONArray()
        val out = ArrayList<DictItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val name = o.optString("name")
            if (!(name.startsWith("spa-") || name.endsWith("-spa"))) continue
            val rel = o.optJSONArray("releases") ?: continue
            for (j in 0 until rel.length()) {
                val r = rel.optJSONObject(j) ?: continue
                val u = r.optString("URL", r.optString("url"))
                if (r.optString("platform") == "stardict" && u.endsWith(".tar.xz")) {
                    out.add(DictItem(name, title(name), u, r.optString("size", "0").toLongOrNull() ?: 0L))
                    break
                }
            }
        }
        return out.sortedBy { it.name }
    }

    private fun full(i: InputStream, b: ByteArray): Boolean {
        var n = 0
        while (n < b.size) {
            val r = i.read(b, n, b.size - n)
            if (r < 0) return false
            n += r
        }
        return true
    }

    private fun copyN(i: InputStream, o: OutputStream, n: Long) {
        val b = ByteArray(65536)
        var left = n
        while (left > 0) {
            val r = i.read(b, 0, minOf(b.size.toLong(), left).toInt())
            if (r < 0) break
            o.write(b, 0, r)
            left -= r
        }
    }

    private fun skipN(i: InputStream, n: Long) {
        val b = ByteArray(8192)
        var left = n
        while (left > 0) {
            val r = i.read(b, 0, minOf(b.size.toLong(), left).toInt())
            if (r < 0) break
            left -= r
        }
    }

    private fun untar(ins: InputStream, dir: File) {
        val h = ByteArray(512)
        while (true) {
            if (!full(ins, h)) break
            if (h.all { it == 0.toByte() }) break
            val name = String(h, 0, 100, Charsets.UTF_8).trim { it == '\u0000' || it == ' ' }
            val sz = String(h, 124, 12, Charsets.US_ASCII).trim { it == '\u0000' || it == ' ' }.toLongOrNull(8) ?: 0L
            val type = h[156].toInt().toChar()
            val base = name.substringAfterLast('/').lowercase()
            val out = when {
                base.endsWith(".ifo") -> "d.ifo"
                base.endsWith(".idx.gz") -> "d.idx.gz"
                base.endsWith(".idx") -> "d.idx"
                base.endsWith(".dict.dz") -> "d.dict.dz"
                base.endsWith(".dict") -> "d.dict"
                else -> null
            }
            if ((type == '0' || type == '\u0000') && out != null) {
                File(dir, out).outputStream().use { copyN(ins, it, sz) }
            } else skipN(ins, sz)
            skipN(ins, (512 - sz % 512) % 512)
        }
    }

    private fun gunzip(f: File, to: File) {
        GZIPInputStream(f.inputStream()).use { i -> to.outputStream().use { o -> i.copyTo(o) } }
        f.delete()
    }

    fun install(c: Context, d: DictItem): String {
        val dir = File(Dict.root(c), d.name)
        dir.deleteRecursively()
        dir.mkdirs()
        try {
            val con = open(d.url)
            if (con.responseCode !in 200..299) throw Exception("Error " + con.responseCode)
            (if (d.url.endsWith(".gz") || d.url.endsWith(".tgz")) GZIPInputStream(BufferedInputStream(con.inputStream)) else XZInputStream(BufferedInputStream(con.inputStream))).use { untar(it, dir) }
            File(dir, "d.dict.dz").let { if (it.exists()) gunzip(it, File(dir, "d.dict")) }
            File(dir, "d.idx.gz").let { if (it.exists()) gunzip(it, File(dir, "d.idx")) }
        } catch (e: Exception) {
            dir.deleteRecursively()
            return "No se pudo descargar: " + (e.message ?: "error")
        }
        val ok = File(dir, "d.ifo").exists() && File(dir, "d.idx").exists() && File(dir, "d.dict").exists()
        if (!ok) {
            dir.deleteRecursively()
            return "El paquete no trae los archivos esperados."
        }
        return "Instalado: " + Dict.bookName(dir)
    }
}
