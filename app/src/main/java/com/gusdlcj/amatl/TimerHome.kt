package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlin.math.ceil

object TimerPause {
    var left by mutableStateOf(0)
}

@Composable
private fun TAction(label: String, icon: ImageVector, fg: Color, onClick: () -> Unit) {
    val shape = RoundedCornerShape(6.dp)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = fg.copy(alpha = 0.65f), style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier.width(96.dp).height(64.dp).clip(shape).border(1.5.dp, fg.copy(alpha = 0.35f), shape).clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) { Icon(icon, label, Modifier.size(28.dp), tint = fg) }
    }
}

@Composable
private fun TEditDialogOld(init: Int, presets: List<Int>, onOk: (Int) -> Unit, onCancel: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val shape = RoundedCornerShape(6.dp)
    var txt by remember { mutableStateOf(init.toString()) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Duración") },
        text = {
            Column {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { p ->
                        Text(
                            p.toString() + " min",
                            Modifier.clip(shape).border(1.dp, fg.copy(alpha = 0.3f), shape)
                                .clickable { txt = p.toString() }.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                OutlinedTextField(
                    value = txt, onValueChange = { txt = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text("Minutos (1 a 600)") }, singleLine = true, shape = shape,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { val v = txt.toIntOrNull(); if (v != null && v in 1..600) onOk(v) }) { Text("Aceptar") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancelar") } }
    )
}

@Composable
fun TimerHome(onClose: () -> Unit) {
    val ctx = LocalContext.current
    val tm = TIMER
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val onAcc = if (accent.luminance() > 0.4f) Color(0xFF1E1A10) else Color.White
    val shape = RoundedCornerShape(6.dp)
    val presets = remember { timerPresets(ctx) }
    var minutes by remember { mutableStateOf(sp.getInt("home_timer_min", presets[0])) }
    var edit by remember { mutableStateOf(false) }
    val paused = TimerPause.left > 0
    val running = tm.left > 0
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            tm.now = System.currentTimeMillis()
        }
    }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(Modifier.fillMaxSize()) {
                if (!running && !paused) PhysicsChars(Modifier.fillMaxSize())
                Column(Modifier.fillMaxSize().systemBarsPadding()) {
                    IconButton(onClick = onClose, Modifier.padding(start = 8.dp, top = 8.dp)) {
                        Icon(Icons.Outlined.Close, "Cerrar", tint = fg.copy(alpha = 0.7f))
                    }
                    if (running || paused) {
                        Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Spacer(Modifier.weight(1f))
                            Text(if (paused) "EN PAUSA" else "TIEMPO RESTANTE", style = MaterialTheme.typography.labelMedium,
                                letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
                            Text(mmss(if (paused) TimerPause.left else tm.left), fontFamily = Literata, fontSize = 88.sp,
                                color = fg, maxLines = 1)
                            Text("Lectura física", color = fg.copy(alpha = 0.6f))
                            Spacer(Modifier.weight(1.3f))
                            Row(Modifier.fillMaxWidth().padding(bottom = 56.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                                TAction(if (paused) "Reanudar" else "Pausar",
                                    if (paused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause, fg) {
                                    if (paused) {
                                        val m = ceil(TimerPause.left / 60.0).toInt().coerceAtLeast(1)
                                        TimerPause.left = 0
                                        tm.start(ctx, m)
                                    } else {
                                        val l = tm.left
                                        if (l > 0) { tm.stop(); TimerPause.left = l }
                                    }
                                }
                                TAction("Terminar", Icons.Outlined.Stop, fg) { tm.stop(); TimerPause.left = 0 }
                            }
                        }
                    } else {
                        Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Spacer(Modifier.weight(1f))
                            Text(
                                "%02d:00".format(minutes),
                                Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { edit = true },
                                fontFamily = Literata, fontSize = if (minutes >= 100) 72.sp else 88.sp,
                                color = fg, maxLines = 1, softWrap = false
                            )
                            Spacer(Modifier.height(20.dp))
                            Text("LECTURA FÍSICA", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = accent)
                            Text("Úsalo cuando leas un libro impreso. Leer en papel también importa: es parte de tu hábito de lectura.",
                                Modifier.padding(horizontal = 40.dp, vertical = 8.dp), textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.75f))
                            Text("Toca el tiempo para cambiarlo.", style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.55f))
                            Spacer(Modifier.weight(1.3f))
                            Button(
                                onClick = { askNotif(ctx); tm.start(ctx, minutes) },
                                modifier = Modifier.padding(bottom = 56.dp).width(240.dp).height(56.dp), shape = shape,
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAcc)
                            ) { Text("Iniciar", style = MaterialTheme.typography.titleMedium) }
                        }
                    }
                }
            }
        }
    }
    if (edit) {
        TEditDialog(minutes, presets, { v ->
            minutes = v
            sp.edit().putInt("home_timer_min", v).apply()
            edit = false
        }) { edit = false }
    }
}
