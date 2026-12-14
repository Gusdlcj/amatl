package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DefineSheet(text: String, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val words = text.trim().split(Regex("\\s+"))
    var q by remember { mutableStateOf(if (words.size <= 3) text.trim() else words[0]) }
    var res by remember { mutableStateOf<List<DefRes>?>(null) }
    var busy by remember { mutableStateOf(false) }
    val nDicts = remember { Dict.list(ctx).size }
    val online = remember { Dict.online(ctx) }

    fun go() {
        if (busy) return
        busy = true
        scope.launch {
            res = withContext(Dispatchers.IO) { Dict.lookup(ctx, q, online) }
            busy = false
        }
    }
    LaunchedEffect(Unit) { go() }

    ModalBottomSheet(onDismissRequest = onClose, sheetState = state, containerColor = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
                .navigationBarsPadding().padding(bottom = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = q, onValueChange = { q = it }, singleLine = true,
                    label = { Text("Palabra") }, modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(10.dp))
                Button(onClick = { go() }, enabled = !busy) { Text("Buscar") }
            }
            Spacer(Modifier.height(16.dp))
            val r = res
            if (busy || r == null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Buscando...")
                }
            } else if (r.isEmpty()) {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(fg.copy(alpha = 0.07f)).padding(18.dp)) {
                    Text("No se encontró esta palabra.", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (nDicts == 0 && !online) "No tienes diccionarios. Importa uno o activa Wikcionario en Preferencias, Diccionario."
                        else "Revisa la ortografía o prueba con otra forma de la palabra.",
                        color = fg.copy(alpha = 0.7f)
                    )
                }
            } else {
                r.forEach {
                    Column(
                        Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(24.dp))
                            .background(fg.copy(alpha = 0.07f)).padding(18.dp)
                    ) {
                        Text(it.src.uppercase(), style = MaterialTheme.typography.labelLarge, color = accent)
                        Spacer(Modifier.height(8.dp))
                        Text(it.text)
                    }
                }
            }
        }
    }
}
