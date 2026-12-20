package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MedalsScreen2(books: List<Book>, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val list = remember { loadMedals(ctx, books) }
    val done = list.count { it.ok }
    var sel by remember { mutableStateOf<MedalRes?>(null) }
    val fmt = remember { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }
    val ordered = list.filter { it.ok }.sortedByDescending { it.date } + list.filter { !it.ok }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        EditorialHeader("Medallas", onBack)
        Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
            Text(done.toString() + " de " + list.size + " conseguidas", fontFamily = Literata, fontSize = 22.sp, color = fg)
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(3.dp).background(fg.copy(alpha = 0.15f))) {
                Box(Modifier.fillMaxWidth(if (list.isEmpty()) 0f else done.toFloat() / list.size).fillMaxHeight().background(accent))
            }
        }
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
        ordered.forEach { r ->
            Row(
                Modifier.fillMaxWidth().clickable { sel = r }.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MedalArt(r.def, 52.dp, !r.ok)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(r.def.title, style = MaterialTheme.typography.titleSmall, color = if (r.ok) fg else fg.copy(alpha = 0.6f))
                    Text(r.def.desc, style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f))
                }
                Text(if (r.ok) fmt.format(Date(r.date)) else "Por conseguir",
                    style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.55f))
            }
            HorizontalDivider(color = fg.copy(alpha = 0.1f))
        }
        Spacer(Modifier.height(48.dp))
    }
    sel?.let { MedalSheet(it, fmt) { sel = null } }
}
