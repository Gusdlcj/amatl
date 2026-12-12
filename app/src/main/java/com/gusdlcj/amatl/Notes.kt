package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class Note(
    val id: String, val bookId: String, val title: String, val ch: Int,
    val s: Int, val l: Int, val frac: Float, val text: String,
    val color: String, val note: String, val time: Long
)

val HLS = listOf(
    "gold" to Color(0xFFD4AF5A),
    "terra" to Color(0xFFE07A5F),
    "green" to Color(0xFF8DBB95),
    "blue" to Color(0xFF8FAEF0)
)

fun hlColor(k: String): Color = HLS.firstOrNull { it.first == k }?.second ?: HLS[0].second

fun hlCss(k: String): String {
    val c = hlColor(k)
    return "rgba(" + (c.red * 255).toInt() + "," + (c.green * 255).toInt() + "," + (c.blue * 255).toInt() + ",0.45)"
}

fun hlJson(list: List<Note>, ch: Int): String {
    val a = JSONArray()
    list.filter { it.ch == ch }.forEach {
        a.put(JSONObject().put("s", it.s).put("l", it.l).put("c", hlCss(it.color)))
    }
    return a.toString()
}

object Notes {
    private fun f(c: Context) = File(c.filesDir, "notes.json")

    fun load(c: Context): List<Note> {
        val file = f(c)
        if (!file.exists()) return emptyList()
        return try {
            val a = JSONArray(file.readText())
            (0 until a.length()).map {
                val o = a.getJSONObject(it)
                Note(
                    o.getString("id"), o.getString("book"), o.optString("title", ""),
                    o.optInt("ch", 0), o.optInt("s", 0), o.optInt("l", 0),
                    o.optDouble("frac", 0.0).toFloat(), o.optString("text", ""),
                    o.optString("color", "gold"), o.optString("note", ""), o.optLong("time", 0L)
                )
            }
        } catch (e: Exception) { emptyList() }
    }

    fun save(c: Context, list: List<Note>) {
        val a = JSONArray()
        list.forEach {
            a.put(JSONObject().put("id", it.id).put("book", it.bookId).put("title", it.title)
                .put("ch", it.ch).put("s", it.s).put("l", it.l).put("frac", it.frac.toDouble())
                .put("text", it.text).put("color", it.color).put("note", it.note).put("time", it.time))
        }
        f(c).writeText(a.toString())
    }
}
