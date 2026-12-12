package com.gusdlcj.amatl

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MedalBadge(m: Medal, modifier: Modifier = Modifier) {
    val fg = MaterialTheme.colorScheme.onSurface
    val a = MaterialTheme.colorScheme.primary
    val onA = if (a.luminance() > 0.4f) Color(0xFF1E1A10) else Color.White
    val fill = if (m.ok) Brush.linearGradient(listOf(a.copy(alpha = 0.55f), a))
    else Brush.linearGradient(listOf(fg.copy(alpha = 0.08f), fg.copy(alpha = 0.08f)))
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(64.dp).clip(CircleShape).background(fill), contentAlignment = Alignment.Center) {
            Icon(if (m.ok) m.icon else Icons.Outlined.Lock, null, Modifier.size(30.dp),
                tint = if (m.ok) onA else fg.copy(alpha = 0.4f))
        }
        Spacer(Modifier.height(6.dp))
        Text(m.title, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, maxLines = 2,
            color = if (m.ok) fg else fg.copy(alpha = 0.5f))
    }
}

@Composable
fun StatChip(icon: ImageVector, value: String, label: String) {
    val fg = MaterialTheme.colorScheme.onSurface
    Row(
        Modifier.clip(RoundedCornerShape(28.dp)).background(fg.copy(alpha = 0.07f))
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, Modifier.size(22.dp), tint = fg.copy(alpha = 0.8f))
        Spacer(Modifier.width(10.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(6.dp))
        Text(label, color = fg.copy(alpha = 0.6f))
    }
}

@Composable
fun BigNum(value: String, label: String, modifier: Modifier) {
    val fg = MaterialTheme.colorScheme.onSurface
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.5f))
    }
}

