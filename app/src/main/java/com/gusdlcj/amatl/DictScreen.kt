package com.gusdlcj.amatl

import androidx.compose.foundation.border
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DictScreen(onBack: () -> Unit) {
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
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(6.dp))
                .border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Wikcionario", style = MaterialTheme.typography.titleMedium)
                Text("Si no hay resultado sin conexión, busca en es.wiktionary.org.",
                    style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.7f))
            }
            Switch(checked = online, onCheckedChange = { online = it; Dict.setOnline(ctx, it) })
        }
        EdSection("Sin conexión")
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(6.dp))
                .border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(20.dp)
        ) {
            Text("Importa un diccionario en formato StarDict. Elige juntos sus archivos .ifo, .idx y .dict o .dict.dz.",
                color = fg.copy(alpha = 0.8f))
            Spacer(Modifier.height(12.dp))
            Button(onClick = { pick.launch(arrayOf("*/*")) }, enabled = !busy) { Text("Importar diccionario") }
            if (msg.isNotEmpty()) Text(msg, Modifier.padding(top = 10.dp), color = MaterialTheme.colorScheme.primary)
        }
        DictSources()
        if (dicts.isNotEmpty()) {
            EdSection("Importados")
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(6.dp))
                    .border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
            ) {
                dicts.forEachIndexed { i, d ->
                    if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = fg.copy(alpha = 0.08f))
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(d.name, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                        IconButton(onClick = { Dict.remove(d); ver += 1 }) { Icon(Icons.Outlined.DeleteOutline, "Borrar") }
                    }
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}
