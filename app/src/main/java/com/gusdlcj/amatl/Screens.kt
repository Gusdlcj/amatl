package com.gusdlcj.amatl

import android.graphics.BitmapFactory
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun LibraryScreen(books: List<Book>, onScan: () -> Unit, onOpen: (Book) -> Unit, onDelete: (Book) -> Unit) {
    var toDelete by remember { mutableStateOf<Book?>(null) }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(24.dp))
            Text("amatl", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(16.dp))
            Text("Mi estante", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
            if (books.isEmpty()) {
                Text("Aún no tienes libros. Toca la lupa para buscarlos en tu teléfono.")
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(books, key = { it.id }) { b -> BookCard(b, { onOpen(b) }) { toDelete = b } }
                }
            }
        }
        FloatingActionButton(
            onClick = onScan,
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ) { Icon(Icons.Outlined.Search, "Buscar libros") }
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BookCard(book: Book, onOpen: () -> Unit, onLong: () -> Unit) {
    val ctx = LocalContext.current
    val cover = remember(book.id) {
        if (book.hasCover) BitmapFactory.decodeFile(Library.coverFile(ctx, book).path)?.asImageBitmap() else null
    }
    Column(Modifier.combinedClickable(onClick = onOpen, onLongClick = onLong)) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(0.68f)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            if (cover != null) {
                Image(cover, book.title, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.MenuBook, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text(book.format.uppercase(), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(book.title, maxLines = 2, overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleSmall)
        if (book.author.isNotBlank()) {
            Text(book.author, maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        }
    }
}

@Composable
fun ProfileScreen(bookCount: Int, onSettings: () -> Unit) {
    Column(Modifier.padding(24.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Perfil", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            IconButton(onClick = onSettings) { Icon(Icons.Outlined.Settings, "Ajustes") }
        }
        Spacer(Modifier.height(24.dp))
        Text("Usuario", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))
        Text(bookCount.toString(), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text("Libros en tu biblioteca")
    }
}

@Composable
fun ScanScreen(onBack: () -> Unit, onAdd: (List<Found>) -> Unit) {
    val ctx = LocalContext.current
    var granted by remember { mutableStateOf(hasStorage(ctx)) }
    var found by remember { mutableStateOf<List<Found>?>(null) }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var adding by remember { mutableStateOf(false) }

    LaunchedEffect(granted) {
        if (!granted) {
            while (!hasStorage(ctx)) delay(700)
            granted = true
        } else {
            found = withContext(Dispatchers.IO) { Library.scan(ctx) }
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopBar("Buscar en el teléfono", onBack)
        val list = found
        when {
            !granted -> Column(Modifier.padding(24.dp)) {
                Text("Para encontrar tus libros, Amatl necesita ver los archivos del teléfono. Solo busca EPUB, PDF y CBZ, y nada sale de tu dispositivo.")
                Spacer(Modifier.height(16.dp))
                Button(onClick = { askStorage(ctx) }) { Text("Dar permiso") }
            }
            list == null -> Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Spacer(Modifier.height(16.dp))
                Text("Buscando libros...")
            }
            list.isEmpty() -> Text("No se encontraron libros nuevos.", Modifier.padding(24.dp))
            else -> {
                LazyColumn(Modifier.weight(1f)) {
                    items(list, key = { it.path }) { f ->
                        Row(
                            Modifier.fillMaxWidth()
                                .clickable {
                                    selected = if (f.path in selected) selected - f.path else selected + f.path
                                }
                                .padding(horizontal = 24.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = f.path in selected, onCheckedChange = null)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(f.name, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("%.1f MB".format(f.size / 1048576.0),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        selected = if (selected.size == list.size) emptySet() else list.map { it.path }.toSet()
                    }) { Text("Todos") }
                    Button(
                        onClick = { adding = true; onAdd(list.filter { it.path in selected }) },
                        enabled = selected.isNotEmpty() && !adding,
                        modifier = Modifier.weight(1f)
                    ) { Text(if (adding) "Agregando..." else "Agregar (" + selected.size + ")") }
                }
            }
        }
    }
}
