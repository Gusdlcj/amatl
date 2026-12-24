package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SectionAction(title: String, action: String, onClick: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title.uppercase(), Modifier.weight(1f), style = MaterialTheme.typography.labelMedium,
            letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
        if (action.isNotEmpty()) {
            Text(action, color = accent, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable(onClick = onClick))
        }
    }
}

@Composable
fun ProfStats(books: Int, total: Long, streak: Int, notes: Int) {
    val fg = MaterialTheme.colorScheme.onSurface
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
        listOf(
            books.toString() to "LIBROS", fmtTime(total) to "LEÍDO",
            streak.toString() to (if (streak == 1) "DÍA" else "DÍAS"), notes.toString() to "NOTAS"
        ).forEach { (v, l) ->
            Column(Modifier.weight(1f)) {
                Text(v, fontFamily = Literata, fontSize = 20.sp, color = fg, maxLines = 1)
                Text(l, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun ProfGoal(today: Long, goal: Int) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val frac = (today.toFloat() / (goal * 60f)).coerceIn(0f, 1f)
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(fmtTime(today) + " de " + goal + " min", Modifier.weight(1f), color = fg)
            if (frac >= 1f) Text("Meta cumplida", color = accent, style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(3.dp).background(fg.copy(alpha = 0.15f))) {
            Box(Modifier.fillMaxWidth(frac).fillMaxHeight().background(accent))
        }
    }
}

@Composable
fun ProfChart(months: LongArray, cur: Int) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val mx = maxOf(months.max(), 1L)
    Row(
        Modifier.fillMaxWidth().height(96.dp).padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom
    ) {
        months.forEachIndexed { i, v ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.fillMaxWidth().height((64f * v / mx).coerceAtLeast(3f).dp).clip(RoundedCornerShape(1.dp))
                        .background(if (i == cur) accent else if (v > 0L) accent.copy(alpha = 0.45f) else fg.copy(alpha = 0.12f))
                )
                Spacer(Modifier.height(6.dp))
                Text("EFMAMJJASOND"[i].toString(), style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun ProfileScreen6(books: List<Book>, onBack: () -> Unit, onEdit: () -> Unit, onMedals: () -> Unit, onHistory: () -> Unit) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val name = remember { (sp.getString("p_name", "Lector") ?: "Lector").ifBlank { "Lector" } }
    val user = remember { sp.getString("p_user", "lector") ?: "lector" }
    val badge = remember { sp.getInt("p_badge", -1) }
    val ms = remember { loadMedals(ctx, books) }
    val goal = remember { Stats.goal(ctx) }
    val today = remember { Stats.day(ctx, LocalDate.now()) }
    val total = remember { Stats.total(ctx) }
    val streak = remember { Stats.streak(ctx) }
    val notesN = remember { Notes.load(ctx).size }
    val months = remember { monthTotals(ctx) }
    val hist = remember { historyDays(ctx, 90) }
    val cur = LocalDate.now().monthValue - 1
    val best = months.indices.maxByOrNull { months[it] } ?: 0
    val f = remember { DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale.getDefault()) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        IconButton(onClick = onBack, Modifier.align(Alignment.End).padding(end = 8.dp, top = 8.dp)) {
            Icon(Icons.Outlined.Settings, "Ajustes", tint = fg)
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(name, fontFamily = Literata, fontSize = 34.sp, color = fg)
                if (badge in BADGES.indices) {
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.Verified, null, Modifier.size(22.dp), tint = BADGES[badge])
                }
            }
            Text("@" + user, Modifier.padding(top = 2.dp), color = fg.copy(alpha = 0.65f))
            Text("Editar perfil", Modifier.padding(top = 12.dp).clickable(onClick = onEdit),
                color = accent, style = MaterialTheme.typography.labelLarge)
        }
        HorizontalDivider(Modifier.padding(top = 18.dp), color = fg.copy(alpha = 0.14f))
        ProfStats2(books.size, total, streak, notesN)
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
        SectionAction("Meta de hoy", "", {})
        ProfGoal(today, goal)
        SectionAction("Este año", "", {})
        ProfChart2(months, cur)
        Text(
            if (months[best] > 0L) "Mejor mes: " + java.time.Month.of(best + 1)
                .getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault()) else "Aún sin lecturas este año",
            Modifier.padding(start = 20.dp, top = 10.dp), style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f)
        )
        SectionAction("Historial", "Ver todo", onHistory)
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
        if (hist.isEmpty()) {
            Text("Aún no hay lecturas registradas.", Modifier.padding(20.dp), color = fg.copy(alpha = 0.65f))
        } else {
            hist.take(5).forEach { (d, s) ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
                    Text(d.format(f).replaceFirstChar { it.uppercase() }, Modifier.weight(1f))
                    Text(fmtTime(s), color = fg.copy(alpha = 0.75f))
                }
                HorizontalDivider(color = fg.copy(alpha = 0.1f))
            }
        }
        SectionAction("Medallas", ms.count { it.ok }.toString() + " de " + ms.size + " · Ver todas", onMedals)
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            (ms.filter { it.ok } + ms.filter { !it.ok }).take(6).forEach { r ->
                Column(Modifier.width(72.dp).clickable(onClick = onMedals), horizontalAlignment = Alignment.CenterHorizontally) {
                    MedalArt(r.def, 52.dp, !r.ok)
                    Spacer(Modifier.height(6.dp))
                    Text(r.def.title, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center,
                        maxLines = 2, color = if (r.ok) fg else fg.copy(alpha = 0.5f))
                }
            }
        }
        Spacer(Modifier.height(48.dp))
    }
}
