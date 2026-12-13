package com.gusdlcj.amatl

import android.content.SharedPreferences
import android.webkit.WebView

class PageCalc(val cum: LongArray) {
    var cpp = 1800f
    var n = 0
}

val CUMS = HashMap<String, LongArray>()

fun htmlToText(html: String, breaks: Boolean): String {
    var t = html.replace(Regex("(?s)<(script|style)[^>]*>.*?</\\1>"), " ")
    t = t.replace(Regex("(?i)</(p|div|h[1-6]|li|tr|blockquote)>|<br\\s*/?>"), if (breaks) "\n" else " ")
    t = t.replace(Regex("<[^>]+>"), " ")
        .replace("&nbsp;", " ").replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
        .replace("&quot;", "\"").replace(Regex("&#?[a-zA-Z0-9]+;"), " ")
    return if (breaks) t.replace(Regex("[ \\t]+"), " ").replace(Regex("\\s*\n\\s*"), "\n").trim()
    else t.replace(Regex("\\s+"), " ").trim()
}

fun cumChars(d: EpubDoc): LongArray {
    val out = LongArray(d.spine.size + 1)
    for (i in d.spine.indices) {
        val len = try {
            val e = d.zip.getEntry(d.spine[i])
            if (e == null) 0 else htmlToText(d.zip.getInputStream(e).bufferedReader().readText(), false).length
        } catch (x: Exception) { 0 }
        out[i + 1] = out[i] + len
    }
    return out
}

fun pageReport(w: WebView?, id: String, ch: Int, frac: Float, d: EpubDoc, pc: PageCalc, cb: (Float, String) -> Unit) {
    val cum = pc.cum
    CUMS[id] = cum
    val total = cum[cum.size - 1].coerceAtLeast(1L)
    fun emit(np: Int) {
        val chars = cum[ch + 1] - cum[ch]
        if (np >= 1 && chars > 300L) {
            val s = chars.toFloat() / np
            pc.n += 1
            pc.cpp += (s - pc.cpp) / minOf(pc.n, 15)
        }
        val cpp = pc.cpp.coerceAtLeast(200f)
        val pages = Math.max(1, Math.round(total / cpp))
        val cur = Math.min(pages, Math.round(cum[ch] / cpp + frac * np) + 1)
        val prog = ((cum[ch] + frac * chars) / total).coerceIn(0f, 1f)
        cb(prog, "Pág. " + cur + "/" + pages)
    }
    if (w == null) emit(1)
    else w.evaluateJavascript("AM.pages()") { r -> emit(r?.trim()?.toIntOrNull() ?: 1) }
}

fun jumpTo2(sp: SharedPreferences, book: Book, label: String, f: Float): Boolean {
    if (book.format == "epub") {
        val cum = CUMS[book.id] ?: return false
        val total = cum[cum.size - 1]
        if (total <= 0L) return false
        val t = (f * total).toLong().coerceIn(0L, total - 1)
        var c = 0
        while (c < cum.size - 2 && cum[c + 1] <= t) c++
        val len = (cum[c + 1] - cum[c]).coerceAtLeast(1L)
        val fr = ((t - cum[c]).toFloat() / len).coerceIn(0f, 0.999f)
        sp.edit().putString("pos_" + book.id, "$c;$fr").apply()
        return true
    }
    return jumpTo(sp, book, label, f)
}