@Composable
fun FootCard(title: String, count: String, onAll: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val bg = MaterialTheme.colorScheme.background
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(fg.copy(alpha = 0.07f)).padding(10.dp)) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(bg).padding(16.dp), content = content)
        Row(Modifier.fillMaxWidth().padding(start = 14.dp, top = 8.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.width(10.dp))
            Text(count, color = fg.copy(alpha = 0.5f))
            Spacer(Modifier.weight(1f))
            Box(Modifier.clip(RoundedCornerShape(20.dp)).background(fg.copy(alpha = 0.08f))
                .clickable(onClick = onAll).padding(horizontal = 18.dp, vertical = 12.dp)) {
                Text("Ver todo", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun ProfileScreen3(bookCount: Int, onSettings: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val bg = MaterialTheme.colorScheme.background
    var name by remember { mutableStateOf(sp.getString("p_name", "Lector") ?: "Lector") }
    var draft by remember { mutableStateOf(name) }
    var ver by remember { mutableStateOf(0) }
    var edit by remember { mutableStateOf(false) }
    var medalsAll by remember { mutableStateOf(false) }
    var histAll by remember { mutableStateOf(false) }
    var goal by remember { mutableStateOf(Stats.goal(ctx)) }
    val avatar = remember(ver) { loadImg(ctx, "p_avatar.jpg") }
    val banner = remember(ver) { loadImg(ctx, "p_banner.jpg") }
    val pickAvatar = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { u ->
        if (u != null) scope.launch {
            withContext(Dispatchers.IO) { saveImg(ctx, u, "p_avatar.jpg", 600) }
            ver += 1
        }
    }
    val pickBanner = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { u ->
        if (u != null) scope.launch {
            withContext(Dispatchers.IO) { saveImg(ctx, u, "p_banner.jpg", 1400) }
            ver += 1
        }
    }
    val today = Stats.day(ctx, LocalDate.now())
    val total = Stats.total(ctx)
    val streak = Stats.streak(ctx)
    val notesN = remember(ver) { Notes.load(ctx).size }
    val ms = medals(bookCount, notesN, streak, total, today, goal)
    val months = remember(today) { monthTotals(ctx) }
    val hist = remember(today) { historyDays(ctx, 90) }
    val mx = maxOf(months.max(), 1L)
    val cur = LocalDate.now().monthValue - 1
    val best = months.indices.maxByOrNull { months[it] } ?: 0
    val goals = listOf(10, 20, 30, 60)
    val frac = (today.toFloat() / (goal * 60f)).coerceIn(0f, 1f)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(238.dp)) {
            Box(Modifier.fillMaxWidth().height(190.dp).clickable { pickBanner.launch("image/*") }) {
                if (banner != null) Image(banner, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Box(Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(accent.copy(alpha = 0.6f), bg))))
            }
            Box(
                Modifier.align(Alignment.TopEnd).padding(12.dp).size(44.dp).clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f)).clickable(onClick = onSettings),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Outlined.Settings, "Ajustes", tint = Color.White) }
            Box(
                Modifier.align(Alignment.BottomStart).padding(start = 20.dp).size(96.dp)
                    .clip(CircleShape).background(bg).padding(4.dp).clip(CircleShape)
                    .background(accent.copy(alpha = 0.25f)).clickable { pickAvatar.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (avatar != null) Image(avatar, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Icon(Icons.Outlined.Person, null, Modifier.size(44.dp), tint = accent)
            }
            OutlinedButton(
                onClick = { draft = name; edit = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 6.dp)
            ) {
                Icon(Icons.Outlined.Edit, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Editar perfil")
            }
        }
        Column(Modifier.padding(horizontal = 24.dp)) {
            Text(name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Lector de Amatl", color = fg.copy(alpha = 0.6f))
        }
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatChip(Icons.Outlined.MenuBook, bookCount.toString(), "Libros")
            StatChip(Icons.Outlined.Schedule, fmtTime(total), "leídos")
            StatChip(Icons.Outlined.LocalFireDepartment, streak.toString(), if (streak == 1) "día" else "días")
            StatChip(Icons.Outlined.EditNote, notesN.toString(), "Notas")
        }
        Spacer(Modifier.height(16.dp))
        Column(Modifier.padding(horizontal = 16.dp)) {
            FootCard("Medallas", ms.count { it.ok }.toString() + "/" + ms.size, { medalsAll = true }) {
                val show = (ms.filter { it.ok } + ms.filter { !it.ok }).take(4)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    show.forEach { MedalBadge(it, Modifier.weight(1f)) }
                }
            }
            Spacer(Modifier.height(16.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                .background(fg.copy(alpha = 0.07f)).padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Meta de hoy", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text(fmtTime(today) + " / " + goal + " min", style = MaterialTheme.typography.labelLarge, color = accent)
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(fg.copy(alpha = 0.12f))) {
                    Box(Modifier.fillMaxWidth(frac).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(accent))
                }
                Spacer(Modifier.height(4.dp))
                PillTabs(goals.map { it.toString() }, goals.indexOf(goal).coerceAtLeast(0)) {
                    goal = goals[it]
                    Stats.setGoal(ctx, goals[it])
                }
                Text("Minutos de meta diaria", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.6f))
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

    if (edit) {
        AlertDialog(
            onDismissRequest = { edit = false },
            title = { Text("Editar perfil") },
            text = {
                Column {
                    OutlinedTextField(value = draft, onValueChange = { draft = it.take(30) },
                        label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { pickAvatar.launch("image/*") }) { Text("Cambiar foto de perfil") }
                    TextButton(onClick = { pickBanner.launch("image/*") }) { Text("Cambiar banner") }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val n = draft.trim().ifEmpty { "Lector" }
                    name = n
                    sp.edit().putString("p_name", n).apply()
                    edit = false
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { edit = false }) { Text("Cancelar") } }
        )
    }
    if (medalsAll) {
        AlertDialog(
            onDismissRequest = { medalsAll = false },
            title = { Text("Medallas") },
            text = {
                Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                    ms.forEach { m ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(44.dp).clip(CircleShape)
                                .background(if (m.ok) accent else fg.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center) {
                                Icon(if (m.ok) m.icon else Icons.Outlined.Lock, null, Modifier.size(22.dp),
                                    tint = if (m.ok) (if (accent.luminance() > 0.4f) Color(0xFF1E1A10) else Color.White)
                                    else fg.copy(alpha = 0.4f))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(m.title, style = MaterialTheme.typography.titleSmall)
                                Text(m.desc, style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { medalsAll = false }) { Text("Cerrar") } }
        )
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
