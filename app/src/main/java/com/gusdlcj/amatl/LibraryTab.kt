package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LibraryTab(books: List<Book>, onScan: () -> Unit, onOpen: (Book) -> Unit, onDelete: (Book) -> Unit) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    var q by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(0) }
    var byTitle by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Book?>(null) }
    fun prog(b: Book): Float = sp.getFloat("prog_" + b.id, 0f)
    val list = books.filter { it.title.contains(q, true) || it.author.contains(q, true) }.filter {
        when (filter) {
            1 -> prog(it) in 0.001f..0.95f
            2 -> prog(it) > 0.95f
            3 -> prog(it) <= 0.001f
            else -> true
        }
    }
    val sorted = if (byTitle) list.sortedBy { it.title.lowercase() } else list.reversed()
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(36.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Row(Modifier.padding(top = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Biblioteca", fontFamily = Literata, fontSize = 34.sp, color = fg)
                        Text(books.size.toString() + (if (books.size == 1) " libro" else " libros"),
                            Modifier.padding(top = 4.dp), color = fg.copy(alpha = 0.65f))
                    }
                    IconButton(onClick = onScan) { Icon(Icons.Outlined.Add, "Importar libros", tint = fg) }
                }
                Box(Modifier.fillMaxWidth().padding(top = 20.dp)) {
                    if (q.isEmpty()) Text("Buscar libros o autores", color = fg.copy(alpha = 0.5f), fontSize = 18.sp)
                    BasicTextField(
                        value = q, onValueChange = { q = it }, singleLine = true,
                        textStyle = TextStyle(color = fg, fontSize = 18.sp), cursorBrush = SolidColor(accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                HorizontalDivider(Modifier.padding(top = 8.dp, bottom = 18.dp), color = fg.copy(alpha = 0.3f))
                FilterRow(listOf("Todos", "En lectura", "Terminados", "Pendientes"), filter) { filter = it }
                Text(
                    if (byTitle) "Orden: por título" else "Orden: más recientes",
                    Modifier.padding(top = 16.dp, bottom = 4.dp).clickable(
                        interactionSource = remember { MutableInteractionSource() }, indication = null
                    ) { byTitle = !byTitle },
                    style = MaterialTheme.typography.labelLarge, color = accent
                )
                if (sorted.isEmpty()) {
                    Text(if (books.isEmpty()) "Aún no tienes libros. Toca + para importarlos." else "No hay libros en esta vista.",
                        Modifier.padding(top = 16.dp), color = fg.copy(alpha = 0.65f))
                }
            }
        }
        itemsIndexed(sorted, key = { _, b -> b.id }) { i, b -> BookItem(b, i, { onOpen(b) }) { toDelete = b } }
    }
    toDelete?.let { b ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Quitar libro") },
            text = { Text(b.title) },
            confirmButton = { TextButton(onClick = { onDelete(b); toDelete = null }) { Text("Quitar") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancelar") } }
        )
    }
}
