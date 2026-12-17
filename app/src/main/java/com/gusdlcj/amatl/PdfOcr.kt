package com.gusdlcj.amatl

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.math.abs

data class OcrWord(val t: String, val l: Float, val tp: Float, val r: Float, val b: Float)
data class PdfSel(val page: Int, val text: String, val rects: String)

suspend fun ocrWords(bmp: Bitmap): List<OcrWord> = suspendCancellableCoroutine { cont ->
    val rec = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    rec.process(InputImage.fromBitmap(bmp, 0))
        .addOnSuccessListener { r ->
            val out = ArrayList<OcrWord>()
            for (blk in r.textBlocks) for (ln in blk.lines) for (e in ln.elements) {
                val bb = e.boundingBox ?: continue
                out.add(OcrWord(e.text, bb.left.toFloat() / bmp.width, bb.top.toFloat() / bmp.height,
                    bb.right.toFloat() / bmp.width, bb.bottom.toFloat() / bmp.height))
            }
            if (cont.isActive) cont.resume(out)
        }
        .addOnFailureListener { if (cont.isActive) cont.resume(emptyList()) }
}

fun nearestWord(ws: List<OcrWord>, x: Float, y: Float): Int {
    var best = -1
    var bd = Float.MAX_VALUE
    ws.forEachIndexed { i, w ->
        val dx = maxOf(w.l - x, 0f, x - w.r)
        val dy = maxOf(w.tp - y, 0f, y - w.b)
        val d = dx * dx + dy * dy
        if (d < bd) { bd = d; best = i }
    }
    return best
}

fun lineRects(ws: List<OcrWord>, lo: Int, hi: Int): List<FloatArray> {
    val out = ArrayList<FloatArray>()
    for (i in lo..hi) {
        val w = ws[i]
        val last = out.lastOrNull()
        if (last != null && abs((w.tp + w.b) / 2f - (last[1] + last[3]) / 2f) < (w.b - w.tp) * 0.6f) {
            last[0] = minOf(last[0], w.l); last[1] = minOf(last[1], w.tp)
            last[2] = maxOf(last[2], w.r); last[3] = maxOf(last[3], w.b)
        } else out.add(floatArrayOf(w.l, w.tp, w.r, w.b))
    }
    return out
}

fun buildSel(page: Int, ws: List<OcrWord>, lo: Int, hi: Int): PdfSel {
    val text = (lo..hi).joinToString(" ") { ws[it].t }
    val rects = lineRects(ws, lo, hi).joinToString(";") { it[0].toString() + "," + it[1] + "," + it[2] + "," + it[3] }
    return PdfSel(page, text, rects)
}

fun parseRects(s: String): List<FloatArray> =
    s.split(";").map { r -> r.split(",").mapNotNull { it.toFloatOrNull() } }
        .filter { it.size == 4 }.map { it.toFloatArray() }

@Composable
fun PdfPage2(
    bmp: Bitmap, page: Int, notes: List<Note>, sel: PdfSel?, hlKey: String,
    cache: MutableMap<Int, List<OcrWord>>, onSel: (PdfSel?) -> Unit
) {
    val words by produceState<List<OcrWord>>(emptyList(), bmp) {
        value = cache[page] ?: withContext(Dispatchers.Default) { ocrWords(bmp) }.also { cache[page] = it }
    }
    var a by remember { mutableStateOf(-1) }
    var c by remember { mutableStateOf(-1) }
    Box(Modifier.fillMaxSize()) {
        Image(bmp.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        Canvas(
            Modifier.fillMaxSize().pointerInput(words) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { o ->
                        if (words.isNotEmpty()) {
                            val f = fitRect(size.width.toFloat(), size.height.toFloat(), bmp.width, bmp.height)
                            a = nearestWord(words, (o.x - f.left) / f.width, (o.y - f.top) / f.height)
                            c = a
                        }
                    },
                    onDrag = { ch, _ ->
                        if (a >= 0) {
                            val f = fitRect(size.width.toFloat(), size.height.toFloat(), bmp.width, bmp.height)
                            c = nearestWord(words, (ch.position.x - f.left) / f.width, (ch.position.y - f.top) / f.height)
                        }
                        ch.consume()
                    },
                    onDragEnd = {
                        if (a >= 0 && c >= 0) onSel(buildSel(page, words, minOf(a, c), maxOf(a, c)))
                        a = -1
                        c = -1
                    },
                    onDragCancel = { a = -1; c = -1 }
                )
            }
        ) {
            val f = fitRect(size.width, size.height, bmp.width, bmp.height)
            fun paint(r: FloatArray, col: Color) = drawRect(
                col, Offset(f.left + r[0] * f.width, f.top + r[1] * f.height),
                Size((r[2] - r[0]) * f.width, (r[3] - r[1]) * f.height)
            )
            notes.filter { it.page == page }.forEach { n ->
                parseRects(n.rect).forEach { paint(it, hlColor(n.color).copy(alpha = 0.4f)) }
            }
            if (sel != null && sel.page == page) {
                parseRects(sel.rects).forEach { paint(it, hlColor(hlKey).copy(alpha = 0.5f)) }
            }
            if (a >= 0 && c >= 0 && c < words.size && a < words.size) {
                lineRects(words, minOf(a, c), maxOf(a, c)).forEach { paint(it, hlColor(hlKey).copy(alpha = 0.5f)) }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun PagesView3(
    book: Book, fg: Color, notes: List<Note>, sel: PdfSel?, hlKey: String, onSel: (PdfSel?) -> Unit,
    onProgress: (Float, String) -> Unit, onTap: () -> Unit
) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val src = remember(book.id) { openPages(Library.bookFile(ctx, book), book.format) }
    val cache = remember(book.id) { HashMap<Int, List<OcrWord>>() }
    val progressCb by rememberUpdatedState(onProgress)
    val tapCb by rememberUpdatedState(onTap)
    val scope = rememberCoroutineScope()
    DisposableEffect(src) { onDispose { src?.close?.invoke() } }
    if (src == null || src.count == 0) {
        Text("No se pudo abrir este archivo.", Modifier.padding(24.dp), color = fg)
        return
    }
    val start = prefs.getInt("page_" + book.id, 0).coerceIn(0, src.count - 1)
    val state = rememberPagerState(initialPage = start) { src.count }
    SideEffect { READER.turn = { n -> scope.launch { state.animateScrollToPage((state.currentPage + (if (n) 1 else -1)).coerceIn(0, src.count - 1)) } } }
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
        HorizontalPager(state, Modifier.fillMaxSize()) { i ->
            val bmp by produceState<Bitmap?>(null, i) {
                value = withContext(Dispatchers.IO) {
                    try { src.render(i) } catch (e: Exception) { null }
                }
            }
            val b = bmp
            if (b != null) {
                ZoomBox { PdfPage2(b, i, notes, sel, hlKey, cache, onSel) }
            } else {
                Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            }
        }
    }
}
