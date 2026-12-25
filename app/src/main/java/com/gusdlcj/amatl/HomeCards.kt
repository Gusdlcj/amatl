package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun HStreakCard(streak: Int, days: List<Triple<Char, Boolean, Boolean>>) {
    val accent = MaterialTheme.colorScheme.primary
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.12f)).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Tu racha de lectura", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Icon(Icons.Outlined.MenuBook, null, tint = accent)
        }
        Spacer(Modifier.height(10.dp))
        HStreak(streak, days)
    }
}

@Composable
fun HTimerCard(onClick: () -> Unit) {
    val ctx = LocalContext.current
    val tm = TIMER
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(10.dp)
    val running = tm.left > 0 || TimerPause.left > 0
    val first = remember { timerPresets(ctx)[0] }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            tm.now = System.currentTimeMillis()
        }
    }
    Column(Modifier.fillMaxWidth().clip(shape).border(1.dp, fg.copy(alpha = 0.2f), shape).clickable(onClick = onClick).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Timer, null, tint = fg)
            Spacer(Modifier.width(12.dp))
            Text("Sesión de lectura", style = MaterialTheme.typography.titleMedium)
        }
        Text(if (running) "Sesión en curso. Toca para verla o detenerla." else "Dedica un momento a tu lectura.",
            Modifier.padding(top = 8.dp), color = fg.copy(alpha = 0.7f))
        Row(Modifier.padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (running) mmss(if (tm.left > 0) tm.left else TimerPause.left) else "%02d:00".format(first), Modifier.weight(1f),
                fontFamily = Literata, fontSize = 40.sp, color = fg)
            Text(if (running) "En curso" else "Iniciar",
                Modifier.clip(RoundedCornerShape(6.dp)).border(1.dp, accent, RoundedCornerShape(6.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                color = accent, style = MaterialTheme.typography.labelLarge)
        }
        Text("Mide tu tiempo mientras lees.", Modifier.padding(top = 10.dp),
            style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f))
    }
}

@Composable
fun HContinueRow(b: Book, prog: Float, onOpen: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val sub = if (prog > 0.95f) "Lo terminaste. Léelo de nuevo cuando quieras." else if (prog > 0.001f) "Retoma donde lo dejaste." else "Aún sin comenzar."
    Row(
        Modifier.fillMaxWidth().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onOpen),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Cover2(b, Modifier.width(76.dp).height(114.dp))
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(b.title, fontFamily = Literata, fontSize = 20.sp, lineHeight = 26.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, color = fg)
            Text(sub, Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.65f))
            if (prog > 0.001f) {
                Box(Modifier.padding(top = 12.dp).fillMaxWidth().height(3.dp).background(fg.copy(alpha = 0.15f))) {
                    Box(Modifier.fillMaxWidth(prog.coerceIn(0f, 1f)).fillMaxHeight().background(accent))
                }
            }
        }
        Icon(Icons.Outlined.ChevronRight, null, Modifier.padding(start = 8.dp), tint = fg.copy(alpha = 0.5f))
    }
}
