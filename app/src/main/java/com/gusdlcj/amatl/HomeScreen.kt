package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun HomeScreen(
    books: List<Book>, onScan: () -> Unit, onOpen: (Book) -> Unit,
    onIdentity: () -> Unit = {}, onDelete: (Book) -> Unit
) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    var hint by remember { mutableStateOf(identityHintWanted(sp)) }
    var timerOpen by remember { mutableStateOf(false) }
    fun prog(b: Book): Float = sp.getFloat("prog_" + b.id, 0f)
    fun last(b: Book): Long = sp.getLong("last_" + b.id, 0L)
    val today = remember { LocalDate.now() }
    val name = remember { (sp.getString("p_name", "Lector") ?: "Lector").trim() }
    val hour = remember { LocalTime.now().hour }
    val greet = (if (hour < 12) "Buenos días" else if (hour < 19) "Buenas tardes" else "Buenas noches") +
        (if (name.isNotBlank() && name != "Lector") ", " + name else "") + "."
    val inProg = remember(books) { books.filter { prog(it) in 0.001f..0.95f }.sortedByDescending { last(it) } }
    val current = inProg.firstOrNull() ?: books.lastOrNull()
    val others = inProg.drop(1).take(8)
    val streak = remember { Stats.streak(ctx) }
    val week = remember { (6 downTo 0).map { today.minusDays(it.toLong()) } }
    val weekSecs = remember { week.map { Stats.day(ctx, it) } }
    val days = week.mapIndexed { i, d -> Triple(Lang.weekInit[d.dayOfWeek.value - 1], weekSecs[i] > 0L, d == today) }
    val act = remember(books) { buildActivity(ctx, books) }
    val goal = remember { Stats.goal(ctx) }
    val notesN = remember { Notes.load(ctx).size }
    val tap = { sp.edit().putBoolean("hint_id", true).apply(); hint = false; onIdentity() }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Row(Modifier.padding(top = 20.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text("Amatl.", Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { tap() },
                    fontFamily = Literata, fontSize = 36.sp, color = fg)
                Text("UNA BIBLIOTECA PERSONAL", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp,
                    color = fg.copy(alpha = 0.6f))
            }
            IconButton(onClick = onScan) { Icon(Icons.Outlined.Add, "Importar libros", tint = fg) }
        }
        IdentityHint(hint, { tap() }, { identityHintClose(); hint = false })
        AndroidOpenNotice()
        HorizontalDivider(Modifier.padding(top = 16.dp), color = fg.copy(alpha = 0.14f))
        Text(greet, Modifier.padding(top = 28.dp), fontFamily = Literata, fontSize = 30.sp, lineHeight = 36.sp, color = fg)
        Text("Tu espacio para leer a tu ritmo.", Modifier.padding(top = 6.dp), color = fg.copy(alpha = 0.65f))
        if (books.isEmpty()) {
            Text("Aún no tienes libros. Toca + para importarlos desde tu teléfono.", Modifier.padding(top = 20.dp), color = fg.copy(alpha = 0.65f))
        }
        Spacer(Modifier.height(24.dp))
        HStreakCard(streak, days)
        Spacer(Modifier.height(16.dp))
        HTimerCard { timerOpen = true }
        if (current != null) {
            val p = prog(current)
            HLabel(if (p > 0.95f) "Último libro" else if (p > 0.001f) "Continúa leyendo" else "Para empezar")
            HContinueRow(current, p) { onOpen(current) }
        }
        if (others.isNotEmpty()) {
            HLabel("Más en lectura")
            HContinue(others.map { it to prog(it) }, onOpen)
        }
        HLabel("Actividad reciente")
        HActivity(act)
        HLabel("Resumen de lectura")
        HSummary(weekSecs.sum(), weekSecs.count { it > 0L }, books.count { prog(it) > 0.95f }, notesN, weekSecs.last(), goal)
        Spacer(Modifier.height(48.dp))
    }
    if (timerOpen) TimerHome { timerOpen = false }
    OnboardingHost()
    TimerDialogs(TIMER)
}
