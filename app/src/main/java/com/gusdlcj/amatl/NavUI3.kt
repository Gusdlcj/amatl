package com.gusdlcj.amatl

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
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
private fun RowScope.NavItem(ic: ImageVector, label: String, sel: Boolean, accent: Color, dim: Color, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val col by animateColorAsState(if (sel) accent else dim, tween(180), label = "navc")
    val sc by animateFloatAsState(if (pressed) 0.94f else if (sel) 1.04f else 1f, tween(140), label = "navs")
    Column(
        Modifier.weight(1f).fillMaxHeight()
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .graphicsLayer { scaleX = sc; scaleY = sc },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(ic, label, Modifier.size(22.dp), tint = col)
        Spacer(Modifier.height(3.dp))
        Text(label, color = col, fontSize = 11.sp, maxLines = 1,
            fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal)
    }
}

@Composable
fun AmatlNav(
    icons: List<ImageVector>, labels: List<String>, selected: Int,
    onSelect: (Int) -> Unit, accent: Color, fg: Color, bg: Color
) {
    val dim = fg.copy(alpha = 0.6f)
    Column(Modifier.fillMaxWidth().background(bg).navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(fg.copy(alpha = 0.12f)))
        BoxWithConstraints(Modifier.fillMaxWidth().height(58.dp)) {
            val w = maxWidth / icons.size
            val x by animateDpAsState(
                w * selected + (w - 28.dp) / 2,
                tween(220, easing = FastOutSlowInEasing), label = "navind"
            )
            Row(Modifier.fillMaxSize()) {
                icons.forEachIndexed { i, ic ->
                    NavItem(ic, labels[i], i == selected, accent, dim) { onSelect(i) }
                }
            }
            Box(
                Modifier.align(Alignment.BottomStart).offset(x = x).width(28.dp).height(3.dp)
                    .clip(RoundedCornerShape(2.dp)).background(accent)
            )
        }
    }
}
