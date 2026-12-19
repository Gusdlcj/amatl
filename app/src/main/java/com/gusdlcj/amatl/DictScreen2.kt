package com.gusdlcj.amatl

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun DictCatalogSection(ver: Int, onChanged: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    var items by remember { mutableStateOf<List<DictItem>?>(null) }
    var err by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(setOf<String>()) }
    var msg by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        try { items = withContext(Dispatchers.IO) { DictNet.catalog() } }
        catch (e: Exception) { items = emptyList(); err = "No se pudo cargar la lista. Revisa tu internet o usa la importación manual." }
    }
    EdSection("Descargar desde Amatl")
    HorizontalDivider(color = fg.copy(alpha = 0.14f))
    val l = items
    if (l == null) SkeletonList(3)
    else if (l.isEmpty()) Text(if (err.isNotEmpty()) err else "No hay diccionarios disponibles.", Modifier.padding(20.dp), color = fg.copy(alpha = 0.65f))
    else l.forEach { d ->
        val done = remember(ver, busy) { File(Dict.root(ctx), d.name).exists() }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(d.title, style = MaterialTheme.typography.titleSmall)
                if (d.size > 0L) Text("%.1f MB".format(d.size / 1048576.0), style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f))
            }
            if (done) Icon(Icons.Outlined.Check, "Instalado", tint = accent)
            else if (d.name in busy) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = accent)
            else IconButton(onClick = {
                busy = busy + d.name
                scope.launch {
                    msg = withContext(Dispatchers.IO) { DictNet.install(ctx, d) }
                    busy = busy - d.name
                    onChanged()
                }
            }) { Icon(Icons.Outlined.Download, "Descargar", tint = fg) }
        }
        HorizontalDivider(color = fg.copy(alpha = 0.1f))
    }
    if (msg.isNotEmpty()) Text(msg, Modifier.padding(horizontal = 20.dp, vertical = 10.dp), color = accent)
}

@Composable
fun DictScreen2(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val fg = MaterialTheme.colorScheme.onSurface
    var ver by remember { mutableStateOf(0) }
    var online by remember { mutableStateOf(Dict.online(ctx)) }
    var msg by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val dicts = remember(ver) { Dict.list(ctx) }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { us ->
        if (us.isNotEmpty()) {
            busy = true
            msg = "Importando..."
            scope.launch {
                msg = withContext(Dispatchers.IO) { Dict.import(ctx, us) }
                busy = false
                ver += 1
            }
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        EditorialHeader("Diccionario", onBack)
        EdSection("En línea")
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Wikcionario", style = MaterialTheme.typography.titleMedium)
                Text("Si no hay resultado sin conexión, busca en es.wiktionary.org.",
                    style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
            }
            Switch(checked = online, onCheckedChange = { online = it; Dict.setOnline(ctx, it) })
        }
        DictCatalogSection(ver) { ver += 1 }
        if (dicts.isNotEmpty()) {
            EdSection("Instalados")
            HorizontalDivider(color = fg.copy(alpha = 0.14f))
            dicts.forEach { d ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(d.name, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    IconButton(onClick = { Dict.remove(d); ver += 1 }) { Icon(Icons.Outlined.DeleteOutline, "Borrar") }
                }
                HorizontalDivider(color = fg.copy(alpha = 0.1f))
            }
        }
        DictUrlSection { ver += 1 }
        EdSection("Importar manualmente")
        Text("Si ya tienes un diccionario StarDict, elige juntos sus archivos .ifo, .idx y .dict o .dict.dz.",
            Modifier.padding(horizontal = 20.dp), color = fg.copy(alpha = 0.75f))
        OutlinedButton(onClick = { pick.launch(arrayOf("*/*")) }, enabled = !busy, shape = RoundedCornerShape(6.dp),
            modifier = Modifier.padding(20.dp)) { Text("Importar archivos") }
        if (msg.isNotEmpty()) Text(msg, Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(48.dp))
    }
}
