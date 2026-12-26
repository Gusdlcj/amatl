package com.gusdlcj.amatl

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.random.Random

val CHARS = listOf("A", "M", "A", "T", "L", "¶", "§", "&", "@", "#", "*", "†", "¿")
private const val GLYPH_N = 7
private const val GRAV = 1100f

class CharSim(val n: Int, val r: Float) {
    val px = FloatArray(n)
    val py = FloatArray(n)
    val vx = FloatArray(n)
    val vy = FloatArray(n)
    val ang = FloatArray(n)
    var w = 0f
    var h = 0f
    var ready = false

    fun setup(w0: Float, h0: Float) {
        w = w0
        h = h0
        val rnd = Random(System.nanoTime())
        for (i in 0 until n) {
            px[i] = r + rnd.nextFloat() * (w - 2 * r).coerceAtLeast(1f)
            py[i] = r + rnd.nextFloat() * (h * 0.4f)
            vx[i] = 0f
            vy[i] = 0f
            ang[i] = (rnd.nextFloat() - 0.5f) * 0.8f
        }
        ready = true
    }

    fun resize(w0: Float, h0: Float) { w = w0; h = h0 }

    private fun walls() {
        for (i in 0 until n) {
            if (px[i] < r) { px[i] = r; if (vx[i] < 0f) vx[i] = -vx[i] * 0.25f; vy[i] *= 0.97f }
            if (px[i] > w - r) { px[i] = w - r; if (vx[i] > 0f) vx[i] = -vx[i] * 0.25f; vy[i] *= 0.97f }
            if (py[i] < r) { py[i] = r; if (vy[i] < 0f) vy[i] = -vy[i] * 0.25f; vx[i] *= 0.97f }
            if (py[i] > h - r) { py[i] = h - r; if (vy[i] > 0f) vy[i] = -vy[i] * 0.25f; vx[i] *= 0.97f }
        }
    }

    private fun pairs() {
        val md = 2f * r
        for (i in 0 until n - 1) {
            for (j in i + 1 until n) {
                val dx = px[j] - px[i]
                val dy = py[j] - py[i]
                val d2 = dx * dx + dy * dy
                if (d2 < md * md) {
                    var d = sqrt(d2)
                    var nx = 1f
                    var ny = 0f
                    if (d > 0.001f) { nx = dx / d; ny = dy / d } else d = 0.001f
                    val ov = (md - d) / 2f
                    px[i] -= nx * ov; py[i] -= ny * ov
                    px[j] += nx * ov; py[j] += ny * ov
                    val vn = (vx[j] - vx[i]) * nx + (vy[j] - vy[i]) * ny
                    if (vn < 0f) {
                        val imp = -(1.2f) * vn / 2f
                        vx[i] -= imp * nx; vy[i] -= imp * ny
                        vx[j] += imp * nx; vy[j] += imp * ny
                    }
                }
            }
        }
    }

    fun step(dt0: Float, gx: Float, gy: Float) {
        if (!ready) return
        val dt = min(dt0, 1f / 30f) / 2f
        repeat(2) {
            for (i in 0 until n) {
                vx[i] = (vx[i] + gx * dt) * (1f - 0.6f * dt)
                vy[i] = (vy[i] + gy * dt) * (1f - 0.6f * dt)
                px[i] += vx[i] * dt
                py[i] += vy[i] * dt
                ang[i] += vx[i] / r * dt * 0.5f
            }
            repeat(3) { pairs(); walls() }
        }
    }
}

@OptIn(ExperimentalTextApi::class)
@Composable
fun PhysicsChars(modifier: Modifier) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current.density
    val accent = MaterialTheme.colorScheme.primary
    val fg = MaterialTheme.colorScheme.onSurface
    val reduce = remember { reducedMotion(ctx) }
    val sim = remember { CharSim(CHARS.size + GLYPH_N, 27f * density) }
    val picks = remember { ALL_GLYPHS.shuffled().take(GLYPH_N) }
    val glyphColor = fg.copy(alpha = 0.5f)
    val g = remember { floatArrayOf(0f, 1f) }
    var tick by remember { mutableStateOf(0L) }
    val measurer = rememberTextMeasurer()
    val layouts = remember(accent, fg) {
        CHARS.mapIndexed { i, c ->
            measurer.measure(
                c,
                TextStyle(
                    fontFamily = Literata, fontWeight = FontWeight.Medium, fontSize = 44.sp,
                    color = if (i < 5) accent else fg.copy(alpha = 0.4f)
                )
            )
        }
    }
    DisposableEffect(Unit) {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val s = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val l = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                val x = e.values[0]
                val y = e.values[1]
                val sx: Float
                val sy: Float
                when (view.display?.rotation ?: 0) {
                    1 -> { sx = -y; sy = x }
                    2 -> { sx = -x; sy = -y }
                    3 -> { sx = y; sy = -x }
                    else -> { sx = x; sy = y }
                }
                var tx = -sx / 9.81f
                var ty = sy / 9.81f
                val m = sqrt(tx * tx + ty * ty)
                if (m > 1.3f) { tx = tx / m * 1.3f; ty = ty / m * 1.3f }
                g[0] = g[0] * 0.85f + tx * 0.15f
                g[1] = g[1] * 0.85f + ty * 0.15f
            }
            override fun onAccuracyChanged(s: Sensor?, a: Int) {}
        }
        if (s != null && !reduce) sm.registerListener(l, s, SensorManager.SENSOR_DELAY_GAME)
        onDispose { sm.unregisterListener(l) }
    }
    LaunchedEffect(Unit) {
        if (reduce) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { t ->
                val dt = if (last == 0L) 0.016f else (t - last) / 1_000_000_000f
                last = t
                sim.step(dt, g[0] * GRAV * density, (g[1] + 0.12f) * GRAV * density)
                tick = t
            }
        }
    }
    Canvas(
        modifier.onSizeChanged { sz ->
            if (!sim.ready) {
                sim.setup(sz.width.toFloat(), sz.height.toFloat())
                if (reduce) {
                    repeat(240) { sim.step(1f / 60f, 0f, GRAV * density) }
                    tick += 1
                }
            } else sim.resize(sz.width.toFloat(), sz.height.toFloat())
        }
    ) {
        @Suppress("UNUSED_VARIABLE") val redraw = tick
        val gs = 44.dp.toPx()
        for (i in 0 until sim.n) {
            val cx = sim.px[i]
            val cy = sim.py[i]
            rotate(sim.ang[i] * 57.29578f, Offset(cx, cy)) {
                if (i < layouts.size) {
                    val lay = layouts[i]
                    drawText(lay, topLeft = Offset(cx - lay.size.width / 2f, cy - lay.size.height / 2f))
                } else {
                    drawGlyph(picks[i - layouts.size], Offset(cx - gs / 2f, cy - gs / 2f), gs, glyphColor)
                }
            }
        }
    }
}
