package com.gusdlcj.amatl

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.Settings
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URL
import java.net.URLDecoder
import java.util.UUID
import java.util.zip.ZipFile

val FORMATS = setOf("epub", "pdf", "cbz")

data class Book(
    val id: String, val title: String, val author: String,
    val file: String, val format: String, val hasCover: Boolean, val src: String
)

data class Found(val path: String, val name: String, val size: Long)

class Meta(val title: String?, val author: String?, val cover: Bitmap?)

fun hasStorage(c: Context): Boolean =
    if (Build.VERSION.SDK_INT >= 30) Environment.isExternalStorageManager()
    else c.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED

fun askStorage(c: Context) {
    if (Build.VERSION.SDK_INT >= 30) {
        c.startActivity(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
            Uri.parse("package:" + c.packageName)))
    } else {
        (c as Activity).requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 1)
    }
}

object Library {
    private fun store(c: Context) = File(c.filesDir, "library.json")
    fun bookFile(c: Context, b: Book) = File(File(c.filesDir, "books"), b.file)
    fun coverFile(c: Context, b: Book) = File(File(c.filesDir, "covers"), b.id + ".jpg")
    fun avatarFile(c: Context) = File(c.filesDir, "avatar.png")

    private fun valid(c: Context, b: Book): Boolean {
        val f = bookFile(c, b)
        if (!f.exists()) return false
        if (b.format == "epub") {
            return try {
                ZipFile(f).use { it.getEntry("META-INF/container.xml") != null }
            } catch (e: Exception) { false }
        }
        return true
    }

    fun load(c: Context): List<Book> {
        val f = store(c)
        if (!f.exists()) return emptyList()
        return try {
            val a = JSONArray(f.readText())
            (0 until a.length()).map {
                val o = a.getJSONObject(it)
                Book(o.getString("id"), cleanTitle(o.getString("title")), o.optString("author", ""),
                    o.getString("file"), o.optString("format", "epub"),
                    o.optBoolean("cover", false), o.optString("src", ""))
            }.filter { it.format in FORMATS && valid(c, it) }
        } catch (e: Exception) { emptyList() }
    }

    fun save(c: Context, books: List<Book>) {
        val a = JSONArray()
        books.forEach {
            a.put(JSONObject().put("id", it.id).put("title", it.title)
                .put("author", it.author).put("file", it.file)
                .put("format", it.format).put("cover", it.hasCover).put("src", it.src))
        }
        store(c).writeText(a.toString())
    }

    fun scan(c: Context): List<Found> {
        ScanCfg.load(c)
        val known = load(c).map { it.src }.toSet()
        val root = Environment.getExternalStorageDirectory()
        return root.walkTopDown()
            .onEnter { it == root || goodDir(it) }
            .filter { !isTrashFile(it) && it.isFile && it.length() > 0 && it.extension.lowercase() in ScanCfg.formats && it.absolutePath !in known }
            .map { Found(it.absolutePath, it.name, it.length()) }
            .sortedBy { it.name.lowercase() }
            .toList()
    }

    fun add(c: Context, f: File): Book? {
        val id = UUID.randomUUID().toString()
        val ext = f.extension.lowercase()
        val dest = File(File(c.filesDir, "books").apply { mkdirs() }, "$id.$ext")
        try { f.copyTo(dest, overwrite = true) } catch (e: Exception) { return null }
        var title = cleanTitle(f.nameWithoutExtension)
        var author = ""
        var cover: Bitmap? = null
        try {
            when (ext) {
                "epub" -> {
                    val m = readEpub(dest)
                    if (!m.title.isNullOrBlank()) title = m.title
                    author = m.author ?: ""
                    cover = m.cover
                }
                "pdf" -> cover = pdfCover(dest)
                "cbz" -> cover = cbzCover(dest)
            }
        } catch (e: Exception) { }
        if (cover != null) {
            val dir = File(c.filesDir, "covers").apply { mkdirs() }
            File(dir, "$id.jpg").outputStream().use { cover.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        }
        return Book(id, title, author, dest.name, ext, cover != null, f.absolutePath)
    }

    fun delete(c: Context, b: Book) {
        bookFile(c, b).delete()
        coverFile(c, b).delete()
    }

    fun fetchAvatar(c: Context) {
        val f = avatarFile(c)
        if (f.exists()) return
        try {
            URL("https://github.com/Gusdlcj.png?size=300").openStream().use { i ->
                f.outputStream().use { o -> i.copyTo(o) }
            }
        } catch (e: Exception) { f.delete() }
    }
}

private fun decodeScaled(bytes: ByteArray): Bitmap? {
    val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, o)
    var s = 1
    while (o.outWidth / s > 600) s *= 2
    val o2 = BitmapFactory.Options().apply { inSampleSize = s }
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, o2)
}

