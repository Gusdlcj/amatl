package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MedalCard(r: MedalRes, fmt: SimpleDateFormat, modifier: Modifier, onClick: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    Column(
        modifier.clip(RoundedCornerShape(28.dp)).background(fg.copy(alpha = 0.07f))
            .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MedalArt(r.def, 84.dp, !r.ok)
        Spacer(Modifier.height(12.dp))
        Text(r.def.title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
            color = if (r.ok) fg else fg.copy(alpha = 0.6f))
        Text(if (r.ok) fmt.format(Date(r.date)) else "Por conseguir",
            style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.5f))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedalSheet(r: MedalRes, fmt: SimpleDateFormat, onClose: () -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val fg = MaterialTheme.colorScheme.onSurface
    var rot by remember { mutableStateOf(0f) }
    ModalBottomSheet(
        onDismissRequest = onClose, sheetState = state,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).navigationBarsPadding().padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Box(Modifier.pointerInput(Unit) { detectHorizontalDragGestures { _, d -> rot += d * 0.5f } }) {
                MedalArt(r.def, 220.dp, !r.ok, rot)
            }
            Spacer(Modifier.height(20.dp))
            Text("Arrastra la medalla para girarla", style = MaterialTheme.typography.bodySmall,
                color = fg.copy(alpha = 0.5f))
            Spacer(Modifier.height(24.dp))
            Text(r.def.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(r.def.desc, textAlign = TextAlign.Center, color = fg.copy(alpha = 0.8f))
            Spacer(Modifier.height(20.dp))
            Text(if (r.ok) "Conseguida el " + fmt.format(Date(r.date)) else "Aún por conseguir",
                style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.5f))
        }
    }
}

@Composable
fun MedalsScreen(books: List<Book>, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val list = remember { loadMedals(ctx, books) }
    val done = list.filter { it.ok }
    val todo = list.filter { !it.ok }
    val pct = if (list.isEmpty()) 0 else done.size * 100 / list.size
    var sel by remember { mutableStateOf<MedalRes?>(null) }
    val fmt = remember { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            Box(
                Modifier.size(52.dp).clip(CircleShape).background(fg.copy(alpha = 0.08f)).clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver") }
            Spacer(Modifier.height(28.dp))
            Text("PERFIL", style = MaterialTheme.typography.labelLarge, color = fg.copy(alpha = 0.5f))
            Text("Medallas", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                .background(fg.copy(alpha = 0.05f)).padding(16.dp)
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).size(width = 44.dp, height = 5.dp)
                .clip(RoundedCornerShape(3.dp)).background(fg.copy(alpha = 0.3f)))
            Spacer(Modifier.height(16.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(fg.copy(alpha = 0.07f)).padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(64.dp).clip(CircleShape).background(fg.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center) { Icon(Icons.Outlined.EmojiEvents, null, Modifier.size(30.dp)) }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(done.size.toString(), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                            Text(" / " + list.size, style = MaterialTheme.typography.titleMedium, color = fg.copy(alpha = 0.5f))
                        }
                        Text("CONSEGUIDAS", style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.5f))
                    }
                    Text("$pct %", style = MaterialTheme.typography.titleMedium, color = accent)
                }
                Spacer(Modifier.height(16.dp))
                Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(fg.copy(alpha = 0.12f))) {
                    Box(Modifier.fillMaxWidth(pct / 100f).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(accent))
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("CONSEGUIDAS  " + done.size, Modifier.padding(start = 8.dp, bottom = 12.dp),
                style = MaterialTheme.typography.labelLarge, color = fg.copy(alpha = 0.5f))
            done.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { r -> MedalCard(r, fmt, Modifier.weight(1f)) { sel = r } }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            if (todo.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("POR CONSEGUIR  " + todo.size, Modifier.padding(start = 8.dp, bottom = 12.dp),
                    style = MaterialTheme.typography.labelLarge, color = fg.copy(alpha = 0.5f))
                todo.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { r -> MedalCard(r, fmt, Modifier.weight(1f)) { sel = r } }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    sel?.let { MedalSheet(it, fmt) { sel = null } }
}
