package com.gusdlcj.amatl

import java.io.File
import java.io.RandomAccessFile

fun dkey(s: String): String = s.trim().lowercase()

class SDict(val dir: File, val name: String) {
    private var idx: HashMap<String, Long>? = null
    private var seq = ""
    private var bits = 32
    private var dictFile: File? = null

    private fun load() {
        if (idx != null) return
        val fs = dir.listFiles() ?: emptyArray()
        fs.firstOrNull { it.name.endsWith(".ifo") }?.readLines()?.forEach {
            if (it.startsWith("sametypesequence=")) seq = it.substringAfter('=').trim()
            if (it.startsWith("idxoffsetbits=")) bits = it.substringAfter('=').trim().toIntOrNull() ?: 32
        }
        dictFile = fs.firstOrNull { it.name.endsWith(".dict") }
        val map = HashMap<String, Long>()
        val ix = fs.firstOrNull { it.name.endsWith(".idx") }
        if (ix != null) {
            val b = ix.readBytes()
            val ob = if (bits == 64) 8 else 4
            var p = 0
            while (p < b.size) {
                var e = p
                while (e < b.size && b[e] != 0.toByte()) e++
                if (e + 1 + ob + 4 > b.size) break
                val w = String(b, p, e - p, Charsets.UTF_8)
                var off = 0L
                for (k in 0 until ob) off = (off shl 8) or (b[e + 1 + k].toLong() and 0xFFL)
                var sz = 0L
                for (k in 0 until 4) sz = (sz shl 8) or (b[e + 1 + ob + k].toLong() and 0xFFL)
                map.putIfAbsent(dkey(w), (off shl 24) or (sz and 0xFFFFFFL))
                p = e + 1 + ob + 4
            }
        }
        idx = map
    }

    fun find(word: String): String? {
        load()
        val v = idx?.get(dkey(word)) ?: return null
        return read(v ushr 24, (v and 0xFFFFFFL).toInt())
    }

    private fun read(off: Long, size: Int): String? {
        val f = dictFile ?: return null
        return try {
            val buf = ByteArray(size)
            RandomAccessFile(f, "r").use { it.seek(off); it.readFully(buf) }
            toText(buf)
        } catch (e: Exception) { null }
    }

    private fun u4(b: ByteArray, p: Int): Int {
        var n = 0
        for (k in 0 until 4) n = (n shl 8) or (b[p + k].toInt() and 0xFF)
        return n
    }

    private fun toText(b: ByteArray): String {
        val out = StringBuilder()
        val types: String? = if (seq.isEmpty()) null else seq
        var p = 0
        var i = 0
        while (p < b.size) {
            val t: Char
            if (types == null) {
                t = b[p].toInt().toChar()
                p++
            } else {
                if (i >= types.length) break
                t = types[i]
            }
            val last = types != null && i == types.length - 1
            var s = p
            var e = b.size
            if (!last) {
                if (t.isLowerCase()) {
                    var q = p
                    while (q < b.size && b[q] != 0.toByte()) q++
                    e = q
                } else {
                    if (p + 4 > b.size) break
                    s = p + 4
                    e = minOf(b.size, s + u4(b, p))
                }
            }
            val raw = String(b, s, maxOf(0, e - s), Charsets.UTF_8)
            val txt = if (t == 'h' || t == 'x' || t == 'g') htmlToText(raw, true) else raw.trim()
            if (txt.isNotBlank()) out.append(txt).append('\n')
            p = if (!last && t.isLowerCase()) e + 1 else e
            i++
        }
        return out.toString().trim()
    }
}
