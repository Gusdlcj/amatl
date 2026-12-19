package com.gusdlcj.amatl

import androidx.compose.foundation.border
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

fun timerPresets(c: Context): List<Int> {
    val s = c.getSharedPreferences("amatl", Context.MODE_PRIVATE).getString("t_presets", "10,20,30,45") ?: "10,20,30,45"
    val l = s.split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 1..600 }
    return if (l.size == 4) l else listOf(10, 20, 30, 45)
}

@Composable
fun StepRow(label: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        StepBtn(Icons.Outlined.Remove, onMinus)
        Text(value, Modifier.width(84.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        StepBtn(Icons.Outlined.Add, onPlus)
    }
}

@Composable
fun TimerSettings(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    var p by remember { mutableStateOf(timerPresets(ctx)) }
    var notify by remember { mutableStateOf(sp.getBoolean("t_notify", true)) }
    var goal by remember { mutableStateOf(Stats.goal(ctx)) }
    fun save(l: List<Int>) { p = l; sp.edit().putString("t_presets", l.joinToString(",")).apply() }
    fun chg(i: Int, d: Int) = save(p.mapIndexed { j, v -> if (j == i) (v + d).coerceIn(5, 240) else v })
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        EditorialHeader("Temporizador", onBack)
        EdSection("Tiempos rápidos")
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(6.dp))
            .border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(16.dp)) {
            p.forEachIndexed { i, v -> StepRow("Opción " + (i + 1), v.toString() + " min", { chg(i, -5) }, { chg(i, 5) }) }
            Text("Aparecen al tocar el reloj dentro de un libro.", style = MaterialTheme.typography.bodySmall,
                color = fg.copy(alpha = 0.6f))
        }
        EdSection("Meta diaria")
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(6.dp))
            .border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(16.dp)) {
            StepRow("Leer cada día", goal.toString() + " min",
                { goal = (goal - 5).coerceAtLeast(5); Stats.setGoal(ctx, goal) },
                { goal = (goal + 5).coerceAtMost(240); Stats.setGoal(ctx, goal) })
        }
        EdSection("Avisos")
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(6.dp))
            .border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Notificar al terminar", style = MaterialTheme.typography.titleMedium)
                Text("Muestra un aviso cuando acaba la sesión.", style = MaterialTheme.typography.bodyMedium,
                    color = fg.copy(alpha = 0.7f))
            }
            Switch(checked = notify, onCheckedChange = { notify = it; sp.edit().putBoolean("t_notify", it).apply() })
        }
        Spacer(Modifier.height(32.dp))
    }
}
