package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun shortTime(s: Long): String =
    if (s >= 3600L) "%.1f h".format(s / 3600.0) else (s / 60).toString() + " min"

@Composable
fun ProfStats2(books: Int, total: Long, streak: Int, notes: Int) {
    val fg = MaterialTheme.colorScheme.onSurface
    val items = listOf(
        books.toString() to "LIBROS", shortTime(total) to "TIEMPO LEÍDO",
        streak.toString() to (if (streak == 1) "DÍA DE RACHA" else "DÍAS DE RACHA"), notes.toString() to "NOTAS"
    )
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
        items.chunked(2).forEachIndexed { r, row ->
            if (r > 0) HorizontalDivider(Modifier.padding(vertical = 16.dp), color = fg.copy(alpha = 0.1f))
            Row(Modifier.fillMaxWidth()) {
                row.forEach { (v, l) ->
                    Column(Modifier.weight(1f)) {
                        Text(v, fontFamily = Literata, fontSize = 36.sp, color = fg, maxLines = 1)
                        Text(l, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
}

@Composable
fun ProfChart2(months: LongArray, cur: Int) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val names = listOf("Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic")
    val mx = maxOf(months.max(), 1L)
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Row(
            Modifier.fillMaxWidth().height(150.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.Bottom
        ) {
            months.forEachIndexed { i, v ->
                Column(
                    Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (v > 0L) {
                        Text(if (v >= 3600L) (v / 3600).toString() + "h" else (v / 60).toString() + "m",
                            fontSize = 9.sp, maxLines = 1, color = fg.copy(alpha = 0.7f))
                    }
                    Spacer(Modifier.height(3.dp))
                    Box(
                        Modifier.fillMaxWidth().height((96f * v / mx).coerceAtLeast(3f).dp).clip(RoundedCornerShape(1.dp))
                            .background(if (i == cur) accent else if (v > 0L) accent.copy(alpha = 0.5f) else fg.copy(alpha = 0.12f))
                    )
                }
            }
        }
        HorizontalDivider(color = fg.copy(alpha = 0.2f))
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            names.forEachIndexed { i, n ->
                Text(n, Modifier.weight(1f), fontSize = 9.sp, textAlign = TextAlign.Center, maxLines = 1,
                    color = if (i == cur) accent else fg.copy(alpha = 0.6f))
            }
        }
        Text("Total del año: " + fmtTime(months.sum()), Modifier.padding(top = 10.dp),
            style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
    }
}
