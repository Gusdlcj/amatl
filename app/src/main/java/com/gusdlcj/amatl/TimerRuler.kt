package com.gusdlcj.amatl

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

private const val RMIN = 1
private const val RMAX = 240

@OptIn(ExperimentalTextApi::class)
@Composable
private fun TimeRuler(anim: Animatable<Float, AnimationVector1D>, fg: Color, accent: Color) {
    val scope = rememberCoroutineScope()
    val measurer = rememberTextMeasurer()
    val pxPer = with(LocalDensity.current) { 22.dp.toPx() }
    val drag = rememberDraggableState { d -> scope.launch { anim.snapTo(anim.value - d / pxPer) } }
    Canvas(
        Modifier.fillMaxWidth().height(190.dp).draggable(
            drag, Orientation.Horizontal,
            onDragStopped = { vel ->
                scope.launch {
                    anim.animateDecay(-vel / pxPer, exponentialDecay(frictionMultiplier = 1.6f))
                    anim.animateTo(anim.value.roundToInt().toFloat(), tween(120))
                }
            }
        )
    ) {
        val cx = size.width / 2f
        val value = anim.value
        val cur = value.roundToInt().coerceIn(RMIN, RMAX)
        val labelY = 44.dp.toPx()
        val top = 100.dp.toPx()
        val lo = floor(value - cx / pxPer).toInt().coerceAtLeast(RMIN)
        val hi = ceil(value + cx / pxPer).toInt().coerceAtMost(RMAX)
        for (m in lo..hi) {
            val x = cx + (m - value) * pxPer
            val on = m == cur
            val len = if (on || m % 5 == 0) 44.dp.toPx() else 22.dp.toPx()
            val wd = (if (on) 5.dp else 3.dp).toPx()
            drawRoundRect(if (on) accent else fg.copy(alpha = 0.18f), Offset(x - wd / 2f, top), Size(wd, len), CornerRadius(wd / 2f))
            if (m % 5 == 0 && abs(m - value) > 3.2f) {
                val t = measurer.measure(m.toString(), TextStyle(fontFamily = Literata, fontSize = 22.sp,
                    fontWeight = FontWeight.Medium, color = fg.copy(alpha = 0.3f)))
                drawText(t, topLeft = Offset(x - t.size.width / 2f, labelY - t.size.height / 2f))
            }
        }
        val big = measurer.measure(cur.toString(), TextStyle(fontFamily = Literata, fontSize = 72.sp,
            fontWeight = FontWeight.Medium, color = accent))
        drawText(big, topLeft = Offset(cx - big.size.width / 2f, labelY - big.size.height / 2f))
        val ty = top + 44.dp.toPx() + 20.dp.toPx()
        val tri = Path().apply {
            moveTo(cx, ty)
            lineTo(cx - 10.dp.toPx(), ty + 14.dp.toPx())
            lineTo(cx + 10.dp.toPx(), ty + 14.dp.toPx())
            close()
        }
        drawPath(tri, accent)
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun TEditDialog(init: Int, presets: List<Int>, onOk: (Int) -> Unit, onCancel: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val onAcc = if (accent.luminance() > 0.4f) Color(0xFF1E1A10) else Color.White
    val anim = remember {
        Animatable(init.coerceIn(RMIN, RMAX).toFloat()).apply { updateBounds(RMIN.toFloat(), RMAX.toFloat()) }
    }
    val cur = anim.value.roundToInt().coerceIn(RMIN, RMAX)
    val haptic = LocalHapticFeedback.current
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(cur) {
        if (first) first = false else haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    Dialog(onDismissRequest = onCancel, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().systemBarsPadding()) {
                IconButton(onClick = onCancel, Modifier.padding(start = 8.dp, top = 8.dp)) {
                    Icon(Icons.Outlined.Close, "Cancelar", tint = fg.copy(alpha = 0.7f))
                }
                Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.weight(1f))
                    Text("DURACIÓN", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
                    Spacer(Modifier.height(12.dp))
                    TimeRuler(anim, fg, accent)
                    Text(if (cur == 1) "minuto" else "minutos", color = fg.copy(alpha = 0.65f))
                    Text("Desliza para elegir el tiempo.", Modifier.padding(top = 6.dp),
                        style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.5f))
                    Spacer(Modifier.weight(1.3f))
                    Button(
                        onClick = { onOk(cur) },
                        modifier = Modifier.padding(bottom = 56.dp).width(240.dp).height(56.dp),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAcc)
                    ) { Text("Listo", style = MaterialTheme.typography.titleMedium) }
                }
            }
        }
    }
}
