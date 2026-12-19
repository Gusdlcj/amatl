package com.gusdlcj.amatl

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp

@Composable
fun shimmerBrush(): Brush {
    val fg = MaterialTheme.colorScheme.onSurface
    val t = rememberInfiniteTransition(label = "sh")
    val x by t.animateFloat(-400f, 1400f, infiniteRepeatable(tween(1300, easing = LinearEasing)), label = "shx")
    return Brush.linearGradient(
        listOf(fg.copy(alpha = 0.07f), fg.copy(alpha = 0.16f), fg.copy(alpha = 0.07f)),
        start = Offset(x - 400f, 0f), end = Offset(x, 0f)
    )
}

fun Modifier.shimmer(): Modifier = composed { background(shimmerBrush()) }

@Composable
fun SkeletonRow() {
    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        Box(Modifier.width(52.dp).height(78.dp).clip(RoundedCornerShape(3.dp)).shimmer())
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Box(Modifier.fillMaxWidth(0.8f).height(14.dp).clip(RoundedCornerShape(3.dp)).shimmer())
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth(0.5f).height(12.dp).clip(RoundedCornerShape(3.dp)).shimmer())
        }
    }
}

@Composable
fun SkeletonList(n: Int = 6) {
    val fg = MaterialTheme.colorScheme.onSurface
    Column(Modifier.fillMaxWidth()) {
        repeat(n) {
            SkeletonRow()
            HorizontalDivider(color = fg.copy(alpha = 0.1f))
        }
    }
}
