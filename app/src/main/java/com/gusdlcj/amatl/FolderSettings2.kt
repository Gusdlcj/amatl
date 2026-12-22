package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FolderSettings2(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(6.dp)
    val mins = listOf(2048L, 102400L, 512000L, 1048576L)
    var ign by remember {
        mutableStateOf((sp.getString("s_ignored", "") ?: "").split("\n").map { it.trim() }
            .filter { it.isNotEmpty() }.distinctBy { it.lowercase() })
    }
    var fm by remember { mutableStateOf((sp.getString("s_formats", "epub,pdf,cbz") ?: "epub,pdf,cbz").split(",").filter { it.isNotEmpty() }) }
    var mi by remember { mutableStateOf(mins.indexOf(sp.getLong("s_min", 2048L)).coerceAtLeast(0)) }
    var nuevo by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    fun saveIgn(l: List<String>) { ign = l; sp.edit().putString("s_ignored", l.joinToString("\n")).apply() }
    fun toggle(k: String, on: Boolean) {
        val l = if (on) (fm + k).distinct() else fm.filter { it != k }
        if (l.isNotEmpty()) { fm = l; sp.edit().putString("s_formats", l.joinToString(",")).apply() }
    }
    fun addName(raw: String) {
        val n = raw.trim().take(40)
        when {
            n.isEmpty() -> msg = "Escribe el nombre de una carpeta."
            n.contains('/') || n.contains('\\') -> msg = "Escribe solo el nombre, sin barras."
            ign.any { it.equals(n, true) } -> msg = "«" + n + "» ya está en la lista."
            else -> { saveIgn(ign + n); nuevo = ""; msg = "" }
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        EditorialHeader("Carpetas y filtros", onBack)
        EdSection("Formatos a buscar")
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
        listOf("epub" to "EPUB", "pdf" to "PDF", "cbz" to "CBZ (cómics)").forEach { (k, l) ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(l, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                Switch(checked = k in fm, onCheckedChange = { toggle(k, it) })
            }
            HorizontalDivider(color = fg.copy(alpha = 0.1f))
        }
        EdSection("Tamaño mínimo")
        Box(Modifier.padding(horizontal = 4.dp)) {
            PillTabs(listOf("2 KB", "100 KB", "500 KB", "1 MB"), mi) { mi = it; sp.edit().putLong("s_min", mins[it]).apply() }
        }
        Text("Los archivos más pequeños se ignoran al buscar.", Modifier.padding(horizontal = 20.dp),
            style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f))
        EdSection("Carpetas ignoradas")
        Text("Amatl no buscará libros dentro de carpetas con estos nombres, en cualquier lugar del teléfono. Útil para chats, descargas temporales o carpetas de apps.",
            Modifier.padding(horizontal = 20.dp), style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.75f))
        Text(if (ign.isEmpty()) "Ninguna carpeta ignorada" else ign.size.toString() + (if (ign.size == 1) " carpeta ignorada" else " carpetas ignoradas"),
            Modifier.padding(start = 20.dp, top = 14.dp, bottom = 8.dp), style = MaterialTheme.typography.labelMedium, color = accent)
        FlowRow(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ign.forEach { n ->
                Row(
                    Modifier.clip(shape).border(1.dp, fg.copy(alpha = 0.3f), shape).clickable { saveIgn(ign.filter { it != n }) }
                        .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(n, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Outlined.Close, "Quitar " + n, Modifier.size(16.dp), tint = fg.copy(alpha = 0.7f))
                }
            }
        }
        Row(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = nuevo, onValueChange = { nuevo = it; msg = "" }, singleLine = true, shape = shape,
                label = { Text("Nombre de carpeta") }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(10.dp))
            Button(onClick = { addName(nuevo) }, shape = shape) { Text("Agregar") }
        }
        if (msg.isNotEmpty()) Text(msg, Modifier.padding(horizontal = 20.dp, vertical = 6.dp), color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall)
        val sug = listOf("WhatsApp", "Download", "Telegram").filter { s -> ign.none { it.equals(s, true) } }
        if (sug.isNotEmpty()) {
            Text("SUGERENCIAS", Modifier.padding(start = 20.dp, top = 16.dp, bottom = 8.dp), style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.6f))
            FlowRow(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sug.forEach { s ->
                    Text(s, Modifier.clip(shape).border(1.dp, fg.copy(alpha = 0.2f), shape).clickable { addName(s) }
                        .padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge, color = fg.copy(alpha = 0.8f))
                }
            }
        }
        Spacer(Modifier.height(48.dp))
    }
}
