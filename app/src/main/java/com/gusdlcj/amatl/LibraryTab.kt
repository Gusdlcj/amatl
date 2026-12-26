package com.gusdlcj.amatl

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val SHELF_SESSION = Random.nextInt()

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ShelfBook(b: Book, mod: Modifier, onOpen: () -> Unit, onLong: () -> Unit) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val bmp = remember(b.id) {
        if (b.hasCover) BitmapFactory.decodeFile(Library.coverFile(ctx, b).path)?.asImageBitmap() else null
    }
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.97f else 1f, tween(120), label = "sb")
    Box(
        mod.aspectRatio(2f / 3f).graphicsLayer { scaleX = sc; scaleY = sc }
            .clip(RoundedCornerShape(2.dp)).background(accent.copy(alpha = 0.14f))
            .combinedClickable(interactionSource = src, indication = null, onClick = onOpen, onLongClick = onLong)
            .semantics { contentDescription = b.title },
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) Image(bmp, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Text(b.title, Modifier.padding(8.dp), fontFamily = Literata, fontSize = 12.sp, lineHeight = 15.sp,
            textAlign = TextAlign.Center, maxLines = 5, overflow = TextOverflow.Ellipsis, color = fg)
    }
}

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
    val board = fg.copy(alpha = 0.7f)
    val deco = fg.copy(alpha = 0.5f)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 48.dp)) {
        item {
            Column {
                Row(Modifier.padding(top = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Biblioteca", fontFamily = Literata, fontSize = 34.sp, color = fg)
                        Text(books.size.toString() + (if (books.size == 1) " libro" else " libros") + " en tu estantería",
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
        items(sorted.chunked(3), key = { it.first().id }) { row ->
            val seed = row.first().id.hashCode() * 31 + SHELF_SESSION
            val pick = remember(seed, row.size) {
                val rnd = Random(seed)
                val slot = rnd.nextInt(row.size + 1)
                slot to ALL_GLYPHS[rnd.nextInt(ALL_GLYPHS.size)]
            }
            Column(Modifier.fillMaxWidth().padding(top = 26.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom
                ) {
                    var bi = 0
                    for (pos in 0..3) {
                        if (pos == pick.first) {
                            Box(Modifier.weight(0.45f).padding(bottom = 3.dp), contentAlignment = Alignment.BottomCenter) {
                                GlyphIcon(pick.second, 34.dp, deco)
                            }
                        } else if (bi < row.size) {
                            val b = row[bi]
                            bi += 1
                            ShelfBook(b, Modifier.weight(1f), { onOpen(b) }) { toDelete = b }
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(7.dp).background(board))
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
