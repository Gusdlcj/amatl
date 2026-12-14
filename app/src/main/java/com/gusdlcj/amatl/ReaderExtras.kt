package com.gusdlcj.amatl

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

fun fitRect(w: Float, h: Float, bw: Int, bh: Int): Rect {
    val s = minOf(w / bw, h / bh)
    val dw = bw * s
    val dh = bh * s
    return Rect((w - dw) / 2f, (h - dh) / 2f, (w + dw) / 2f, (h + dh) / 2f)
}

@Composable
fun PdfPage(
    bmp: Bitmap, page: Int, notes: List<Note>, mode: Boolean, color: String,
    onNew: (Int, String, Bitmap?) -> Unit
) {
    var a by remember { mutableStateOf<Offset?>(null) }
    var c by remember { mutableStateOf<Offset?>(null) }
    Box(Modifier.fillMaxSize()) {
        Image(bmp.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        Canvas(
            Modifier.fillMaxSize().pointerInput(mode) {
                if (mode) {
                    detectDragGestures(
                        onDragStart = { o -> a = o; c = o },
                        onDrag = { ch, _ -> c = ch.position },
                        onDragEnd = {
                            val s = a
                            val e = c
                            if (s != null && e != null) {
                                val f = fitRect(size.width.toFloat(), size.height.toFloat(), bmp.width, bmp.height)
                                val x1 = ((s.x - f.left) / f.width).coerceIn(0f, 1f)
                                val x2 = ((e.x - f.left) / f.width).coerceIn(0f, 1f)
                                val y1 = ((s.y - f.top) / f.height).coerceIn(0f, 1f)
                                val y2 = ((e.y - f.top) / f.height).coerceIn(0f, 1f)
                                val l = minOf(x1, x2)
                                val r = maxOf(x1, x2)
                                val t = minOf(y1, y2)
                                val bt = maxOf(y1, y2)
                                if (r - l > 0.02f && bt - t > 0.005f) {
                                    val x0 = (l * bmp.width).toInt().coerceIn(0, bmp.width - 1)
                                    val y0 = (t * bmp.height).toInt().coerceIn(0, bmp.height - 1)
                                    val cw = ((r - l) * bmp.width).toInt().coerceIn(1, bmp.width - x0)
                                    val ch2 = ((bt - t) * bmp.height).toInt().coerceIn(1, bmp.height - y0)
                                    val crop = try { Bitmap.createBitmap(bmp, x0, y0, cw, ch2) } catch (x: Exception) { null }
                                    onNew(page, "$l,$t,$r,$bt", crop)
                                }
                            }
                            a = null
                            c = null
                        },
                        onDragCancel = { a = null; c = null }
                    )
                }
            }
        ) {
            val f = fitRect(size.width, size.height, bmp.width, bmp.height)
            notes.filter { it.page == page }.forEach { n ->
                val p = n.rect.split(",").mapNotNull { it.toFloatOrNull() }
                if (p.size == 4) {
                    drawRect(
                        hlColor(n.color).copy(alpha = 0.4f),
                        Offset(f.left + p[0] * f.width, f.top + p[1] * f.height),
                        Size((p[2] - p[0]) * f.width, (p[3] - p[1]) * f.height)
                    )
                }
            }
            val s = a
            val e = c
            if (s != null && e != null) {
                drawRect(
                    hlColor(color).copy(alpha = 0.4f),
                    Offset(minOf(s.x, e.x), minOf(s.y, e.y)),
                    Size(abs(s.x - e.x), abs(s.y - e.y))
                )
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun PagesView2(
    book: Book, fg: Color, notes: List<Note>, hlMode: Boolean, hlKey: String,
    onProgress: (Float, String) -> Unit, onTap: () -> Unit, onNew: (Int, String, Bitmap?) -> Unit
) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val src = remember(book.id) { openPages(Library.bookFile(ctx, book), book.format) }
    val progressCb by rememberUpdatedState(onProgress)
    val tapCb by rememberUpdatedState(onTap)
    val newCb by rememberUpdatedState(onNew)
    val scope = rememberCoroutineScope()
    DisposableEffect(src) { onDispose { src?.close?.invoke() } }
    if (src == null || src.count == 0) {
        Text("No se pudo abrir este archivo.", Modifier.padding(24.dp), color = fg)
        return
    }
    val start = prefs.getInt("page_" + book.id, 0).coerceIn(0, src.count - 1)
    val state = rememberPagerState(initialPage = start) { src.count }
    LaunchedEffect(state) {
        snapshotFlow { state.currentPage }.collect { p ->
            prefs.edit().putInt("page_" + book.id, p).apply()
            progressCb((p + 1f) / src.count, "Pág. " + (p + 1) + "/" + src.count)
        }
    }
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            detectTapGestures { o ->
                val w = size.width
                when {
                    o.x < w * 0.3f -> scope.launch {
                        state.animateScrollToPage((state.currentPage - 1).coerceAtLeast(0))
                    }
                    o.x > w * 0.7f -> scope.launch {
                        state.animateScrollToPage((state.currentPage + 1).coerceAtMost(src.count - 1))
                    }
                    else -> tapCb()
                }
            }
        }
    ) {
        HorizontalPager(state, Modifier.fillMaxSize(), userScrollEnabled = !hlMode) { i ->
            val bmp by produceState<Bitmap?>(null, i) {
                value = withContext(Dispatchers.IO) {
                    try { src.render(i) } catch (e: Exception) { null }
                }
            }
            val b = bmp
            if (b != null) {
                PdfPage(b, i, notes, hlMode, hlKey) { pg, r, cr -> newCb(pg, r, cr) }
            } else {
                Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            }
        }
    }
}

@Composable
fun HlModeBar(
    bg: Color, fg: Color, sel: String, onSel: (String) -> Unit,
    onClose: () -> Unit, modifier: Modifier
) {
    val shape = RoundedCornerShape(32.dp)
    Row(
        modifier.padding(12.dp).shadow(8.dp, shape).clip(shape).background(bg)
            .border(1.dp, fg.copy(alpha = 0.15f), shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Arrastra", color = fg.copy(alpha = 0.7f), style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.width(6.dp))
        HLS.forEach { (k, col) ->
            Box(
                Modifier.padding(horizontal = 4.dp).size(32.dp).clip(CircleShape).background(col)
                    .then(if (k == sel) Modifier.border(3.dp, fg, CircleShape) else Modifier)
                    .clickable { onSel(k) }
            )
        }
        IconButton(onClick = onClose, Modifier.size(44.dp)) { Icon(Icons.Outlined.Close, "Cerrar", tint = fg) }
    }
}

@Composable
fun SelectionBar2(
    bg: Color, fg: Color, onColor: (String) -> Unit, onNote: () -> Unit, onWiki: () -> Unit, onDefine: () -> Unit,
    onClose: () -> Unit, modifier: Modifier
) {
    val shape = RoundedCornerShape(32.dp)
    Row(
        modifier.padding(12.dp).shadow(8.dp, shape).clip(shape).background(bg)
            .border(1.dp, fg.copy(alpha = 0.15f), shape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HLS.forEach { (k, col) ->
            Box(Modifier.padding(horizontal = 4.dp).size(32.dp).clip(CircleShape)
                .background(col).clickable { onColor(k) })
        }
        IconButton(onClick = onNote, Modifier.size(44.dp)) { Icon(Icons.Outlined.EditNote, "Nota", tint = fg) }
        IconButton(onClick = onWiki, Modifier.size(44.dp)) { Icon(Icons.Outlined.Public, "Wikipedia", tint = fg) }
        IconButton(onClick = onDefine, Modifier.size(44.dp)) { Icon(Icons.Outlined.MenuBook, "Definir", tint = fg) }
        IconButton(onClick = onClose, Modifier.size(44.dp)) { Icon(Icons.Outlined.Close, "Cerrar", tint = fg) }
    }
}
