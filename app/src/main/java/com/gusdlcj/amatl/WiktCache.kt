package com.gusdlcj.amatl

import android.content.Context
import java.io.File

fun wiktCached(c: Context, w: String, online: Boolean): String? {
    val dir = File(c.filesDir, "wcache").apply { mkdirs() }
    val f = File(dir, w.lowercase().replace(Regex("[^a-z0-9áéíóúüñ]"), "_") + ".txt")
    if (f.exists()) return f.readText()
    if (!online) return null
    val r = Dict.wikt(w) ?: return null
    try { f.writeText(r) } catch (e: Exception) { }
    return r
}
