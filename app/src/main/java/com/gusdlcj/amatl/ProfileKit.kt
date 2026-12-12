package com.gusdlcj.amatl

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import java.io.File
import java.time.LocalDate

fun saveImg(c: Context, u: Uri, name: String, maxW: Int) {
    val cr = c.contentResolver
    val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    cr.openInputStream(u)?.use { BitmapFactory.decodeStream(it, null, o) }
    var s = 1
    while (o.outWidth / s > maxW * 2) s *= 2
    var bmp: Bitmap = cr.openInputStream(u)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = s })
    } ?: return
    val deg = try {
        cr.openInputStream(u)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)) {
                6 -> 90f
                3 -> 180f
                8 -> 270f
                else -> 0f
            }
        } ?: 0f
    } catch (e: Exception) { 0f }
    if (deg != 0f) {
        bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(deg) }, true)
    }
    if (bmp.width > maxW) bmp = Bitmap.createScaledBitmap(bmp, maxW, bmp.height * maxW / bmp.width, true)
    File(c.filesDir, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 88, it) }
}

fun loadImg(c: Context, name: String): ImageBitmap? {
    val f = File(c.filesDir, name)
    return if (f.exists()) BitmapFactory.decodeFile(f.path)?.asImageBitmap() else null
}

data class Medal(val icon: ImageVector, val title: String, val desc: String, val ok: Boolean)

fun medals(books: Int, notes: Int, streak: Int, total: Long, today: Long, goal: Int): List<Medal> = listOf(
    Medal(Icons.Outlined.Flag, "Primer paso", "Agrega tu primer libro", books >= 1),
    Medal(Icons.Outlined.Edit, "Primer subrayado", "Subraya un texto", notes >= 1),
    Medal(Icons.Outlined.Schedule, "Una hora", "Lee 1 hora en total", total >= 3600L),
    Medal(Icons.Outlined.EmojiEvents, "Meta cumplida", "Cumple tu meta de hoy", today >= goal * 60L),
    Medal(Icons.Outlined.LocalFireDepartment, "Racha de 3", "Lee 3 días seguidos", streak >= 3),
    Medal(Icons.Outlined.CollectionsBookmark, "Biblioteca de 5", "Ten 5 libros", books >= 5),
    Medal(Icons.Outlined.LocalFireDepartment, "Racha de 7", "Lee 7 días seguidos", streak >= 7),
    Medal(Icons.Outlined.AutoStories, "Diez horas", "Lee 10 horas en total", total >= 36000L)
)

fun monthTotals(c: Context): LongArray {
    val out = LongArray(12)
    val t = LocalDate.now()
    var d = LocalDate.of(t.year, 1, 1)
    while (!d.isAfter(t)) {
        out[d.monthValue - 1] += Stats.day(c, d)
        d = d.plusDays(1)
    }
    return out
}

fun historyDays(c: Context, n: Int): List<Pair<LocalDate, Long>> =
    (0 until n).map { LocalDate.now().minusDays(it.toLong()) }
        .map { it to Stats.day(c, it) }
        .filter { it.second > 0L }
