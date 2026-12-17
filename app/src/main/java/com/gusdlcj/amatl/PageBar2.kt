package com.gusdlcj.amatl

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private fun bmKey(sp: SharedPreferences, b: Book): String =
    if (b.format == "epub") "e" + (sp.getString("pos_" + b.id, "0;0") ?: "0;0")
    else "p" + sp.getInt("page_" + b.id, 0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageBar2(b: Book, progress: Float, label: String, accent: Color, fg: Color, bg: Color, onJump: (Float) -> Unit) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val epub = b.format == "epub"
    val m = Regex("(\\d+)/(\\d+)").find(label)
    val cur = m?.groupValues?.get(1)?.toIntOrNull() ?: 1
    val n = m?.groupValues?.get(2)?.toIntOrNull() ?: 0
    var v by remember { mutableStateOf(progress) }
    var drag by remember { mutableStateOf(false) }
    var marks by remember { mutableStateOf(sp.getStringSet("bm_" + b.id, emptySet()) ?: emptySet()) }
    val key = bmKey(sp, b)
    val marked = key in marks
    val shownPage = if (drag && n > 0) {
        if (epub) (v * n).roundToInt().coerceIn(1, n) else (v * (n - 1)).roundToInt() + 1
    } else cur
    val shownPct = ((if (drag) v else progress) * 100).roundToInt().coerceIn(0, 100)
    val tint by animateColorAsState(if (marked) accent else fg.copy(alpha = 0.6f), tween(160), label = "bmc")
    val sc by animateFloatAsState(if (marked) 1.1f else 1f, tween(160), label = "bms")
    val dim = fg.copy(alpha = 0.65f)

    Column(Modifier.fillMaxWidth().background(bg)) {
        HorizontalDivider(color = fg.copy(alpha = 0.12f))
        Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(if (n > 0) "PÁGINA " + shownPage + " DE " + n else "PÁGINA", Modifier.weight(1f),
                    color = dim, fontSize = 12.sp, letterSpacing = 1.sp)
                Text(shownPct.toString() + " %", color = dim, fontSize = 12.sp)
            }
            Slider(
                value = if (drag) v else progress.coerceIn(0f, 1f),
                onValueChange = { drag = true; v = it },
                onValueChangeFinished = { drag = false; onJump(v) },
                colors = SliderDefaults.colors(
                    thumbColor = accent, activeTrackColor = accent, inactiveTrackColor = fg.copy(alpha = 0.2f)
                ),
                thumb = { Box(Modifier.size(12.dp).clip(CircleShape).background(accent)) }
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    Text("Anterior", color = dim, modifier = Modifier.clickable { READER.turn?.invoke(false) }.padding(vertical = 10.dp, horizontal = 2.dp))
                }
                IconButton(onClick = {
                    val s = HashSet(marks)
                    if (!s.add(key)) s.remove(key)
                    marks = s
                    sp.edit().putStringSet("bm_" + b.id, s).apply()
                }) {
                    Icon(if (marked) Icons.Filled.Bookmark else Icons.Outlined.Bookmark,
                        if (marked) "Quitar marcador" else "Añadir marcador",
                        Modifier.graphicsLayer { scaleX = sc; scaleY = sc }, tint = tint)
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                    Text("Siguiente", color = dim, modifier = Modifier.clickable { READER.turn?.invoke(true) }.padding(vertical = 10.dp, horizontal = 2.dp))
                }
            }
        }
    }
}
