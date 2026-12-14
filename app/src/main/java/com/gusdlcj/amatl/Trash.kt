package com.gusdlcj.amatl

import java.io.File

private val BAD = listOf("trash", "recycle", "papelera", "lost.dir", "thumbnail", "cache")

fun goodDir(d: File): Boolean {
    val n = d.name.lowercase()
    if (n == "android" || n.startsWith(".")) return false
    if (ScanCfg.ignored.contains(n)) return false
    return BAD.none { n.contains(it) }
}

fun isTrashFile(f: File): Boolean {
    val n = f.name.lowercase()
    return n.startsWith(".") || n.contains(".trashed") || n.contains("trash") || f.length() < ScanCfg.minBytes
}
