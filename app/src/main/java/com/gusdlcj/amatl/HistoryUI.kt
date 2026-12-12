package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HistoryScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val onAcc = if (accent.luminance() > 0.4f) Color(0xFF1E1A10) else Color.White
    val today = remember { LocalDate.now() }
    val nowM = remember { YearMonth.from(today) }
    var month by remember { mutableStateOf(nowM) }
    var drag by remember { mutableStateOf(0f) }
    val n = month.lengthOfMonth()
    val secs = remember(month) { (1..n).map { Stats.day(ctx, month.atDay(it)) } }
    val read = secs.count { it > 0L }
    val tot = secs.sum()
    val best = secs.maxOrNull() ?: 0L
    val avg = if (read > 0) tot / read else 0L
    val cells = ArrayList<Int?>().apply {
        repeat(month.atDay(1).dayOfWeek.value - 1) { add(null) }
        for (i in 1..n) add(i)
    }
    val rows = cells.chunked(7)
    val mname = month.month.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())
        .replaceFirstChar { it.uppercase() } + " de " + month.year
    val f = remember { DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale.getDefault()) }
    val canNext = month.isBefore(nowM)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            Box(
                Modifier.size(52.dp).clip(CircleShape).background(fg.copy(alpha = 0.08f)).clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver") }
            Spacer(Modifier.height(28.dp))
            Text("PERFIL", style = MaterialTheme.typography.labelLarge, color = fg.copy(alpha = 0.5f))
            Text("Historial", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                .background(fg.copy(alpha = 0.05f)).padding(16.dp)
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).size(width = 44.dp, height = 5.dp)
                .clip(RoundedCornerShape(3.dp)).background(fg.copy(alpha = 0.3f)))
            Spacer(Modifier.height(16.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(fg.copy(alpha = 0.07f))
                    .pointerInput(month) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (drag > 120f) month = month.minusMonths(1)
                                else if (drag < -120f && month.isBefore(nowM)) month = month.plusMonths(1)
                                drag = 0f
                            },
                            onDragCancel = { drag = 0f }
                        ) { _, d -> drag += d }
                    }
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { month = month.minusMonths(1) }) { Icon(Icons.Outlined.ChevronLeft, "Mes anterior") }
                    Text(mname, Modifier.weight(1f), textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { month = month.plusMonths(1) }, enabled = canNext) {
                        Icon(Icons.Outlined.ChevronRight, "Mes siguiente")
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth()) {
                    BigNum(read.toString(), "DÍAS", Modifier.weight(1f))
                    BigNum(fmtTime(tot), "TIEMPO", Modifier.weight(1f))
                    BigNum(fmtTime(avg), "PROMEDIO", Modifier.weight(1f))
                    BigNum(fmtTime(best), "MEJOR DÍA", Modifier.weight(1f))
                }
                HorizontalDivider(Modifier.padding(vertical = 14.dp), color = fg.copy(alpha = 0.12f))
                Row(Modifier.fillMaxWidth()) {
                    "LMXJVSD".forEach {
                        Text(it.toString(), Modifier.weight(1f), textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.5f))
                    }
                }
                Spacer(Modifier.height(6.dp))
                rows.forEach { r ->
                    Row(Modifier.fillMaxWidth()) {
                        for (i in 0 until 7) {
                            val d = r.getOrNull(i)
                            Box(Modifier.weight(1f).aspectRatio(1f).padding(3.dp), contentAlignment = Alignment.Center) {
                                if (d != null) {
                                    val date = month.atDay(d)
                                    val s = secs[d - 1]
                                    val future = date.isAfter(today)
                                    Box(
                                        Modifier.fillMaxSize().clip(CircleShape)
                                            .background(if (s > 0L) accent else Color.Transparent)
                                            .then(if (date == today) Modifier.border(2.dp, fg, CircleShape) else Modifier),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(d.toString(),
                                            color = if (s > 0L) onAcc else if (future) fg.copy(alpha = 0.3f) else fg)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(fg.copy(alpha = 0.07f)).padding(20.dp)) {
                val days = (n downTo 1).filter { secs[it - 1] > 0L }
                if (days.isEmpty()) {
                    Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.CalendarMonth, null, Modifier.size(44.dp), tint = fg.copy(alpha = 0.5f))
                        Spacer(Modifier.height(12.dp))
                        Text("Ninguna lectura este mes", style = MaterialTheme.typography.titleMedium)
                        Text("Desliza de lado o usa las flechas para ver otros meses.",
                            textAlign = TextAlign.Center, color = fg.copy(alpha = 0.6f),
                            style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    days.forEach { d ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                            Text(month.atDay(d).format(f).replaceFirstChar { it.uppercase() }, Modifier.weight(1f))
                            Text(fmtTime(secs[d - 1]), color = accent)
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
