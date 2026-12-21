package com.gusdlcj.amatl

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Cover2(b: Book, mod: Modifier) {
    val ctx = LocalContext.current
    val a = MaterialTheme.colorScheme.primary
    val bmp = remember(b.id) {
        if (b.hasCover) BitmapFactory.decodeFile(Library.coverFile(ctx, b).path)?.asImageBitmap() else null
    }
    Box(mod.clip(RoundedCornerShape(3.dp)).background(a.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
        if (bmp != null) Image(bmp, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Icon(Icons.Outlined.MenuBook, null, tint = a)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BookItem(b: Book, index: Int, onOpen: () -> Unit, onLong: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.98f else 1f, tween(120), label = "bk")
    val appear = remember { Animatable(0f) }
    LaunchedEffect(b.id) { appear.animateTo(1f, tween(260, delayMillis = (index % 6) * 30)) }
    Column(
        Modifier.graphicsLayer {
            scaleX = sc
            scaleY = sc
            alpha = appear.value
            translationY = (1f - appear.value) * 4.dp.toPx()
        }.combinedClickable(interactionSource = src, indication = null, onClick = onOpen, onLongClick = onLong)
    ) {
        Cover2(b, Modifier.fillMaxWidth().aspectRatio(2f / 3f))
        Spacer(Modifier.height(8.dp))
        Text(b.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
        if (b.author.isNotBlank()) {
            Text(b.author, maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
        }
    }
}

@Composable
fun FilterRow(labels: List<String>, sel: Int, onSel: (Int) -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        labels.forEachIndexed { i, t ->
            val on = i == sel
            val col by animateColorAsState(if (on) fg else fg.copy(alpha = 0.6f), tween(200), label = "ft")
            val line by animateColorAsState(if (on) accent else Color.Transparent, tween(200), label = "fl")
            Column(
                Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSel(i) }
            ) {
                Text(t, color = col, style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal)
                Spacer(Modifier.height(6.dp))
                Box(Modifier.height(2.dp).width(24.dp).background(line))
            }
        }
    }
}

@Composable
fun LibraryScreen3(books: List<Book>, onScan: () -> Unit, onOpen: (Book) -> Unit, onIdentity: () -> Unit = {}, onDelete: (Book) -> Unit) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    var q by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf(0) }
    var all by remember { mutableStateOf(false) }
    var hint by remember { mutableStateOf(identityHintWanted(sp)) }
    var toDelete by remember { mutableStateOf<Book?>(null) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(searching) { if (searching) focus.requestFocus() }
    fun prog(b: Book): Float = sp.getFloat("prog_" + b.id, 0f)

    val cont = books.filter { prog(it) in 0.001f..0.95f }.maxByOrNull { sp.getLong("last_" + it.id, 0L) }
    val filtered = books.filter { it.title.contains(q, true) || it.author.contains(q, true) }.filter {
        when (filter) {
            1 -> prog(it) in 0.001f..0.95f
            2 -> prog(it) > 0.95f
            3 -> prog(it) <= 0.001f
            else -> true
        }
    }.reversed()
    val plain = filter == 0 && q.isBlank()
    val shown = if (plain && !all) filtered.take(6) else filtered
    val canMore = plain && filtered.size > 6
    val contP by animateFloatAsState((cont?.let { prog(it) } ?: 0f).coerceIn(0f, 1f), tween(400), label = "cp")

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text("Amatl.", Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { sp.edit().putBoolean("hint_id", true).apply(); hint = false; onIdentity() }, fontFamily = Literata, fontSize = 36.sp, color = fg)
                        Text("UNA BIBLIOTECA PERSONAL", style = MaterialTheme.typography.labelMedium,
                            letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
                    }
                    IconButton(onClick = { searching = !searching; if (!searching) q = "" }) {
                        Icon(Icons.Outlined.Search, "Buscar", tint = if (searching) accent else fg)
                    }
                    IconButton(onClick = onScan) { Icon(Icons.Outlined.Add, "Agregar libros", tint = fg) }
                }
                IdentityHint(hint, { sp.edit().putBoolean("hint_id", true).apply(); hint = false; onIdentity() }, { identityHintClose(); hint = false })
                if (searching) {
                    Spacer(Modifier.height(12.dp))
                    BasicTextField(
                        value = q, onValueChange = { q = it }, singleLine = true,
                        textStyle = TextStyle(color = fg, fontSize = 18.sp),
                        cursorBrush = SolidColor(accent),
                        modifier = Modifier.fillMaxWidth().focusRequester(focus)
                    )
                    HorizontalDivider(Modifier.padding(top = 6.dp), color = accent)
                }
                HorizontalDivider(Modifier.padding(top = 14.dp, bottom = 14.dp), color = fg.copy(alpha = 0.14f))
                Text("Tus libros, tus historias.", fontFamily = Literata, fontSize = 28.sp, fontWeight = FontWeight.SemiBold, color = fg)
                Spacer(Modifier.height(6.dp))
                Text((if (books.size == 1) "1 libro" else books.size.toString() + " libros") + " en tu biblioteca",
                    color = fg.copy(alpha = 0.65f))
                HorizontalDivider(Modifier.padding(top = 24.dp), color = fg.copy(alpha = 0.14f))
            }
        }
        if (cont != null && q.isBlank()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Text("CONTINUAR LEYENDO", style = MaterialTheme.typography.labelMedium,
                        letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
                    Spacer(Modifier.height(14.dp))
                    Row(
                        Modifier.fillMaxWidth().clickable(
                            interactionSource = remember { MutableInteractionSource() }, indication = null
                        ) { onOpen(cont) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Cover2(cont, Modifier.width(76.dp).height(114.dp))
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(cont.title, maxLines = 2, overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            if (cont.author.isNotBlank()) {
                                Text(cont.author, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    color = fg.copy(alpha = 0.65f), style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.height(10.dp))
                            Box(Modifier.fillMaxWidth().height(2.dp).background(fg.copy(alpha = 0.15f))) {
                                Box(Modifier.fillMaxWidth(contP).fillMaxHeight().background(accent))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(if (contP < 0.01f) "Aún sin comenzar" else "Continuar lectura · " + (contP * 100).toInt() + "%",
                                color = fg.copy(alpha = 0.65f), style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.padding(start = 12.dp), tint = accent)
                    }
                    HorizontalDivider(Modifier.padding(top = 24.dp), color = fg.copy(alpha = 0.14f))
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("En tu biblioteca", Modifier.weight(1f), fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold, color = fg)
                    if (canMore) {
                        Text(if (all) "Ver menos" else "Ver todos", color = fg.copy(alpha = 0.65f),
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() }, indication = null
                            ) { all = !all })
                    }
                }
                Spacer(Modifier.height(16.dp))
                FilterRow(listOf("Todos", "En lectura", "Terminados", "Pendientes"), filter) { filter = it }
                if (shown.isEmpty()) {
                    Text(
                        if (books.isEmpty()) "Aún no tienes libros. Toca + para buscarlos en tu teléfono."
                        else "No hay libros en esta vista.",
                        Modifier.padding(top = 20.dp), color = fg.copy(alpha = 0.65f)
                    )
                }
            }
        }
        itemsIndexed(shown, key = { _, b -> b.id }) { i, b ->
            BookItem(b, i, { onOpen(b) }) { toDelete = b }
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
