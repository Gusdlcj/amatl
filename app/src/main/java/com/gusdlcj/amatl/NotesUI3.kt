package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NoteLine2(n: Note, book: Book?, fmt: SimpleDateFormat, onOpen: () -> Unit, onDel: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val meta = (n.title + (if (book != null && book.author.isNotBlank()) " · " + book.author else "")).uppercase()
    val where = if (n.page >= 0) "Página " + (n.page + 1) else "Capítulo " + (n.ch + 1)
    val quote = if (n.text.isBlank()) "Zona subrayada" else n.text.trim().take(240)
    Row(
        Modifier.fillMaxWidth().clickable(enabled = book != null) { onOpen() }.padding(vertical = 18.dp)
            .height(IntrinsicSize.Min)
    ) {
        Box(Modifier.width(3.dp).fillMaxHeight().background(hlColor(n.color)))
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(meta, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
            Text(where, Modifier.padding(top = 6.dp), fontFamily = Literata, fontSize = 22.sp, color = fg)
            Text("«" + quote + "»", Modifier.padding(top = 8.dp), fontFamily = Literata, fontSize = 16.sp,
                lineHeight = 24.sp, maxLines = 6, overflow = TextOverflow.Ellipsis, color = fg)
            if (n.note.isNotBlank()) {
                Text(n.note, Modifier.padding(top = 10.dp), fontStyle = FontStyle.Italic, color = fg.copy(alpha = 0.85f))
            }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(fmt.format(Date(n.time)).uppercase(), Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = fg.copy(alpha = 0.55f))
                IconButton(onClick = onDel, Modifier.size(32.dp)) {
                    Icon(Icons.Outlined.DeleteOutline, "Borrar", Modifier.size(20.dp), tint = fg.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
fun NotesScreen3(books: List<Book>, onOpen: (Book, Note) -> Unit) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    var list by remember { mutableStateOf(Notes.load(ctx).sortedByDescending { it.time }) }
    var del by remember { mutableStateOf<Note?>(null) }
    var tab by remember { mutableStateOf(0) }
    val fmt = remember { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }
    val shown = if (tab == 2) list.filter { it.note.isNotBlank() } else list

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 48.dp)) {
        item {
            Column {
                Text("Notas", Modifier.padding(top = 28.dp), fontFamily = Literata, fontSize = 34.sp, color = fg)
                Text(list.size.toString() + (if (list.size == 1) " subrayado" else " subrayados"),
                    Modifier.padding(top = 4.dp), color = fg.copy(alpha = 0.65f))
                Spacer(Modifier.height(20.dp))
                FilterRow(listOf("Todas", "Por libro", "Con nota"), tab) { tab = it }
                HorizontalDivider(Modifier.padding(top = 14.dp), color = fg.copy(alpha = 0.14f))
            }
        }
        if (shown.isEmpty()) {
            item {
                Text(
                    if (tab == 2) "Aún no tienes subrayados con nota."
                    else "Aún no tienes subrayados. Mantén pulsado un texto mientras lees y elige un color o agrega una nota.",
                    Modifier.padding(top = 24.dp), color = fg.copy(alpha = 0.65f)
                )
            }
        } else if (tab == 1) {
            shown.groupBy { it.bookId }.forEach { (id, ns) ->
                val b = books.firstOrNull { it.id == id }
                item(key = "h" + id) {
                    Text((b?.title ?: ns.first().title) + " (" + ns.size + ")", Modifier.padding(top = 28.dp, bottom = 4.dp),
                        fontFamily = Literata, fontSize = 20.sp, color = accent)
                }
                items(ns, key = { it.id }) { n ->
                    Column {
                        NoteLine2(n, b, fmt, { if (b != null) onOpen(b, n) }, { del = n })
                        HorizontalDivider(color = fg.copy(alpha = 0.1f))
                    }
                }
            }
        } else {
            items(shown, key = { it.id }) { n ->
                val b = books.firstOrNull { it.id == n.bookId }
                Column {
                    NoteLine2(n, b, fmt, { if (b != null) onOpen(b, n) }, { del = n })
                    HorizontalDivider(color = fg.copy(alpha = 0.1f))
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
