package com.gusdlcj.amatl

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

fun reducedMotion(c: Context): Boolean = try {
    Settings.Global.getFloat(c.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
} catch (e: Exception) { false }

@Composable
fun Modifier.reveal(delayMs: Int = 0): Modifier {
    val ctx = LocalContext.current
    val reduce = remember { reducedMotion(ctx) }
    var shown by remember { mutableStateOf(reduce) }
    val spec: AnimationSpec<Float> =
        if (reduce) snap() else tween(600, delayMillis = delayMs, easing = FastOutSlowInEasing)
    val p by animateFloatAsState(if (shown) 1f else 0f, spec, label = "rv")
    val px = with(LocalDensity.current) { 18.dp.toPx() }
    return this.onGloballyPositioned { c ->
        if (!shown) {
            val h = c.findRootCoordinates().size.height
            if (c.boundsInWindow().top < h * 0.94f) shown = true
        }
    }.graphicsLayer {
        alpha = p
        translationY = (1f - p) * px
    }
}

@Composable
fun AmateTexture(modifier: Modifier) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val base = if (dark) Color(0xFF4A3F31) else Color(0xFFD8C4A0)
    val light = if (dark) Color(0xFF6B5C47) else Color(0xFFEBDDBF)
    val shade = if (dark) Color(0xFF2E271E) else Color(0xFF9C8460)
    Canvas(modifier.semantics { contentDescription = "Hoja de papel amate con fibras vegetales visibles" }) {
        drawRect(base)
        val r = Random(11)
        val w = size.width
        val h = size.height
        repeat(750) {
            val x = r.nextFloat() * w
            val y = r.nextFloat() * h
            val len = 20f + r.nextFloat() * 90f
            val a = (r.nextFloat() * PI * 2).toFloat()
            val bend = (r.nextFloat() - 0.5f) * 40f
            val path = Path().apply {
                moveTo(x, y)
                quadraticBezierTo(x + cos(a) * len / 2 + bend, y + sin(a) * len / 2 - bend, x + cos(a) * len, y + sin(a) * len)
            }
            drawPath(
                path, color = if (r.nextBoolean()) light else shade, alpha = 0.12f + r.nextFloat() * 0.35f,
                style = Stroke(width = 0.8f + r.nextFloat() * 2.2f, cap = StrokeCap.Round)
            )
        }
        drawRect(Brush.radialGradient(listOf(Color.Transparent, shade.copy(alpha = 0.35f)), center, max(w, h) * 0.75f))
    }
}

@Composable
fun AmateImage(modifier: Modifier) {
    val ctx = LocalContext.current
    val id = remember { ctx.resources.getIdentifier("amate", "drawable", ctx.packageName) }
    if (id == 0) {
        AmateTexture(modifier.aspectRatio(1.1f))
        return
    }
    Column(modifier) {
        Image(painterResource(id), "Fotografía de papel amate artesanal", Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth)
        AmateTexture(Modifier.fillMaxWidth().height(56.dp))
    }
}
