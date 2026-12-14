package com.gusdlcj.amatl

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Notif {
    private const val RUN = "amatl_timer"
    private const val END = "amatl_timer_end"

    private fun nm(c: Context) = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private fun setup(c: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            nm(c).createNotificationChannel(
                NotificationChannel(RUN, "Temporizador de lectura", NotificationManager.IMPORTANCE_LOW))
            nm(c).createNotificationChannel(
                NotificationChannel(END, "Sesión terminada", NotificationManager.IMPORTANCE_HIGH))
        }
    }

    private fun open(c: Context): PendingIntent = PendingIntent.getActivity(
        c, 0,
        Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    fun running(c: Context, endAt: Long, min: Int) {
        setup(c)
        val n = NotificationCompat.Builder(c, RUN)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle("Leyendo con Amatl")
            .setContentText("Sesión de " + min + " min")
            .setUsesChronometer(true).setChronometerCountDown(true)
            .setWhen(endAt).setShowWhen(true)
            .setOngoing(true).setOnlyAlertOnce(true)
            .setContentIntent(open(c)).build()
        try { nm(c).notify(1, n) } catch (e: Exception) { }
    }

    fun done(c: Context, min: Int) {
        setup(c)
        nm(c).cancel(1)
        val n = NotificationCompat.Builder(c, END)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle("¡Sesión completada!")
            .setContentText("Leíste " + min + " minutos.")
            .setAutoCancel(true).setContentIntent(open(c)).build()
        try { nm(c).notify(2, n) } catch (e: Exception) { }
    }

    fun cancel(c: Context) {
        nm(c).cancel(1)
        nm(c).cancel(2)
    }
}

fun askNotif(c: Context) {
    if (Build.VERSION.SDK_INT >= 33 &&
        c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
        (c as? Activity)?.requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 2)
    }
}

fun mmss(s: Int): String = (s / 60).toString() + ":" + String.format("%02d", s % 60)

class TimerSt {
    var endAt by mutableStateOf(0L)
    var minutes by mutableStateOf(0)
    var now by mutableStateOf(System.currentTimeMillis())
    var done by mutableStateOf(false)
    var doneMin by mutableStateOf(0)
    var dialog by mutableStateOf(false)
    private val h = Handler(Looper.getMainLooper())
    private var app: Context? = null
    private val fin = Runnable { finish() }

    var pausedAt by mutableStateOf(0L)
    fun pause() { if (endAt > 0L && pausedAt == 0L) { pausedAt = System.currentTimeMillis(); h.removeCallbacks(fin); app?.let { Notif.cancel(it) } } }
    fun resume(c: Context) { if (pausedAt > 0L) { val t = System.currentTimeMillis(); endAt += t - pausedAt; pausedAt = 0L; now = t; app = c.applicationContext; schedule(); Notif.running(c.applicationContext, endAt, minutes) } }

    val left: Int
        get() = if (endAt == 0L) 0 else ((endAt - (if (pausedAt > 0L) pausedAt else now) + 999L) / 1000L).toInt().coerceAtLeast(0)

    private fun schedule() {
        h.removeCallbacks(fin)
        h.postDelayed(fin, (endAt - System.currentTimeMillis()).coerceAtLeast(0L))
    }

    fun start(c: Context, m: Int) {
        app = c.applicationContext
        now = System.currentTimeMillis()
        minutes = m
        endAt = now + m * 60000L; pausedAt = 0L
        dialog = false
        done = false
        schedule()
        Notif.running(c.applicationContext, endAt, minutes)
    }

    fun extend(c: Context, m: Int) {
        if (endAt == 0L) {
            start(c, m)
            return
        }
        minutes += m
        endAt += m * 60000L
        schedule()
        app?.let { Notif.running(it, endAt, minutes) }
    }

    fun stop() {
        h.removeCallbacks(fin)
        endAt = 0L; pausedAt = 0L
        minutes = 0
        dialog = false
        app?.let { Notif.cancel(it) }
    }

    fun dismissDone() {
        done = false
        app?.let { Notif.cancel(it) }
    }

