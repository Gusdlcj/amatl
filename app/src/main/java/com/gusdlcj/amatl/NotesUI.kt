package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesScreen(books: List<Book>, onOpen: (Book, Note) -> Unit) {
    val ctx = LocalContext.current
    var list by remember { mutableStateOf(Notes.load(ctx).sortedByDescending { it.time }) }
    var del by remember { mutableStateOf<Note?>(null) }
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val fmt = remember { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }
    Column(Modifier.fillMaxSize()) {
        Text("Notas", Modifier.padding(start = 24.dp, top = 24.dp, bottom = 12.dp),
            style = MaterialTheme.typography.headlineMedium, color = accent)
        if (list.isEmpty()) {
            Text("Aún no tienes subrayados. Mantén pulsado un texto mientras lees un EPUB y elige un color o agrega una nota.",
                Modifier.padding(horizontal = 24.dp), color = fg.copy(alpha = 0.7f))
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(list, key = { it.id }) { n ->
                    val b = books.firstOrNull { it.id == n.bookId }
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                            .background(fg.copy(alpha = 0.07f))
                            .clickable(enabled = b != null) { if (b != null) onOpen(b, n) }
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(n.title + " · Cap. " + (n.ch + 1), Modifier.weight(1f),
                                color = accent, style = MaterialTheme.typography.labelLarge,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            IconButton(onClick = { del = n }, Modifier.size(32.dp)) {
                                Icon(Icons.Outlined.DeleteOutline, "Borrar", Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.height(IntrinsicSize.Min)) {
                            Box(Modifier.width(4.dp).fillMaxHeight().clip(RoundedCornerShape(2.dp))
                                .background(hlColor(n.color)))
                            Spacer(Modifier.width(10.dp))
                            Text(n.text, maxLines = 6, overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyMedium)
                        }
                        if (n.note.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(n.note, style = MaterialTheme.typography.bodyLarge)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(fmt.format(Date(n.time)), style = MaterialTheme.typography.labelSmall,
                            color = fg.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
    del?.let { n ->
        AlertDialog(
            onDismissRequest = { del = null },
            title = { Text("Borrar nota") },
            text = { Text("Se quitará este subrayado del libro.") },
            confirmButton = {
                TextButton(onClick = {
                    list = list.filter { it.id != n.id }
                    Notes.save(ctx, list)
                    del = null
                }) { Text("Borrar") }
            },
            dismissButton = { TextButton(onClick = { del = null }) { Text("Cancelar") } }
        )
    }
}
