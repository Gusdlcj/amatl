package com.gusdlcj.amatl

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ScanScreen3(onBack: () -> Unit, onAdd: (List<Found>) -> Unit) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val onAcc = if (accent.luminance() > 0.4f) Color(0xFF1E1A10) else Color.White
    val shape = RoundedCornerShape(6.dp)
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
        EditorialHeader("Importar libros", onBack)
        val list = found
        when {
            !granted -> Column(Modifier.padding(20.dp)) {
                Text("Para encontrar tus libros, Amatl necesita ver los archivos del teléfono. Solo busca EPUB, PDF y CBZ, y nada sale de tu dispositivo.")
                Spacer(Modifier.height(16.dp))
                Button(onClick = { askStorage(ctx) }, shape = shape) { Text("Dar permiso") }
            }
            list == null -> Column(
                Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 2.dp)
                Spacer(Modifier.height(16.dp))
                Text("Buscando libros...", color = fg.copy(alpha = 0.65f))
            }
            list.isEmpty() -> Text("No se encontraron libros nuevos.", Modifier.padding(20.dp), color = fg.copy(alpha = 0.65f))
            else -> {
                val shown = list.filter {
                    (fi == 0 || it.name.substringAfterLast('.').lowercase() == fmts[fi]) && it.name.contains(q, true)
                }
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp)
                        .border(1.dp, fg.copy(alpha = 0.3f), shape).padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Search, null, Modifier.size(20.dp), tint = fg.copy(alpha = 0.6f))
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f)) {
                        if (q.isEmpty()) Text("Buscar por nombre", color = fg.copy(alpha = 0.5f), fontSize = 16.sp)
                        BasicTextField(
                            value = q, onValueChange = { q = it }, singleLine = true,
                            textStyle = TextStyle(color = fg, fontSize = 16.sp), cursorBrush = SolidColor(accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
                    FilterRow(listOf("Todos", "EPUB", "PDF", "CBZ"), fi) { fi = it }
                }
                Text(shown.size.toString() + (if (shown.size == 1) " resultado" else " resultados"),
                    Modifier.padding(start = 20.dp, top = 12.dp, bottom = 4.dp),
                    style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.6f))
                HorizontalDivider(color = fg.copy(alpha = 0.14f))
                LazyColumn(Modifier.weight(1f)) {
                    items(shown, key = { it.path }) { f ->
                        val on = f.path in selected
                        Column {
                            Row(
                                Modifier.fillMaxWidth()
                                    .clickable { selected = if (on) selected - f.path else selected + f.path }
                                    .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(f.name.substringAfterLast('.').uppercase(), Modifier.width(48.dp),
                                    color = accent, fontSize = 11.sp, letterSpacing = 1.sp, fontWeight = FontWeight.SemiBold)
                                Column(Modifier.weight(1f)) {
                                    Text(cleanTitle(f.name.substringBeforeLast('.')), maxLines = 2,
                                        overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
                                    Text((File(f.path).parentFile?.name ?: "") + " · " + "%.1f MB".format(f.size / 1048576.0),
                                        style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f))
                                }
                                Checkbox(
                                    checked = on, onCheckedChange = null,
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = accent, checkmarkColor = onAcc, uncheckedColor = fg.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                            HorizontalDivider(color = fg.copy(alpha = 0.1f))
                        }
                    }
                }
                if (selected.isNotEmpty()) {
                    Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
                        HorizontalDivider(color = fg.copy(alpha = 0.2f))
                        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = {
                                val all = shown.map { it.path }.toSet()
                                selected = if (selected.containsAll(all)) selected - all else selected + all
                            }) { Text("Todos") }
                            Text(selected.size.toString() + (if (selected.size == 1) " seleccionado" else " seleccionados"),
                                Modifier.weight(1f), color = fg.copy(alpha = 0.7f), style = MaterialTheme.typography.bodyMedium)
                            Button(
                                onClick = { adding = true; onAdd(list.filter { it.path in selected }) },
                                enabled = !adding, shape = shape
                            ) { Text(if (adding) "Agregando..." else "Agregar") }
                        }
                    }
                }
            }
        }
    }
}
