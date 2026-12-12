package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.util.Locale

fun fmtTime(s: Long): String =
    if (s >= 3600L) (s / 3600).toString() + " h " + ((s % 3600) / 60) + " min"
    else (s / 60).toString() + " min"

@Composable
fun StatBox(value: String, label: String, modifier: Modifier) {
    val fg = MaterialTheme.colorScheme.onSurface
    Column(
        modifier.clip(RoundedCornerShape(24.dp)).background(fg.copy(alpha = 0.07f))
            .padding(vertical = 18.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.7f),
            textAlign = TextAlign.Center)
    }
}

@Composable
fun ProfileScreen2(bookCount: Int, onSettings: () -> Unit) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    var goal by remember { mutableStateOf(Stats.goal(ctx)) }
    val goals = listOf(10, 20, 30, 60)
    val today = Stats.day(ctx, LocalDate.now())
    val total = Stats.total(ctx)
    val streak = Stats.streak(ctx)
    val days = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()) }
    val mx = maxOf(days.maxOf { Stats.day(ctx, it) }, 60L)
    val frac = (today.toFloat() / (goal * 60f)).coerceIn(0f, 1f)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 24.dp, start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Perfil", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium, color = accent)
            IconButton(onClick = onSettings) { Icon(Icons.Outlined.Settings, "Ajustes") }
        }
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatBox(bookCount.toString(), "Libros", Modifier.weight(1f))
            StatBox(streak.toString(), if (streak == 1) "Día de racha" else "Días de racha", Modifier.weight(1f))
            StatBox(fmtTime(total), "Tiempo total", Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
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
                if (frac >= 1f) "¡Meta cumplida!" else "Te faltan " + fmtTime(maxOf(goal * 60L - today, 0L)),
                style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.7f)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text("Cambiar meta diaria (minutos)", Modifier.padding(start = 12.dp, top = 8.dp),
            style = MaterialTheme.typography.labelLarge, color = fg.copy(alpha = 0.7f))
        PillTabs(goals.map { it.toString() }, goals.indexOf(goal).coerceAtLeast(0)) {
            goal = goals[it]
            Stats.setGoal(ctx, goals[it])
        }
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(fg.copy(alpha = 0.07f)).padding(20.dp)) {
            Text("Últimos 7 días", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth().height(110.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                days.forEach { d ->
                    val v = Stats.day(ctx, d)
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                        Box(
                            Modifier.width(22.dp).height((80f * v / mx).coerceAtLeast(4f).dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (v > 0L) accent else fg.copy(alpha = 0.12f))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            d.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault()).take(2),
                            style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}
