package com.gusdlcj.amatl

import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun jumpTo(sp: SharedPreferences, book: Book, label: String, f: Float): Boolean {
    val m = Regex("(\\d+)/(\\d+)").find(label) ?: return false
    val n = m.groupValues[2].toIntOrNull() ?: return false
    if (n <= 0) return false
    val e = sp.edit()
    if (book.format == "epub") {
        val t = (f * n).coerceIn(0f, n - 0.001f)
        val c = t.toInt()
        e.putString("pos_" + book.id, c.toString() + ";" + (t - c))
    } else {
        e.putInt("page_" + book.id, Math.round(f * (n - 1)).coerceIn(0, n - 1))
    }
    e.apply()
    return true
}

@Composable
fun PageBar(progress: Float, label: String, accent: Color, fg: Color, bg: Color, onJump: (Float) -> Unit) {
    var v by remember { mutableStateOf(progress) }
    var drag by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(28.dp)
    val n = Regex("(\\d+)/(\\d+)").find(label)?.groupValues?.get(2)?.toIntOrNull() ?: 0
    val pre = if (label.startsWith("Pág")) "Pág. " else "Cap. "
    val shownText = if (drag && n > 0) {
        val x = if (pre == "Pág. ") Math.round(v * (n - 1)) + 1 else (v * n).toInt().coerceIn(0, n - 1) + 1
        pre + x + "/" + n
    } else label
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(shape).background(bg.copy(alpha = 0.95f))
            .border(1.dp, fg.copy(alpha = 0.12f), shape).padding(start = 18.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(shownText, color = fg, fontSize = 12.sp, modifier = Modifier.width(76.dp))
        Slider(
            value = if (drag) v else progress.coerceIn(0f, 1f),
            onValueChange = { drag = true; v = it },
            onValueChangeFinished = { drag = false; onJump(v) },
            colors = SliderDefaults.colors(
                thumbColor = accent, activeTrackColor = accent, inactiveTrackColor = fg.copy(alpha = 0.2f)
            )
        )
    }
}
