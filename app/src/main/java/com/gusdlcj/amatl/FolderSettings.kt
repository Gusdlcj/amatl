package com.gusdlcj.amatl

import androidx.compose.foundation.border
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

object ScanCfg {
    var ignored: Set<String> = emptySet()
    var minBytes: Long = 2048L
    var formats: Set<String> = setOf("epub", "pdf", "cbz")

    fun load(c: Context) {
        val p = c.getSharedPreferences("amatl", Context.MODE_PRIVATE)
        ignored = (p.getString("s_ignored", "") ?: "").split("\n").map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
        minBytes = p.getLong("s_min", 2048L)
        formats = (p.getString("s_formats", "epub,pdf,cbz") ?: "epub,pdf,cbz").split(",").filter { it.isNotEmpty() }.toSet()
    }
}

@Composable
fun FolderSettings(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    val mins = listOf(2048L, 102400L, 512000L, 1048576L)
    var ign by remember { mutableStateOf((sp.getString("s_ignored", "") ?: "").split("\n").filter { it.isNotBlank() }) }
    var fm by remember { mutableStateOf((sp.getString("s_formats", "epub,pdf,cbz") ?: "epub,pdf,cbz").split(",").filter { it.isNotEmpty() }) }
    var mi by remember { mutableStateOf(mins.indexOf(sp.getLong("s_min", 2048L)).coerceAtLeast(0)) }
    var nuevo by remember { mutableStateOf("") }
    fun saveIgn(l: List<String>) { ign = l; sp.edit().putString("s_ignored", l.joinToString("\n")).apply() }
    fun toggle(k: String, on: Boolean) {
        val l = if (on) (fm + k).distinct() else fm.filter { it != k }
        if (l.isNotEmpty()) { fm = l; sp.edit().putString("s_formats", l.joinToString(",")).apply() }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        EditorialHeader("Carpetas y filtros", onBack)
        EdSection("Formatos a buscar")
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(6.dp))
            .border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(horizontal = 20.dp, vertical = 8.dp)) {
            listOf("epub" to "EPUB", "pdf" to "PDF", "cbz" to "CBZ (cómics)").forEach { (k, l) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(l, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    Switch(checked = k in fm, onCheckedChange = { toggle(k, it) })
                }
            }
        }
        EdSection("Tamaño mínimo")
        PillTabs(listOf("2 KB", "100 KB", "500 KB", "1 MB"), mi) {
            mi = it
            sp.edit().putLong("s_min", mins[it]).apply()
        }
        Text("Los archivos más pequeños se ignoran al buscar.", Modifier.padding(horizontal = 28.dp),
            style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f))
        EdSection("Carpetas ignoradas")
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(6.dp))
            .border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(16.dp)) {
            Text("Escribe el nombre de la carpeta, por ejemplo WhatsApp. Se ignora en cualquier lugar donde aparezca.",
                style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.7f))
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = nuevo, onValueChange = { nuevo = it }, singleLine = true,
                    label = { Text("Nombre de carpeta") }, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                Button(onClick = {
                    val n = nuevo.trim()
                    if (n.isNotEmpty() && n.lowercase() !in ign.map { it.lowercase() }) saveIgn(ign + n)
                    nuevo = ""
                }) { Text("Agregar") }
            }
            ign.forEach { n ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(n, Modifier.weight(1f))
                    IconButton(onClick = { saveIgn(ign.filter { it != n }) }) { Icon(Icons.Outlined.DeleteOutline, "Quitar") }
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}
