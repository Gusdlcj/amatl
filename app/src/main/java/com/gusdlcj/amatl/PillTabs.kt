package com.gusdlcj.amatl

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

@Composable
fun PillTabs(opts: List<String>, sel: Int, onSel: (Int) -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val onAcc = if (accent.luminance() > 0.4f) Color(0xFF1E1A10) else Color.White
    BoxWithConstraints(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(28.dp)).background(fg.copy(alpha = 0.08f)).padding(5.dp)
    ) {
        val w = maxWidth / opts.size
        val x by animateDpAsState(w * sel, label = "pill")
        Box(Modifier.offset(x = x).width(w).height(46.dp).clip(RoundedCornerShape(23.dp)).background(accent))
        Row(Modifier.fillMaxWidth()) {
            opts.forEachIndexed { i, t ->
                val col by animateColorAsState(if (i == sel) onAcc else fg.copy(alpha = 0.7f), label = "pilltxt")
                Box(
                    Modifier.weight(1f).height(46.dp)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSel(i) },
                    contentAlignment = Alignment.Center
                ) { Text(t, color = col, style = MaterialTheme.typography.titleSmall, maxLines = 1) }
            }
        }
    }
}
