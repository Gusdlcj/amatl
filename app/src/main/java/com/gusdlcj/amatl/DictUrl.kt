package com.gusdlcj.amatl

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DictUrlSection(onChanged: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val fg = MaterialTheme.colorScheme.onSurface
    var url by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("") }
    val okUrl = url.startsWith("https://") && (url.endsWith(".tar.xz") || url.endsWith(".tar.gz") || url.endsWith(".tgz"))
    EdSection("Descargar desde un enlace")
    Text("Pega el enlace directo a un paquete StarDict (.tar.xz o .tar.gz), por ejemplo de un diccionario español-español.",
        Modifier.padding(horizontal = 20.dp), color = fg.copy(alpha = 0.75f))
    OutlinedTextField(
        value = url, onValueChange = { url = it.trim() }, label = { Text("https://...") },
        singleLine = true, shape = RoundedCornerShape(6.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)
    )
    OutlinedButton(
        onClick = {
            busy = true
            msg = "Descargando..."
            scope.launch {
                val n = url.substringAfterLast('/').substringBefore('.').replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "dict" }
                msg = withContext(Dispatchers.IO) { DictNet.install(ctx, DictItem(n, n, url, 0L)) }
                busy = false
                onChanged()
            }
        },
        enabled = okUrl && !busy, shape = RoundedCornerShape(6.dp), modifier = Modifier.padding(horizontal = 20.dp)
    ) { Text("Descargar e instalar") }
    if (msg.isNotEmpty()) Text(msg, Modifier.padding(20.dp), color = MaterialTheme.colorScheme.primary)
}
