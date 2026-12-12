package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ScanScreen2(onBack: () -> Unit, onAdd: (List<Found>) -> Unit) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val onAcc = if (accent.luminance() > 0.4f) Color(0xFF1E1A10) else Color.White
    var granted by remember { mutableStateOf(hasStorage(ctx)) }
    var found by remember { mutableStateOf<List<Found>?>(null) }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var adding by remember { mutableStateOf(false) }
    var q by remember { mutableStateOf("") }
    var fi by remember { mutableStateOf(0) }
    val fmts = listOf("", "epub", "pdf", "cbz")

    LaunchedEffect(granted) {
        if (!granted) {
            while (!hasStorage(ctx)) delay(700)
            granted = true
        } else {
            found = withContext(Dispatchers.IO) { Library.scan(ctx) }
        }
    }

    Column(Modifier.fillMaxSize()) {
        AccentHeader("Buscar libros", onBack)
        val list = found
        when {
            !granted -> Column(
                Modifier.padding(16.dp).fillMaxWidth().clip(RoundedCornerShape(28.dp))
                    .background(fg.copy(alpha = 0.07f)).padding(20.dp)
            ) {
                Text("Para encontrar tus libros, Amatl necesita ver los archivos del teléfono. Solo busca EPUB, PDF y CBZ, y nada sale de tu dispositivo.")
                Spacer(Modifier.height(16.dp))
                Button(onClick = { askStorage(ctx) }) { Text("Dar permiso") }
            }
            list == null -> Column(
                Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Spacer(Modifier.height(16.dp))
                Text("Buscando libros...")
            }
            list.isEmpty() -> Text("No se encontraron libros nuevos.", Modifier.padding(24.dp))
            else -> {
                val shown = list.filter {
                    (fi == 0 || it.name.substringAfterLast('.').lowercase() == fmts[fi]) && it.name.contains(q, true)
                }
                TextField(
                    value = q, onValueChange = { q = it }, singleLine = true,
                    placeholder = { Text("Buscar por nombre") },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    shape = RoundedCornerShape(28.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = fg.copy(alpha = 0.07f),
                        unfocusedContainerColor = fg.copy(alpha = 0.07f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )
                PillTabs(listOf("Todos", "EPUB", "PDF", "CBZ"), fi) { fi = it }
                Text(shown.size.toString() + " encontrados", Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.6f))
                LazyColumn(
                    Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(shown, key = { it.path }) { f ->
                        val on = f.path in selected
                        val ext = f.name.substringAfterLast('.').uppercase()
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                                .background(if (on) accent.copy(alpha = 0.18f) else fg.copy(alpha = 0.07f))
                                .clickable { selected = if (on) selected - f.path else selected + f.path }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center) {
                                Text(ext, color = accent, style = MaterialTheme.typography.labelMedium)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(cleanTitle(f.name.substringBeforeLast('.')), maxLines = 2,
                                    overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
                                Text((File(f.path).parentFile?.name ?: "") + " · " + "%.1f MB".format(f.size / 1048576.0),
                                    style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f))
                            }
                            Box(
                                Modifier.size(28.dp).clip(CircleShape)
                                    .background(if (on) accent else Color.Transparent)
                                    .border(2.dp, if (on) accent else fg.copy(alpha = 0.35f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) { if (on) Icon(Icons.Outlined.Check, null, Modifier.size(18.dp), tint = onAcc) }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = {
                        val all = shown.map { it.path }.toSet()
                        selected = if (all.isNotEmpty() && selected.containsAll(all)) selected - all else selected + all
                    }) { Text("Todos") }
                    Button(
                        onClick = { adding = true; onAdd(list.filter { it.path in selected }) },
                        enabled = selected.isNotEmpty() && !adding,
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(28.dp)
                    ) { Text(if (adding) "Agregando..." else "Agregar (" + selected.size + ")") }
                }
            }
        }
    }
}
