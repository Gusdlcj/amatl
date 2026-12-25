package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class Act(val date: LocalDate, val kind: String, val text: String)

private fun dayLabel(d: LocalDate): String {
    val t = LocalDate.now()
    return when {
        d == t -> "HOY"
        d == t.minusDays(1) -> "AYER"
        else -> d.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())).uppercase()
    }
}

fun buildActivity(ctx: Context, books: List<Book>): List<Act> {
    val out = ArrayList<Act>()
    val zone = ZoneId.systemDefault()
    historyDays(ctx, 14).forEach { (d, s) -> out.add(Act(d, "LECTURA", fmtTime(s) + " de lectura")) }
    Notes.load(ctx).sortedByDescending { it.time }.take(6).forEach { n ->
        val d = Instant.ofEpochMilli(n.time).atZone(zone).toLocalDate()
        val q = n.text.trim().replace("\n", " ").take(70)
        out.add(Act(d, if (n.note.isNotBlank()) "NOTA" else "SUBRAYADO", n.title + ": «" + q + "»"))
    }
    loadMedals(ctx, books).filter { it.ok && it.date > 0L }.sortedByDescending { it.date }.take(3).forEach { r ->
        out.add(Act(Instant.ofEpochMilli(r.date).atZone(zone).toLocalDate(), "MEDALLA", "Conseguiste «" + r.def.title + "»"))
    }
    return out.sortedByDescending { it.date.toEpochDay() }.take(5)
}

@Composable
fun HActivity(items: List<Act>) {
    val fg = MaterialTheme.colorScheme.onSurface
    if (items.isEmpty()) {
        Text("Aún no hay actividad. Empieza a leer y aparecerá aquí.", color = fg.copy(alpha = 0.65f))
    } else {
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
        items.forEach { a ->
            Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                Text(a.text, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
                Text(a.kind + " · " + dayLabel(a.date), Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
            }
            HorizontalDivider(color = fg.copy(alpha = 0.1f))
        }
    }
}

@Composable
private fun SumCell(v: String, l: String, mod: Modifier) {
    val fg = MaterialTheme.colorScheme.onSurface
    Column(mod) {
        Text(v, fontFamily = Literata, fontSize = 28.sp, color = fg, maxLines = 1)
        Text(l, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
    }
}

@Composable
fun HSummary(week: Long, daysRead: Int, finished: Int, notes: Int, today: Long, goal: Int) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val frac = (today.toFloat() / (goal * 60f)).coerceIn(0f, 1f)
    Row {
        Text(fmtTime(today) + " de " + goal + " min hoy", Modifier.weight(1f), color = fg)
        if (frac >= 1f) Text("Meta cumplida", color = accent, style = MaterialTheme.typography.labelLarge)
    }
    Spacer(Modifier.height(10.dp))
    Box(Modifier.fillMaxWidth().height(3.dp).background(fg.copy(alpha = 0.15f))) {
        Box(Modifier.fillMaxWidth(frac).fillMaxHeight().background(accent))
    }
    Spacer(Modifier.height(22.dp))
    HorizontalDivider(color = fg.copy(alpha = 0.14f))
    Row(Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
        SumCell(fmtTime(week), "ESTA SEMANA", Modifier.weight(1f))
        SumCell(daysRead.toString() + " de 7", "DÍAS LEÍDOS", Modifier.weight(1f))
    }
    HorizontalDivider(color = fg.copy(alpha = 0.1f))
    Row(Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
        SumCell(finished.toString(), "TERMINADOS", Modifier.weight(1f))
        SumCell(notes.toString(), "SUBRAYADOS", Modifier.weight(1f))
    }
    HorizontalDivider(color = fg.copy(alpha = 0.14f))
}
