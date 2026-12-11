package com.gusdlcj.amatl

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.os.BatteryManager
import android.os.Build
import android.os.ParcelFileDescriptor
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.File
import java.net.URLDecoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipFile

class EpubDoc(val zip: ZipFile, val spine: List<String>)

fun normPath(p: String): String {
    val out = ArrayList<String>()
    for (s in p.split('/')) {
        when (s) {
            "", "." -> {}
            ".." -> if (out.isNotEmpty()) out.removeAt(out.size - 1)
            else -> out.add(s)
        }
    }
    return out.joinToString("/")
}

fun openEpub(f: File): EpubDoc? = try {
    val z = ZipFile(f)
    fun text(p: String) = z.getInputStream(z.getEntry(p)).bufferedReader().readText()
    val opfPath = Regex("full-path=\"([^\"]+)\"").find(text("META-INF/container.xml"))!!.groupValues[1]
    val opf = text(opfPath)
    val base = opfPath.substringBeforeLast('/', "")
    fun attr(tag: String, n: String) = Regex("\\b$n=\"([^\"]*)\"").find(tag)?.groupValues?.get(1)
    val items = Regex("<item\\s[^>]*>").findAll(opf).map { it.value }.toList()
    val hrefById = items.associate { (attr(it, "id") ?: "") to (attr(it, "href") ?: "") }
    val spine = Regex("<itemref\\s[^>]*>").findAll(opf)
        .mapNotNull { attr(it.value, "idref") }
        .mapNotNull { hrefById[it] }
        .filter { it.isNotEmpty() }
        .map {
            val d = URLDecoder.decode(it, "UTF-8")
            normPath(if (base.isEmpty()) d else "$base/$d")
        }.toList()
    if (spine.isEmpty()) null else EpubDoc(z, spine)
} catch (e: Exception) { null }

fun mimeOf(p: String): String = when (p.substringAfterLast('.').lowercase()) {
    "xhtml", "xml", "html", "htm" -> "text/html"
    "css" -> "text/css"
    "js" -> "application/javascript"
    "jpg", "jpeg" -> "image/jpeg"
    "png" -> "image/png"
    "gif" -> "image/gif"
    "svg" -> "image/svg+xml"
    "webp" -> "image/webp"
    "ttf" -> "font/ttf"
    "otf" -> "font/otf"
    "woff" -> "font/woff"
    "woff2" -> "font/woff2"
    else -> "application/octet-stream"
}

fun hex(c: Color): String = String.format("#%06X", 0xFFFFFF and c.toArgb())