    private fun finish() {
        doneMin = minutes
        endAt = 0L; pausedAt = 0L
        minutes = 0
        done = true
        app?.let { if (it.getSharedPreferences("amatl", Context.MODE_PRIVATE).getBoolean("t_notify", true)) Notif.done(it, doneMin) }
    }
}

val TIMER = TimerSt()

@Composable
fun rememberTimer(): TimerSt {
    val ctx = LocalContext.current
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
            TIMER.now = System.currentTimeMillis()
            if (active) {
                pending[0] += 1
                if (pending[0] >= 10) {
                    Stats.add(ctx, pending[0])
                    pending[0] = 0
                }
            }
        }
    }
    return TIMER
}

@Composable
fun TimerButton(tm: TimerSt, fg: Color, accent: Color) {
    val running = tm.left > 0
    var ticks by remember { mutableStateOf(0) }
    LaunchedEffect(tm.now) { ticks += 1 }
    val ang by animateFloatAsState(ticks * 6f, tween(1000, easing = LinearEasing), label = "hand")
    val col = if (running) accent else fg
    TextButton(onClick = { tm.dialog = true }, contentPadding = PaddingValues(horizontal = 8.dp)) {
        Canvas(Modifier.size(24.dp)) {
            val r = size.minDimension / 2f - 2.dp.toPx()
            val mid = center
            drawCircle(col, r, mid, style = Stroke(2.dp.toPx()))
            drawLine(col, Offset(mid.x, 0f), Offset(mid.x, 2.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
            rotate(if (running) ang else 0f, mid) {
                drawLine(col, mid, Offset(mid.x, mid.y - r * 0.7f), 2.dp.toPx(), StrokeCap.Round)
            }
        }
        if (running) {
            Spacer(Modifier.width(6.dp))
            Text(mmss(tm.left), color = accent, fontSize = 14.sp)
        }
    }
}

@Composable
fun TimerDialogs(tm: TimerSt) {
    val ctx = LocalContext.current
    var custom by remember { mutableStateOf("") }
    if (tm.dialog && false) {
        val running = tm.left > 0
        AlertDialog(
            onDismissRequest = { tm.dialog = false },
            title = { Text(if (running) "Sesión en curso" else "Temporizador de lectura") },
            text = {
                Column {
                    if (running) {
                        Text("Quedan " + mmss(tm.left) + ". ¿Quieres leer más? Suma tiempo:")
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5, 10, 15).forEach { m ->
                                FilledTonalButton(
                                    onClick = { tm.extend(ctx, m) },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(0.dp)
                                ) { Text("+" + m) }
                            }
                        }
                    } else {
                        Text("Elige cuánto quieres leer o escribe tu propio tiempo.")
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10, 20, 30, 45).forEach { m ->
                                FilledTonalButton(
                                    onClick = { askNotif(ctx); tm.start(ctx, m) },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(0.dp)
                                ) { Text(m.toString()) }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = custom,
                                onValueChange = { custom = it.filter { ch -> ch.isDigit() }.take(3) },
                                label = { Text("Minutos") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = {
                                val m = custom.toIntOrNull() ?: 0
                                if (m in 1..600) { askNotif(ctx); tm.start(ctx, m) }
                            }) { Text("Iniciar") }
                        }
                    }
                }
            },
            confirmButton = {
                if (running) TextButton(onClick = { tm.stop() }) { Text("Detener") }
            },
            dismissButton = { TextButton(onClick = { tm.dialog = false }) { Text("Cerrar") } }
        )
    }
    if (tm.done) {
        AlertDialog(
            onDismissRequest = { tm.dismissDone() },
            title = { Text("¡Sesión completada!") },
            text = {
                Column {
                    Text("Leíste " + tm.doneMin + " minutos. ¿Quieres seguir un rato más?")
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15).forEach { m ->
                            FilledTonalButton(
                                onClick = { tm.start(ctx, m) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(0.dp)
                            ) { Text("+" + m) }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { tm.dismissDone() }) { Text("Terminar") } }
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
                    Text("  ·  " + mmss(left), color = accent, fontSize = 11.sp)
                }
            }
            Text(time + "  ·  " + battery + "%", color = dim, fontSize = 11.sp)
        }
    }
}
