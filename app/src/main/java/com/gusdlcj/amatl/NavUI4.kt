package com.gusdlcj.amatl

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun NavCell(ic: ImageVector, label: String, sel: Boolean, accent: Color, dim: Color, mod: Modifier, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val col by animateColorAsState(if (sel) accent else dim, tween(180), label = "nc")
    val sc by animateFloatAsState(if (pressed) 0.94f else if (sel) 1.04f else 1f, tween(140), label = "ns")
    Column(
        mod.fillMaxHeight().clickable(interactionSource = src, indication = null, onClick = onClick)
            .graphicsLayer { scaleX = sc; scaleY = sc },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Icon(ic, label, Modifier.size(22.dp), tint = col)
        if (sel) {
            Spacer(Modifier.height(3.dp))
            Text(label, color = col, fontSize = 11.sp, maxLines = 1, softWrap = false, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun AmatlNav2(
    icons: List<ImageVector>, labels: List<String>, selected: Int,
    onSelect: (Int) -> Unit, accent: Color, fg: Color, bg: Color
) {
    val dim = fg.copy(alpha = 0.6f)
    val ws = icons.indices.map { i ->
        animateFloatAsState(if (i == selected) 2f else 1f, tween(220, easing = FastOutSlowInEasing), label = "nw").value
    }
    val total = ws.sum()
    Column(Modifier.fillMaxWidth().background(bg).navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(fg.copy(alpha = 0.12f)))
        BoxWithConstraints(Modifier.fillMaxWidth().height(58.dp)) {
            val unit = maxWidth / total
            val x = unit * ws.take(selected).sum() + (unit * ws[selected] - 28.dp) / 2
            Row(Modifier.fillMaxSize()) {
                icons.forEachIndexed { i, ic ->
                    NavCell(ic, labels[i], i == selected, accent, dim, Modifier.weight(ws[i])) { onSelect(i) }
                }
            }
            Box(
                Modifier.align(Alignment.BottomStart).offset(x = x).width(28.dp).height(3.dp)
                    .clip(RoundedCornerShape(2.dp)).background(accent)
            )
        }
    }
}
