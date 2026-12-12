package com.gusdlcj.amatl

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun FloatingNav2(
    icons: List<ImageVector>, labels: List<String>, selected: Int,
    onSelect: (Int) -> Unit, accent: Color, fg: Color, bg: Color
) {
    val shape = RoundedCornerShape(36.dp)
    Box(Modifier.fillMaxWidth().background(bg).navigationBarsPadding()
        .padding(horizontal = 20.dp, vertical = 10.dp)) {
        Row(
            Modifier.fillMaxWidth().clip(shape).background(fg.copy(alpha = 0.06f))
                .border(1.dp, fg.copy(alpha = 0.12f), shape).padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icons.forEachIndexed { i, ic ->
                val sel = i == selected
                val w by animateFloatAsState(if (sel) 1.7f else 1f, androidx.compose.animation.core.spring(dampingRatio = 0.85f, stiffness = 380f), label = "navw")
                val fill by animateColorAsState(
                    if (sel) accent.copy(alpha = 0.2f) else Color.Transparent, label = "navfill")
                Box(
                    Modifier.weight(w).height(52.dp).clip(RoundedCornerShape(28.dp))
                        .background(fill).clickable { onSelect(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(ic, labels[i], tint = if (sel) accent else fg.copy(alpha = 0.7f))
                        if (sel) {
                            Spacer(Modifier.width(6.dp))
                            Text(labels[i], color = accent, maxLines = 1, overflow = TextOverflow.Clip,
                                style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