fun readerJs(bg: String, fg: String, size: Int, frac: Float): String = """
(function(){
var s=document.createElement('style');
s.textContent='html{overflow:hidden!important;background:$bg!important}body{margin:0!important;padding:28px 22px!important;box-sizing:border-box!important;height:100vh!important;width:100vw!important;column-width:calc(100vw - 44px)!important;column-gap:44px!important;column-fill:auto!important;background:$bg!important;color:$fg!important;font-size:${size}px!important;line-height:1.6!important;text-align:justify}*{background-color:transparent!important;color:inherit!important}body,p,div,span{font-family:Georgia,serif!important}img,svg{max-width:100%!important;max-height:80vh!important;height:auto}p{margin:0 0 .8em 0}';
(document.head||document.documentElement).appendChild(s);
window.AM={
pages:function(){return Math.max(1,Math.ceil((document.documentElement.scrollWidth-10)/window.innerWidth));},
cur:function(){return Math.round(window.scrollX/window.innerWidth);},
go:function(i){window.scrollTo(i*window.innerWidth,0);},
next:function(){var c=AM.cur(),n=AM.pages();if(c<n-1){AM.go(c+1);return 1;}return 0;},
prev:function(){var c=AM.cur();if(c>0){AM.go(c-1);return 1;}return 0;},
frac:function(){return AM.cur()/AM.pages();}
};
setTimeout(function(){var f=$frac;if(f<0){AM.go(AM.pages()-1);}else{AM.go(Math.floor(f*AM.pages()));}},120);
})();
"""

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun EpubView(book: Book, bg: Color, fg: Color, onProgress: (Float, String) -> Unit, onTap: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val doc = remember(book.id) { openEpub(Library.bookFile(ctx, book)) }
    val progressCb by rememberUpdatedState(onProgress)
    val tapCb by rememberUpdatedState(onTap)
    var web by remember { mutableStateOf<WebView?>(null) }
    DisposableEffect(doc) { onDispose { web?.destroy(); doc?.zip?.close() } }
    if (doc == null) {
        Text("No se pudo abrir este EPUB.", Modifier.padding(24.dp), color = fg)
        return
    }
    val saved = remember(book.id) { (prefs.getString("pos_" + book.id, "0;0") ?: "0;0").split(";") }
    var ch by remember { mutableStateOf((saved[0].toIntOrNull() ?: 0).coerceIn(0, doc.spine.size - 1)) }
    var pendingFrac by remember { mutableStateOf(saved.getOrNull(1)?.toFloatOrNull() ?: 0f) }
    val bgHex = hex(bg)
    val fgHex = hex(fg)
    val bgInt = bg.toArgb()

    fun report(frac: Float) {
        progressCb((ch + frac) / doc.spine.size, "Cap. " + (ch + 1) + "/" + doc.spine.size)
        prefs.edit().putString("pos_" + book.id, "$ch;$frac").apply()
    }

    fun turn(next: Boolean) {
        val w = web ?: return
        w.evaluateJavascript(if (next) "AM.next()" else "AM.prev()") { r ->
            if (r == "1") {
                w.evaluateJavascript("AM.frac()") { f -> report(f?.toFloatOrNull() ?: 0f) }
            } else if (next && ch < doc.spine.size - 1) {
                pendingFrac = 0f
                ch += 1
            } else if (!next && ch > 0) {
                pendingFrac = -1f
                ch -= 1
            }
        }
    }

    LaunchedEffect(web, ch) {
        web?.loadUrl("https://amatl.local/" + android.net.Uri.encode(doc.spine[ch], "/"))
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { c ->
            WebView(c).apply {
                val self = this
                setBackgroundColor(bgInt)
                settings.javaScriptEnabled = true
                settings.allowFileAccess = false
                settings.setSupportZoom(false)
                settings.textZoom = 100
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                overScrollMode = View.OVER_SCROLL_NEVER
                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                        val empty = WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
                        if (request.url.host != "amatl.local") return empty
                        val p = request.url.path?.trimStart('/') ?: return empty
                        val e = doc.zip.getEntry(p) ?: return empty
                        return try {
                            WebResourceResponse(mimeOf(p), "UTF-8", doc.zip.getInputStream(e))
                        } catch (x: Exception) { empty }
                    }
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = true
                    override fun onPageFinished(view: WebView, url: String?) {
                        view.evaluateJavascript(readerJs2(bgHex, fgHex, 19, pendingFrac), null)
                        view.postDelayed({
                            view.evaluateJavascript("AM.frac()") { f -> report(f?.toFloatOrNull() ?: 0f) }
                        }, 600)
                    }
                }
                val gd = GestureDetector(c, object : GestureDetector.SimpleOnGestureListener() {
                    override fun onSingleTapUp(e: MotionEvent): Boolean {
                        val w = self.width.toFloat()
                        when {
                            e.x < w * 0.3f -> turn(false)
                            e.x > w * 0.7f -> turn(true)
                            else -> tapCb()
                        }
                        return true
                    }
                })
                setOnTouchListener { _, ev -> gd.onTouchEvent(ev); false }
            }
        },
        update = { if (web !== it) web = it }
    )
}

class PageSource(val count: Int, val render: (Int) -> Bitmap?, val close: () -> Unit)

private fun pageBitmap(bytes: ByteArray): Bitmap? {
    val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, o)
    var s = 1
    while (o.outWidth / s > 1600) s *= 2
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = s })
}

fun openPages(f: File, fmt: String): PageSource? = try {
    if (fmt == "pdf") {
        val fd = ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY)
        val r = PdfRenderer(fd)
        PageSource(r.pageCount, { i ->
            synchronized(r) {
                r.openPage(i).use { p ->
                    val w = 1200
                    val h = (w.toFloat() * p.height / p.width).toInt()
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    p.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bmp
                }
            }
        }, { r.close(); fd.close() })
    } else {
        val z = ZipFile(f)
        val exts = setOf("jpg", "jpeg", "png", "webp")
        val es = java.util.Collections.list(z.entries())
            .filter { !it.isDirectory && it.name.substringAfterLast('.').lowercase() in exts }
            .sortedBy { it.name.lowercase() }
        PageSource(es.size, { i -> z.getInputStream(es[i]).use { pageBitmap(it.readBytes()) } }, { z.close() })
    }
} catch (e: Exception) { null }

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun PagesView(book: Book, fg: Color, onProgress: (Float, String) -> Unit, onTap: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val src = remember(book.id) { openPages(Library.bookFile(ctx, book), book.format) }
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
                Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            } else {
                Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            }
        }
    }
}

@Composable
fun StatusLine(progress: Float, label: String, fg: Color, accent: Color) {
    val ctx = LocalContext.current
    var time by remember { mutableStateOf("") }
    var battery by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        while (true) {
            time = fmt.format(Date())
            battery = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            delay(20000)
        }
    }
    val p = progress.coerceIn(0f, 1f)
    val dim = fg.copy(alpha = 0.7f)
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(fg.copy(alpha = 0.12f))) {
            Box(Modifier.fillMaxWidth(p).fillMaxHeight().background(accent))
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = dim, fontSize = 11.sp)
            Text((p * 100).toInt().toString() + "%", color = dim, fontSize = 11.sp)
            Text(time + "  ·  " + battery + "%", color = dim, fontSize = 11.sp)
        }
    }
}

