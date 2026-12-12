package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ProfileScreen4(books: List<Book>, onSettings: () -> Unit, onEdit: () -> Unit, onMedals: () -> Unit) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val bg = MaterialTheme.colorScheme.background
    val name = remember { (sp.getString("p_name", "Lector") ?: "Lector").ifBlank { "Lector" } }
    val user = remember { sp.getString("p_user", "lector") ?: "lector" }
    val badge = remember { sp.getInt("p_badge", -1) }
    val avatar = remember { loadImg(ctx, "p_avatar.jpg") }
    val banner = remember { loadImg(ctx, "p_banner.jpg") }
    val ms = remember { loadMedals(ctx, books) }
    val goal = remember { Stats.goal(ctx) }
    val today = remember { Stats.day(ctx, LocalDate.now()) }
    val total = remember { Stats.total(ctx) }
    val streak = remember { Stats.streak(ctx) }
    val notesN = remember { Notes.load(ctx).size }
    val months = remember { monthTotals(ctx) }
    val hist = remember { historyDays(ctx, 90) }
    var histAll by remember { mutableStateOf(false) }
    val mx = maxOf(months.max(), 1L)
    val cur = LocalDate.now().monthValue - 1
    val best = months.indices.maxByOrNull { months[it] } ?: 0
    val frac = (today.toFloat() / (goal * 60f)).coerceIn(0f, 1f)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(238.dp)) {
            Box(Modifier.fillMaxWidth().height(190.dp)) {
                if (banner != null) Image(banner, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.6f), bg))))
            }
            Box(
                Modifier.align(Alignment.TopEnd).padding(12.dp).size(44.dp).clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f)).clickable(onClick = onSettings),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Outlined.Settings, "Ajustes", tint = Color.White) }
            Box(
                Modifier.align(Alignment.BottomStart).padding(start = 20.dp).size(100.dp)
                    .clip(CircleShape).background(bg).padding(4.dp).clip(CircleShape)
                    .background(accent.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                if (avatar != null) Image(avatar, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Icon(Icons.Outlined.Person, null, Modifier.size(46.dp), tint = accent)
            }
            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 6.dp)
            ) {
                Icon(Icons.Outlined.Edit, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Editar perfil")
            }
        }
        Column(Modifier.padding(horizontal = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                if (badge in BADGES.indices) {
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.Verified, null, Modifier.size(26.dp), tint = BADGES[badge])
                }
            }
            Text("@" + user, color = fg.copy(alpha = 0.6f))
        }
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatChip(Icons.Outlined.MenuBook, books.size.toString(), "Libros")
            StatChip(Icons.Outlined.Schedule, fmtTime(total), "leídos")
            StatChip(Icons.Outlined.LocalFireDepartment, streak.toString(), if (streak == 1) "día" else "días")
            StatChip(Icons.Outlined.EditNote, notesN.toString(), "Notas")
        }
        Spacer(Modifier.height(16.dp))
        Column(Modifier.padding(horizontal = 16.dp)) {
            FootCard("Medallas", ms.count { it.ok }.toString() + "/" + ms.size, onMedals) {
                val show = (ms.filter { it.ok } + ms.filter { !it.ok }).take(4)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    show.forEach { r ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            MedalArt(r.def, 60.dp, !r.ok)
                            Spacer(Modifier.height(6.dp))
                            Text(r.def.title, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center,
                                maxLines = 2, color = if (r.ok) fg else fg.copy(alpha = 0.5f))
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(fg.copy(alpha = 0.07f)).padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Meta de hoy", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text(fmtTime(today) + " / " + goal + " min", style = MaterialTheme.typography.labelLarge, color = accent)
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(fg.copy(alpha = 0.12f))) {
                    Box(Modifier.fillMaxWidth(frac).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(accent))
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (frac >= 1f) "¡Meta cumplida!" else "Cambia tu meta en Editar perfil",
                    style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f)
                )
            }
            Spacer(Modifier.height(16.dp))
            FootCard("Historial", hist.size.toString() + " días", { histAll = true }) {
                Row(Modifier.fillMaxWidth()) {
                    BigNum(fmtTime(today), "HOY", Modifier.weight(1f))
                    BigNum(fmtTime(total), "TOTAL", Modifier.weight(1f))
                    BigNum(months.count { it > 0L }.toString() + "/12", "MESES", Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth().height(100.dp), horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom) {
                    months.forEachIndexed { i, v ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.fillMaxWidth().height((70f * v / mx).coerceAtLeast(6f).dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (i == cur) accent else if (v > 0L) accent.copy(alpha = 0.45f) else fg.copy(alpha = 0.12f)))
                            Spacer(Modifier.height(4.dp))
                            Text("EFMAMJJASOND"[i].toString(), style = MaterialTheme.typography.labelSmall,
                                color = fg.copy(alpha = 0.6f))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (months[best] > 0L) "Mejor mes · " + java.time.Month.of(best + 1)
                        .getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())
                        .replaceFirstChar { it.uppercase() } else "Aún sin lecturas este año",
                    style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f)
                )
            }
        }
        Spacer(Modifier.height(32.dp))
    }
    if (histAll) {
        val f = remember { DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale.getDefault()) }
        AlertDialog(
            onDismissRequest = { histAll = false },
            title = { Text("Historial de lectura") },
            text = {
                if (hist.isEmpty()) Text("Aún no hay lecturas registradas.")
                else Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                    hist.forEach { (d, s) ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                            Text(d.format(f).replaceFirstChar { it.uppercase() }, Modifier.weight(1f))
                            Text(fmtTime(s), color = accent)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { histAll = false }) { Text("Cerrar") } }
        )
    }
}
