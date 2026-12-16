package com.gusdlcj.amatl

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun DrawScope.leaf(p: Offset, ang: Float, len: Float, col: Color, vein: Color) {
    val path = Path().apply {
        moveTo(0f, 0f)
        quadraticBezierTo(len * 0.5f, -len * 0.4f, len, 0f)
        quadraticBezierTo(len * 0.5f, len * 0.4f, 0f, 0f)
        close()
    }
    translate(p.x, p.y) {
        rotate(ang, Offset.Zero) {
            drawPath(path, col)
            drawLine(vein, Offset(len * 0.08f, 0f), Offset(len * 0.9f, 0f), strokeWidth = 1.2f)
        }
    }
}

private fun DrawScope.branch(s: Offset, deg: Float, len: Float, n: Int, col: Color, vein: Color) {
    val r = (deg * PI / 180.0).toFloat()
    val dx = cos(r)
    val dy = sin(r)
    val nx = -dy
    val ny = dx
    fun pt(t: Float): Offset {
        val c = sin(t * PI.toFloat()) * len * 0.07f
        return Offset(s.x + dx * len * t + nx * c, s.y + dy * len * t + ny * c)
    }
    val stem = Path().apply {
        moveTo(s.x, s.y)
        for (i in 1..20) {
            val q = pt(i / 20f)
            lineTo(q.x, q.y)
        }
    }
    drawPath(stem, col, style = Stroke(width = 3f))
    for (i in 1..n) {
        val t = 0.14f + 0.86f * i / n
        val side = if (i % 2 == 0) 1f else -1f
        leaf(pt(t), deg + side * 48f, len * (0.26f - 0.13f * t), col, vein)
    }
    leaf(pt(1f), deg, len * 0.12f, col, vein)
}

@Composable
fun LeafBackdrop() {
    val bg = MaterialTheme.colorScheme.background
    val fg = MaterialTheme.colorScheme.onBackground
    val dark = bg.luminance() < 0.3f
    val col = if (dark) fg.copy(alpha = 0.07f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    val vein = bg.copy(alpha = 0.55f)
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        branch(Offset(w * 1.02f, h * 0.02f), 150f, w * 0.62f, 7, col, vein)
        branch(Offset(w * 0.80f, -h * 0.01f), 118f, w * 0.45f, 5, col, vein)
        branch(Offset(-w * 0.02f, h * 0.98f), -30f, w * 0.55f, 6, col, vein)
    }
}
