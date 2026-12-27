package com.gusdlcj.amatl

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HLabel(t: String) {
    val fg = MaterialTheme.colorScheme.onSurface
    Text(t.uppercase(), Modifier.padding(top = 32.dp, bottom = 12.dp), style = MaterialTheme.typography.labelMedium,
        letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
}

@Composable
fun HStreak(streak: Int, days: List<Triple<Char, Boolean, Boolean>>) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(4.dp)
    Row(verticalAlignment = Alignment.Bottom) {
        Text(streak.toString(), fontFamily = Literata, fontSize = 52.sp, color = fg)
        Text(if (streak == 1) "día" else "días", Modifier.padding(start = 10.dp, bottom = 10.dp),
            fontFamily = Literata, fontSize = 22.sp, color = fg.copy(alpha = 0.8f))
    }
    Text(if (streak == 0) "Lee hoy para comenzar tu racha." else "Cada día de lectura cuenta.",
        color = fg.copy(alpha = 0.65f))
    Spacer(Modifier.height(16.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        days.forEach { (l, read, isToday) ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.fillMaxWidth().aspectRatio(1f).clip(shape)
                        .background(if (read) accent else Color.Transparent)
                        .border(if (isToday) 2.dp else 1.dp,
                            if (read) accent else if (isToday) fg else fg.copy(alpha = 0.2f), shape)
                )
                Spacer(Modifier.height(5.dp))
                Text(l.toString(), style = MaterialTheme.typography.labelSmall,
                    color = if (isToday) fg else fg.copy(alpha = 0.6f))
            }
        }
    }
}


@Composable
fun HContinue(items: List<Pair<Book, Float>>, onOpen: (Book) -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
        items.forEach { (b, p) ->
            Column(
                Modifier.width(104.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onOpen(b) }
            ) {
                Cover2(b, Modifier.fillMaxWidth().aspectRatio(2f / 3f))
                Box(Modifier.padding(top = 8.dp).fillMaxWidth().height(2.dp).background(fg.copy(alpha = 0.15f))) {
                    Box(Modifier.fillMaxWidth(p.coerceIn(0f, 1f)).fillMaxHeight().background(accent))
                }
                Text(b.title, Modifier.padding(top = 8.dp), maxLines = 2, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall)
                Text((p * 100).toInt().toString() + "%", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.6f))
            }
        }
    }
}