@Composable
fun ReaderScreen(book: Book, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val bg = MaterialTheme.colorScheme.background
    val fg = MaterialTheme.colorScheme.onBackground
    val accent = MaterialTheme.colorScheme.primary
    var chrome by remember { mutableStateOf(true) }
    var progress by remember { mutableStateOf(0f) }
    var label by remember { mutableStateOf("") }

    DisposableEffect(Unit) {
        val window = (ctx as Activity).window
        val ctl = WindowCompat.getInsetsController(window, view)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        ctl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        ctl.hide(WindowInsetsCompat.Type.systemBars())
        if (Build.VERSION.SDK_INT >= 28) {
            val lp = window.attributes
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            window.attributes = lp
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            ctl.show(WindowInsetsCompat.Type.systemBars())
            WindowCompat.setDecorFitsSystemWindows(window, false)
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (Build.VERSION.SDK_INT >= 28) {
                val lp = window.attributes
                lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
                window.attributes = lp
            }
        }
    }

    LaunchedEffect(chrome) {
        if (chrome) {
            delay(3500)
            chrome = false
        }
    }

    Column(
        Modifier.fillMaxSize().background(bg)
            .windowInsetsPadding(WindowInsets.displayCutout)
    ) {
        Box(Modifier.weight(1f).fillMaxWidth()) { val box = this
            if (book.format == "epub") {
                EpubView(book, bg, fg, { p, l -> progress = p; label = l }, { chrome = !chrome })
            } else {
                PagesView(book, fg, { p, l -> progress = p; label = l }, { chrome = !chrome })
            }
            TopChrome(
                visible = chrome,
                modifier = Modifier.align(Alignment.TopCenter),
                enter = fadeIn() + slideInVertically { -it },
                exit = fadeOut() + slideOutVertically { -it }
            ) {
                Row(
                    Modifier.fillMaxWidth().background(bg.copy(alpha = 0.97f))
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver", tint = fg)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(book.title, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium)
                        if (book.author.isNotBlank()) {
                            Text(book.author, color = fg.copy(alpha = 0.7f), maxLines = 1,
                                overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        StatusLine(progress, label, fg, accent)
    }
}

@Composable
fun TopChrome(
    visible: Boolean,
    modifier: Modifier,
    enter: androidx.compose.animation.EnterTransition,
    exit: androidx.compose.animation.ExitTransition,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(visible = visible, modifier = modifier, enter = enter, exit = exit) { content() }
}

fun readerJs2(bg: String, fg: String, size: Int, frac: Float): String = """
(function(){
var d=document.getElementById('am');
if(!d){
d=document.createElement('div');d.id='am';
while(document.body.firstChild){d.appendChild(document.body.firstChild);}
document.body.appendChild(d);
var s=document.createElement('style');
s.textContent='html,body{margin:0!important;padding:0!important;height:auto!important;min-height:0!important;width:auto!important;overflow:hidden!important;background:$bg!important}#am,#am *{color:$fg!important;background-color:transparent!important;font-family:Georgia,serif!important}#am{font-size:${size}px!important;line-height:1.6!important;text-align:justify}#am p{margin:0 0 .8em 0!important}';
(document.head||document.documentElement).appendChild(s);
var im=document.createElement('style');im.id='amimg';
(document.head||document.documentElement).appendChild(im);
}
function lay(){
var W=window.innerWidth,H=window.innerHeight;
d.style.cssText='box-sizing:border-box!important;width:'+W+'px!important;height:'+H+'px!important;padding:28px 22px!important;column-width:'+(W-44)+'px!important;column-gap:44px!important;column-fill:auto!important;';
document.getElementById('amimg').textContent='#am img,#am svg{max-width:100%!important;max-height:'+(H-80)+'px!important;height:auto!important;object-fit:contain}';
}
window.AM={
pages:function(){return Math.max(1,Math.round(document.documentElement.scrollWidth/window.innerWidth));},
cur:function(){return Math.round(window.scrollX/window.innerWidth);},
go:function(i){window.scrollTo(i*window.innerWidth,0);},
next:function(){var c=AM.cur(),n=AM.pages();if(c<n-1){AM.go(c+1);return 1;}return 0;},
prev:function(){var c=AM.cur();if(c>0){AM.go(c-1);return 1;}return 0;},
frac:function(){return AM.cur()/AM.pages();}
};
function place(){var f=$frac;if(f<0){AM.go(AM.pages()-1);}else{AM.go(Math.floor(f*AM.pages()));}}
lay();
setTimeout(function(){lay();place();},150);
window.addEventListener('resize',function(){var f=AM.frac();lay();AM.go(Math.floor(f*AM.pages()));});
})();
"""