private fun clean(s: String?): String? =
    s?.replace("&amp;", "&")?.replace("&quot;", "\"")?.trim()

private fun readEpub(f: File): Meta = ZipFile(f).use { z ->
    fun text(p: String) = z.getInputStream(z.getEntry(p)).bufferedReader().readText()
    val container = text("META-INF/container.xml")
    val opfPath = Regex("full-path=\"([^\"]+)\"").find(container)?.groupValues?.get(1)
        ?: return@use Meta(null, null, null)
    val opf = text(opfPath)
    val title = clean(Regex("<dc:title[^>]*>([^<]+)</dc:title>").find(opf)?.groupValues?.get(1))
    val author = clean(Regex("<dc:creator[^>]*>([^<]+)</dc:creator>").find(opf)?.groupValues?.get(1))
    val base = opfPath.substringBeforeLast('/', "")
    val items = Regex("<item\\s[^>]*>").findAll(opf).map { it.value }.toList()
    fun attr(tag: String, n: String) = Regex("\\b$n=\"([^\"]*)\"").find(tag)?.groupValues?.get(1)
    var href = items.firstOrNull { attr(it, "properties")?.contains("cover-image") == true }
        ?.let { attr(it, "href") }
    if (href == null) {
        val id = Regex("<meta[^>]*name=\"cover\"[^>]*content=\"([^\"]+)\"").find(opf)?.groupValues?.get(1)
            ?: Regex("<meta[^>]*content=\"([^\"]+)\"[^>]*name=\"cover\"").find(opf)?.groupValues?.get(1)
        if (id != null) href = items.firstOrNull { attr(it, "id") == id }?.let { attr(it, "href") }
    }
    var bmp: Bitmap? = null
    if (href != null) {
        val dec = URLDecoder.decode(href, "UTF-8")
        val path = if (base.isEmpty()) dec else "$base/$dec"
        val e = z.getEntry(path) ?: z.getEntry(dec)
        if (e != null) bmp = z.getInputStream(e).use { decodeScaled(it.readBytes()) }
    }
    Meta(title, author, bmp)
}

private fun pdfCover(f: File): Bitmap? =
    ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
        PdfRenderer(fd).use { r ->
            if (r.pageCount == 0) null
            else r.openPage(0).use { p ->
                val w = 600
                val h = (600f * p.height / p.width).toInt()
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                bmp.eraseColor(android.graphics.Color.WHITE)
                p.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bmp
            }
        }
    }

private fun cbzCover(f: File): Bitmap? = ZipFile(f).use { z ->
    val exts = setOf("jpg", "jpeg", "png", "webp")
    val e = java.util.Collections.list(z.entries())
        .filter { !it.isDirectory && it.name.substringAfterLast('.').lowercase() in exts }
        .minByOrNull { it.name }
    if (e == null) null else decodeScaled(z.getInputStream(e).use { it.readBytes() })
}

fun cleanTitle(s: String): String {
    val t = s.trim()
    if (t.contains(' ')) return t
    val r = t.replace('_', ' ').replace('-', ' ').replace(Regex("\\s+"), " ").trim()
    return if (r.isEmpty()) t else r.replaceFirstChar { it.uppercase() }
}
