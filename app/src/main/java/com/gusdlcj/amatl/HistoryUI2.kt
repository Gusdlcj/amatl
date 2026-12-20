package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HistoryScreen2(onBack: () -> Unit) {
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
    val mname = month.month.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())
        .replaceFirstChar { it.uppercase() } + " " + month.year
    val f = remember { DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale.getDefault()) }
    val canNext = month.isBefore(nowM)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).pointerInput(month) {
            detectHorizontalDragGestures(
                onDragEnd = {
                    if (drag > 120f) month = month.minusMonths(1)
                    else if (drag < -120f && month.isBefore(nowM)) month = month.plusMonths(1)
                    drag = 0f
                },
                onDragCancel = { drag = 0f }
            ) { _, d -> drag += d }
        }
    ) {
        EditorialHeader("Historial", onBack)
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { month = month.minusMonths(1) }) { Icon(Icons.Outlined.ChevronLeft, "Mes anterior") }
            Text(mname, Modifier.weight(1f), textAlign = TextAlign.Center, fontFamily = Literata, fontSize = 20.sp)
            IconButton(onClick = { month = month.plusMonths(1) }, enabled = canNext) { Icon(Icons.Outlined.ChevronRight, "Mes siguiente") }
        }
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
            listOf(read.toString() to "DÍAS", fmtTime(tot) to "TIEMPO", fmtTime(avg) to "PROMEDIO", fmtTime(best) to "MEJOR DÍA").forEach { (v, l) ->
                Column(Modifier.weight(1f)) {
                    Text(v, fontFamily = Literata, fontSize = 18.sp, maxLines = 1)
                    Text(l, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
                }
            }
        }
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
            "LMXJVSD".forEach {
                Text(it.toString(), Modifier.weight(1f), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.55f))
            }
        }
        cells.chunked(7).forEach { r ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                for (i in 0 until 7) {
                    val d = r.getOrNull(i)
                    Box(Modifier.weight(1f).aspectRatio(1f).padding(3.dp), contentAlignment = Alignment.Center) {
                        if (d != null) {
                            val date = month.atDay(d)
                            val s = secs[d - 1]
                            val sh = RoundedCornerShape(4.dp)
                            Box(
                                Modifier.fillMaxSize().clip(sh).background(if (s > 0L) accent else Color.Transparent)
                                    .then(if (date == today) Modifier.border(1.5.dp, fg, sh) else Modifier),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(d.toString(), color = if (s > 0L) onAcc else if (date.isAfter(today)) fg.copy(alpha = 0.3f) else fg)
                            }
                        }
                    }
                }
            }
        }
        EdSection("Lecturas del mes")
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
        val days = (n downTo 1).filter { secs[it - 1] > 0L }
        if (days.isEmpty()) {
            Text("Ninguna lectura este mes. Desliza de lado para ver otros meses.", Modifier.padding(20.dp), color = fg.copy(alpha = 0.65f))
        } else {
            days.forEach { d ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
                    Text(month.atDay(d).format(f).replaceFirstChar { it.uppercase() }, Modifier.weight(1f))
                    Text(fmtTime(secs[d - 1]), color = accent)
                }
                HorizontalDivider(color = fg.copy(alpha = 0.1f))
            }
        }
        Spacer(Modifier.height(48.dp))
    }
}
