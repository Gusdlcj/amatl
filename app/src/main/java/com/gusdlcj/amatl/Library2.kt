package com.gusdlcj.amatl

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun BookCover(b: Book, mod: Modifier) {
    val ctx = LocalContext.current
    val a = MaterialTheme.colorScheme.primary
    val bmp = remember(b.id) {
        if (b.hasCover) BitmapFactory.decodeFile(Library.coverFile(ctx, b).path)?.asImageBitmap() else null
    }
    Box(mod.clip(RoundedCornerShape(10.dp)).background(a.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
        if (bmp != null) Image(bmp, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Icon(Icons.Outlined.MenuBook, null, tint = a)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen2(books: List<Book>, onScan: () -> Unit, onOpen: (Book) -> Unit, onDelete: (Book) -> Unit) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val onAcc = if (accent.luminance() > 0.4f) Color(0xFF1E1A10) else Color.White
    var q by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(0) }
    var sort by remember { mutableStateOf(0) }
    var grid by remember { mutableStateOf(true) }
    var toDelete by remember { mutableStateOf<Book?>(null) }
    fun prog(b: Book): Float = sp.getFloat("prog_" + b.id, 0f)
    val shown = books.filter { it.title.contains(q, true) || it.author.contains(q, true) }.filter {
        when (filter) {
            1 -> prog(it) in 0.001f..0.95f
            2 -> prog(it) > 0.95f
            else -> true
        }
    }
    val sorted = if (sort == 0) shown.reversed() else shown.sortedBy { it.title.lowercase() }
    val cont = books.filter { prog(it) in 0.001f..0.95f }.maxByOrNull { sp.getLong("last_" + it.id, 0L) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Row(Modifier.fillMaxWidth().padding(top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("amatl", Modifier.weight(1f).padding(start = 4.dp),
                        style = MaterialTheme.typography.headlineMedium, color = accent)
                    Box(
                        Modifier.size(60.dp).clip(RoundedCornerShape(22.dp)).background(accent).clickable(onClick = onScan),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Outlined.Add, "Agregar libros", Modifier.size(30.dp), tint = onAcc) }
                }
                Spacer(Modifier.height(16.dp))
                Text("Tu biblioteca", Modifier.padding(start = 4.dp),
                    style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                Text((if (books.size == 1) "1 libro" else books.size.toString() + " libros") + " · un mundo de posibilidades",
                    Modifier.padding(start = 4.dp), color = fg.copy(alpha = 0.7f))
                Spacer(Modifier.height(16.dp))
                TextField(
                    value = q, onValueChange = { q = it }, singleLine = true,
                    placeholder = { Text("Buscar libros o autores") },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    shape = RoundedCornerShape(28.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = fg.copy(alpha = 0.07f),
                        unfocusedContainerColor = fg.copy(alpha = 0.07f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("Todos los libros", "En lectura", "Terminados").forEachIndexed { i, t ->
                        val on = i == filter
                        Box(
                            Modifier.clip(RoundedCornerShape(24.dp))
                                .background(if (on) accent.copy(alpha = 0.2f) else Color.Transparent)
                                .border(1.5.dp, if (on) accent else fg.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                                .clickable { filter = i }.padding(horizontal = 20.dp, vertical = 12.dp)
                        ) { Text(t, color = if (on) accent else fg) }
                    }
                }
                if (cont != null && filter == 0 && q.isEmpty()) {
                    Spacer(Modifier.height(18.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(accent.copy(alpha = 0.14f))
                            .clickable { onOpen(cont) }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BookCover(cont, Modifier.width(76.dp).height(112.dp))
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text("SEGUIR LEYENDO", style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.6f))
                            Text(cont.title, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(8.dp))
                            Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(fg.copy(alpha = 0.12f))) {
                                Box(Modifier.fillMaxWidth(prog(cont).coerceIn(0f, 1f)).fillMaxHeight().background(accent))
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Continúa donde lo dejaste", Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.8f))
                                Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = accent)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("EN TU ESTANTERÍA", Modifier.weight(1f).padding(start = 4.dp),
                        style = MaterialTheme.typography.labelLarge, color = fg.copy(alpha = 0.6f))
                    Row(
                        Modifier.clip(RoundedCornerShape(16.dp)).clickable { sort = 1 - sort }.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Sort, null, Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (sort == 0) "Añadidos recientemente" else "Por título", style = MaterialTheme.typography.labelLarge)
                    }
                    IconButton(onClick = { grid = !grid }) {
                        Icon(if (grid) Icons.Outlined.ViewList else Icons.Outlined.GridView, "Cambiar vista")
                    }
                }
                if (sorted.isEmpty()) {
                    Text(
                        if (books.isEmpty()) "Aún no tienes libros. Toca el + para buscarlos en tu teléfono."
                        else "No hay libros en esta vista.",
                        Modifier.padding(top = 12.dp, start = 4.dp), color = fg.copy(alpha = 0.7f)
                    )
                }
            }
        }
        if (grid) {
            items(sorted, key = { it.id }) { b -> BookCard(b, { onOpen(b) }) { toDelete = b } }
        } else {
            items(sorted, key = { it.id }, span = { GridItemSpan(maxLineSpan) }) { b ->
                val p = prog(b)
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(fg.copy(alpha = 0.06f))
                        .combinedClickable(onClick = { onOpen(b) }, onLongClick = { toDelete = b }).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BookCover(b, Modifier.width(56.dp).height(82.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(b.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
                        if (b.author.isNotBlank()) Text(b.author, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.7f))
                        if (p > 0.001f) {
                            Spacer(Modifier.height(8.dp))
                            Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(fg.copy(alpha = 0.12f))) {
                                Box(Modifier.fillMaxWidth(p.coerceIn(0f, 1f)).fillMaxHeight().background(accent))
                            }
                        }
                    }
                }
            }
        }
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
