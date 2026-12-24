package com.gusdlcj.amatl

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun TimerTab() {
    val ctx = LocalContext.current
    val tm = TIMER
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val onAcc = if (accent.luminance() > 0.4f) Color(0xFF1E1A10) else Color.White
    val shape = RoundedCornerShape(6.dp)
    val presets = remember { timerPresets(ctx) }
    var sel by remember { mutableStateOf(presets[0]) }
    var custom by remember { mutableStateOf("") }
    val running = tm.left > 0
    val m = custom.toIntOrNull()?.takeIf { it in 1..600 } ?: sel
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            tm.now = System.currentTimeMillis()
        }
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 28.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Temporizador", fontFamily = Literata, fontSize = 34.sp, color = fg)
                Text("Sesiones de lectura con aviso al terminar", Modifier.padding(top = 4.dp), color = fg.copy(alpha = 0.65f))
            }
            Icon(Icons.Outlined.Timer, null, tint = accent)
        }
        HorizontalDivider(Modifier.padding(top = 18.dp), color = fg.copy(alpha = 0.14f))
        if (running) {
            Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text("TIEMPO RESTANTE", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
                Text(mmss(tm.left), fontFamily = Literata, fontSize = 80.sp, color = fg)
                Text("de " + tm.minutes + " minutos", color = fg.copy(alpha = 0.65f))
                Spacer(Modifier.height(28.dp))
                Row {
                    listOf(5, 10, 15).forEach { x ->
                        TextButton(onClick = { tm.extend(ctx, x) }) { Text("+" + x + " min", color = accent) }
                    }
                }
            }
            OutlinedButton(onClick = { tm.stop() }, modifier = Modifier.fillMaxWidth().padding(20.dp).height(54.dp), shape = shape) {
                Text("Detener sesión")
            }
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                EdSection("Duración")
                HorizontalDivider(color = fg.copy(alpha = 0.14f))
                presets.forEach { p ->
                    Row(
                        Modifier.fillMaxWidth().clickable { sel = p; custom = "" }.padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(p.toString() + " minutos", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        if (custom.isEmpty() && p == sel) Icon(Icons.Outlined.Check, null, tint = accent)
                    }
                    HorizontalDivider(color = fg.copy(alpha = 0.1f))
                }
                EdSection("Otra duración")
                OutlinedTextField(
                    value = custom, onValueChange = { custom = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text("Minutos (1 a 600)") }, singleLine = true, shape = shape,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                )
            }
            Button(
                onClick = { askNotif(ctx); tm.start(ctx, m) },
                modifier = Modifier.fillMaxWidth().padding(20.dp).height(54.dp), shape = shape,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAcc)
            ) { Text("Iniciar · " + m + " min", style = MaterialTheme.typography.titleMedium) }
        }
    }
    TimerDialogs(tm)
}
