package com.gusdlcj.amatl

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NoteCard(n: Note, enabled: Boolean, onOpen: () -> Unit, onDel: () -> Unit) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val fmt = remember { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }
    val crop = remember(n.id) {
        if (n.page >= 0) BitmapFactory.decodeFile(File(File(ctx.filesDir, "hl"), n.id + ".jpg").path)?.asImageBitmap()
        else null
    }
    val where = if (n.page >= 0) "Pág. " + (n.page + 1) else "Cap. " + (n.ch + 1)
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(fg.copy(alpha = 0.07f))
            .clickable(enabled = enabled) { onOpen() }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(n.title + " · " + where, Modifier.weight(1f),
                color = accent, style = MaterialTheme.typography.labelLarge,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            IconButton(onClick = onDel, Modifier.size(32.dp)) {
                Icon(Icons.Outlined.DeleteOutline, "Borrar", Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(4.dp).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(hlColor(n.color)))
            Spacer(Modifier.width(10.dp))
            if (n.page >= 0) {
                if (crop != null) {
                    Image(crop, null, Modifier.fillMaxWidth().heightIn(max = 200.dp).clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Fit, alignment = Alignment.CenterStart)
                } else {
                    Text("Zona subrayada", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                Text(n.text, maxLines = 6, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (n.note.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(n.note, style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(Modifier.height(8.dp))
        Text(fmt.format(Date(n.time)), style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.6f))
    }
}

@Composable
fun NotesScreen2(books: List<Book>, onOpen: (Book, Note) -> Unit) {
    val ctx = LocalContext.current
    var list by remember { mutableStateOf(Notes.load(ctx).sortedByDescending { it.time }) }
    var del by remember { mutableStateOf<Note?>(null) }
    var tab by remember { mutableStateOf(0) }
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val shown = if (tab == 2) list.filter { it.note.isNotBlank() } else list
    Column(Modifier.fillMaxSize()) {
        Text("Notas", Modifier.padding(start = 24.dp, top = 24.dp, bottom = 12.dp),
            style = MaterialTheme.typography.headlineMedium, color = accent)
        TabRow(selectedTabIndex = tab, containerColor = Color.Transparent, contentColor = accent) {
            listOf("Todas", "Por libro", "Con nota").forEachIndexed { i, t ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) })
            }
        }
        if (shown.isEmpty()) {
            Text(
                if (tab == 2) "Aún no tienes subrayados con nota."
                else "Aún no tienes subrayados. En un EPUB mantén pulsado un texto; en un PDF usa el lápiz de la barra superior.",
                Modifier.padding(24.dp), color = fg.copy(alpha = 0.7f)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (tab == 1) {
                    shown.groupBy { it.bookId }.forEach { (id, ns) ->
                        val title = books.firstOrNull { it.id == id }?.title ?: ns.first().title
                        item(key = "h" + id) {
                            Text(title + " (" + ns.size + ")", Modifier.padding(start = 8.dp, top = 8.dp),
                                style = MaterialTheme.typography.titleMedium, color = accent)
                        }
                        items(ns, key = { it.id }) { n ->
                            val b = books.firstOrNull { it.id == n.bookId }
                            NoteCard(n, b != null, { if (b != null) onOpen(b, n) }, { del = n })
                        }
                    }
                } else {
                    items(shown, key = { it.id }) { n ->
                        val b = books.firstOrNull { it.id == n.bookId }
                        NoteCard(n, b != null, { if (b != null) onOpen(b, n) }, { del = n })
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
                    File(File(ctx.filesDir, "hl"), n.id + ".jpg").delete()
                    del = null
                }) { Text("Borrar") }
            },
            dismissButton = { TextButton(onClick = { del = null }) { Text("Cancelar") } }
        )
    }
}
