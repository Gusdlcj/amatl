package com.gusdlcj.amatl

import android.content.Context
import android.os.BatteryManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TimerSt {
    var minutes by mutableStateOf(0)
    var left by mutableStateOf(0)
    var done by mutableStateOf(false)
    var doneMin by mutableStateOf(0)
    var dialog by mutableStateOf(false)

    fun start(m: Int) {
        minutes = m
        left = m * 60
        dialog = false
    }

    fun stop() {
        minutes = 0
        left = 0
        dialog = false
    }
}

@Composable
fun rememberTimer(): TimerSt {
    val ctx = LocalContext.current
    val tm = remember { TimerSt() }
    var active by remember { mutableStateOf(true) }
    val pending = remember { intArrayOf(0) }
    DisposableEffect(Unit) {
        val owner = ctx as ComponentActivity
        val ob = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_PAUSE) active = false
            if (e == Lifecycle.Event.ON_RESUME) active = true
        }
        owner.lifecycle.addObserver(ob)
        onDispose {
            owner.lifecycle.removeObserver(ob)
            if (pending[0] > 0) {
                Stats.add(ctx, pending[0])
                pending[0] = 0
            }
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            if (active) {
                pending[0] += 1
                if (pending[0] >= 10) {
                    Stats.add(ctx, pending[0])
                    pending[0] = 0
                }
                if (tm.left > 0) {
                    tm.left -= 1
                    if (tm.left == 0) {
                        tm.doneMin = tm.minutes
                        tm.minutes = 0
                        tm.done = true
                    }
                }
            }
        }
    }
    return tm
}

@Composable
fun TimerDialogs(tm: TimerSt) {
    if (tm.dialog) {
        AlertDialog(
            onDismissRequest = { tm.dialog = false },
            title = { Text("Temporizador de lectura") },
            text = {
                Column {
                    Text(
                        if (tm.left > 0) "Hay una sesión en curso. Puedes detenerla o iniciar otra."
                        else "Elige cuánto quieres leer. Te avisaremos al terminar."
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 20, 30, 45).forEach { m ->
                            FilledTonalButton(
                                onClick = { tm.start(m) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(0.dp)
                            ) { Text(m.toString()) }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("minutos", style = MaterialTheme.typography.labelMedium)
                }
            },
            confirmButton = {
                if (tm.left > 0) TextButton(onClick = { tm.stop() }) { Text("Detener") }
            },
            dismissButton = { TextButton(onClick = { tm.dialog = false }) { Text("Cerrar") } }
        )
    }
    if (tm.done) {
        AlertDialog(
            onDismissRequest = { tm.done = false },
            title = { Text("¡Sesión completada!") },
            text = { Text("Leíste " + tm.doneMin + " minutos. ¡Buen trabajo!") },
            confirmButton = { TextButton(onClick = { tm.done = false }) { Text("Aceptar") } }
        )
    }
}

@Composable
fun StatusLine2(progress: Float, label: String, fg: Color, accent: Color, left: Int) {
    val ctx = LocalContext.current
    var time by remember { mutableStateOf("") }
    var battery by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        while (true) {
            time = fmt.format(Date())
            battery = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            delay(20000)
        }
    }
    val p = progress.coerceIn(0f, 1f)
    val dim = fg.copy(alpha = 0.7f)
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(fg.copy(alpha = 0.12f))) {
            Box(Modifier.fillMaxWidth(p).fillMaxHeight().background(accent))
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = dim, fontSize = 11.sp)
            Row {
                Text((p * 100).toInt().toString() + "%", color = dim, fontSize = 11.sp)
                if (left > 0) {
                    Text("  ·  " + (left / 60) + ":" + String.format("%02d", left % 60),
                        color = accent, fontSize = 11.sp)
                }
            }
            Text(time + "  ·  " + battery + "%", color = dim, fontSize = 11.sp)
        }
    }
}
