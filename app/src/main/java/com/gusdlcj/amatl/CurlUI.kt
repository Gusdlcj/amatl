package com.gusdlcj.amatl

import android.graphics.Bitmap
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

class CurlAnim(val bmp: Bitmap, val mirror: Boolean, val id: Long = System.nanoTime())

fun snapCurl(v: View, mirror: Boolean): CurlAnim? = try {
    if (v.width <= 0 || v.height <= 0) null
    else {
        val b = Bitmap.createBitmap(v.width / 2, v.height / 2, Bitmap.Config.ARGB_8888)
        val cv = android.graphics.Canvas(b); cv.scale(0.5f, 0.5f); v.draw(cv)
        CurlAnim(b, mirror)
    }
} catch (e: Throwable) { null }

fun DrawScope.drawCurl(a: CurlAnim, p: Float) {
    val w = size.width
    val h = size.height
    val n = 48
    val pi = PI.toFloat()
    val r = w * 0.055f
    val f = w - p * (w + r * 1.4f)
    val tilt = w * 0.09f * sin(PI * p).toFloat()
    val verts = FloatArray((n + 1) * 4)
    val cols = IntArray((n + 1) * 2)
    for (row in 0..1) {
        val fr = f + (if (row == 0) -tilt else tilt)
        for (i in 0..n) {
            val xs = w * i / n
            val u = if (a.mirror) w - xs else xs
            val d = u - fr
            val nu: Float
            val s: Float
            if (d <= 0f) {
                nu = u
                s = 1f
            } else if (d < pi * r) {
                val th = d / r
                nu = fr + r * sin(th)
                s = 1f - 0.45f * sin(th)
            } else {
                nu = fr - (d - pi * r)
                s = 0.88f
            }
            val x = if (a.mirror) w - nu else nu
            val k = row * (n + 1) + i
            verts[k * 2] = x
            verts[k * 2 + 1] = if (row == 0) 0f else h
            val v = (s * 255f).toInt().coerceIn(0, 255)
            cols[k] = (0xFF shl 24) or (v shl 16) or (v shl 8) or v
        }
    }
    val edge = f + r
    val sx = if (a.mirror) w - edge else edge
    val ex = if (a.mirror) sx - r * 3f else sx + r * 3f
    drawRect(
        Brush.horizontalGradient(
            listOf(Color.Black.copy(alpha = 0.32f * (1f - p * 0.5f)), Color.Transparent),
            startX = sx, endX = ex
        ),
        Offset(min(sx, ex), 0f), Size(abs(ex - sx), h)
    )
    drawIntoCanvas { it.nativeCanvas.drawBitmapMesh(a.bmp, n, 1, verts, 0, cols, 0, null) }
}

@Composable
fun CurlOverlay(a: CurlAnim?, done: () -> Unit) {
    if (a == null) return
    val p = remember(a.id) { Animatable(0f) }
    LaunchedEffect(a.id) {
        p.animateTo(1f, tween(170, easing = FastOutSlowInEasing))
        done()
    }
    Canvas(Modifier.fillMaxSize()) { drawCurl(a, p.value) }
}
