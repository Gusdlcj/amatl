package com.gusdlcj.amatl

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import java.io.ByteArrayInputStream
import java.util.UUID

data class SelInfo(val text: String, val s: Int, val l: Int, val frac: Float, val ch: Int)

class SelBridge(private val cb: (String, Int, Int, Float) -> Unit) {
    private val h = Handler(Looper.getMainLooper())
    @JavascriptInterface
    fun sel(t: String, s: Double, l: Double, f: Double) {
        h.post { cb(t, s.toInt(), l.toInt(), f.toFloat()) }
    }
}

val HL_JS = """
(function(){
var d=document.getElementById('am');
if(!d||window.AMH)return;
function texts(){var w=document.createTreeWalker(d,NodeFilter.SHOW_TEXT,null),a=[],n;while((n=w.nextNode()))a.push(n);return a;}
window.AMH={apply:function(list){
var old=d.querySelectorAll('span.amh');
for(var i=0;i<old.length;i++){var o=old[i],p=o.parentNode;while(o.firstChild)p.insertBefore(o.firstChild,o);p.removeChild(o);p.normalize();}
list.forEach(function(h){
var ns=texts(),pos=0,end=h.s+h.l;
ns.forEach(function(n){
var len=n.nodeValue.length,a=pos;pos+=len;
if(a+len<=h.s||a>=end)return;
var from=Math.max(h.s,a)-a,to=Math.min(end,a+len)-a;
var t=n;
if(to<len)t.splitText(to);
if(from>0)t=t.splitText(from);
var sp=document.createElement('span');
sp.className='amh';
sp.style.cssText='background-color:'+h.c+'!important;border-radius:3px';
t.parentNode.insertBefore(sp,t);
sp.appendChild(t);
});
});
}};
var tm=null;
document.addEventListener('selectionchange',function(){
clearTimeout(tm);
tm=setTimeout(function(){
var s=window.getSelection();
if(!s||s.isCollapsed||s.rangeCount==0){AMB.sel('',0,0,0);return;}
var r=s.getRangeAt(0);
if(!d.contains(r.commonAncestorContainer)){AMB.sel('',0,0,0);return;}
var pre=document.createRange();
pre.selectNodeContents(d);
pre.setEnd(r.startContainer,r.startOffset);
var st=pre.toString().length,tx=r.toString();
AMB.sel(tx,st,tx.length,AM.frac());
},250);
});
})();
"""

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun EpubView3(
    book: Book, rp: ReaderPrefs, bg: Color, fg: Color, notes: List<Note>, clearKey: Int,
    onProgress: (Float, String) -> Unit, onTap: () -> Unit, onSel: (SelInfo?) -> Unit
) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val doc = remember(book.id) { openEpub(Library.bookFile(ctx, book)) }
    val progressCb by rememberUpdatedState(onProgress)
    val tapCb by rememberUpdatedState(onTap)
    val selCb by rememberUpdatedState(onSel)
    val notesNow by rememberUpdatedState(notes)
    var web by remember { mutableStateOf<WebView?>(null) }
    var curl by remember { mutableStateOf<CurlAnim?>(null) }
    val pcalc = remember(book.id) { PageCalc(doc?.let { cumChars(it) } ?: LongArray(1)) }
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
    val jsNow by rememberUpdatedState<(Float) -> String>({ f ->
        readerJs4(bgHex, fgHex, rp.size, rp.line, rp.margin, fontCss(rp.font), f)
    })
    val styleKey = "" + rp.size + rp.line + rp.margin + rp.font + bgHex + fgHex
    var lastKey by remember { mutableStateOf(styleKey) }
    val bgInt = bg.toArgb()

    fun url() = "https://amatl.local/" + android.net.Uri.encode(doc.spine[ch], "/")

    fun report(frac: Float) {
        pageReport(web, book.id, ch, frac, doc, pcalc, progressCb)
        prefs.edit().putString("pos_" + book.id, "$ch;$frac").apply()
    }

    fun turn(next: Boolean) {
        val w = web ?: return
        snapCurl(w, !next)?.let { curl = it }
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

    LaunchedEffect(web, ch) { web?.loadUrl(url()) }
    SideEffect { READER.turn = { n -> turn(n) }; READER.web = web; READER.open = { n -> pendingFrac = 0f; ch = n }; READER.onPage = { web?.evaluateJavascript("AM.frac()") { f -> report(f?.toFloatOrNull() ?: 0f) } } }
    DisposableEffect(Unit) { onDispose { READER.detach() } }

    LaunchedEffect(notes) {
        web?.evaluateJavascript("if(window.AMH)AMH.apply(" + hlJson(notes, ch) + ")", null)
    }

    LaunchedEffect(clearKey) {
        if (clearKey > 0) web?.evaluateJavascript("window.getSelection().removeAllRanges()", null)
    }

    LaunchedEffect(styleKey) {
        if (lastKey != styleKey) {
            lastKey = styleKey
            val w = web
            if (w != null) {
                w.setBackgroundColor(bgInt)
                w.evaluateJavascript("AM.frac()") { f ->
                    pendingFrac = f?.toFloatOrNull() ?: 0f
                    w.loadUrl(url())
                }
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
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
                addJavascriptInterface(SelBridge { t, s, l, f ->
                    selCb(if (t.isBlank()) null else SelInfo(t, s, l, f, ch))
                }, "AMB")
                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                        val empty = WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
                        if (request.url.host != "amatl.local") return empty
                        val p = request.url.path?.trimStart('/') ?: return empty
                        if (p == "__f/literata.ttf") return try { WebResourceResponse("font/ttf", "UTF-8", c.resources.openRawResource(R.font.literata)) } catch (x: Exception) { empty }
                        if (p.startsWith("__f/")) return try { WebResourceResponse("font/ttf", "UTF-8", c.assets.open("fonts/" + p.removePrefix("__f/"))) } catch (x: Exception) { empty }
                        val e = doc.zip.getEntry(p) ?: return empty
                        return try {
                            WebResourceResponse(mimeOf(p), "UTF-8", doc.zip.getInputStream(e))
                        } catch (x: Exception) { empty }
                    }
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = true
                    override fun onPageFinished(view: WebView, url: String?) {
                        view.evaluateJavascript(jsNow(pendingFrac), null)
                        view.evaluateJavascript(alignJs(ctx), null)
                        view.evaluateJavascript(HL_JS, null)
                        view.evaluateJavascript(AMT_JS, null)
                        READER.loaded(ch)
                        view.evaluateJavascript("AMH.apply(" + hlJson(notesNow, ch) + ")", null)
                        view.postDelayed({
                            view.evaluateJavascript("AM.frac()") { f -> report(f?.toFloatOrNull() ?: 0f) }
                        }, 600)
                    }
                }
                val gd = GestureDetector(c, object : GestureDetector.SimpleOnGestureListener() {
                    override fun onFling(e1: MotionEvent?, e2: MotionEvent, vx: Float, vy: Float): Boolean {
                        if (kotlin.math.abs(vx) > 700f && kotlin.math.abs(vx) > kotlin.math.abs(vy)) { turn(vx < 0f); return true }
                        return false
                    }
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
    CurlOverlay(curl) { curl = null }
    }
}

@Composable
fun SelectionBar(
    bg: Color, fg: Color, onColor: (String) -> Unit, onNote: () -> Unit,
    onClose: () -> Unit, modifier: Modifier
) {
    val shape = RoundedCornerShape(32.dp)
    Row(
        modifier.padding(12.dp).shadow(8.dp, shape).clip(shape).background(bg)
            .border(1.dp, fg.copy(alpha = 0.15f), shape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HLS.forEach { (k, c) ->
            Box(Modifier.padding(horizontal = 5.dp).size(38.dp).clip(CircleShape)
                .background(c).clickable { onColor(k) })
        }
        Spacer(Modifier.width(4.dp))
        IconButton(onClick = onNote) { Icon(Icons.Outlined.EditNote, "Nota", tint = fg) }
        IconButton(onClick = onClose) { Icon(Icons.Outlined.Close, "Cerrar", tint = fg) }
    }
}

@Composable
fun ReaderScreen4(book: Book, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val act = ctx as Activity
    val view = LocalView.current
    val accent = MaterialTheme.colorScheme.primary
    val appBg = MaterialTheme.colorScheme.background
    val appFg = MaterialTheme.colorScheme.onBackground
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    var rp by remember { mutableStateOf(loadRp(ctx)) }
    var orient by remember { mutableStateOf(sp.getString("r_orient", "auto") ?: "auto") }
    val (bg, fg) = readerColors(rp.theme, appBg, appFg)
    var chrome by remember { mutableStateOf(true) }
    var panel by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var label by remember { mutableStateOf("") }
    var all by remember { mutableStateOf(Notes.load(ctx)) }
    val mine = all.filter { it.bookId == book.id }
    var sel by remember { mutableStateOf<SelInfo?>(null) }
    var noteFor by remember { mutableStateOf<SelInfo?>(null) }
    var clearKey by remember { mutableStateOf(0) }
    var defText by remember { mutableStateOf<String?>(null) }
    var jump by remember { mutableStateOf(0) }
    val doJump: (Float) -> Unit = { f -> if (jumpTo2(sp, book, label, f)) jump += 1 }
    val tm = rememberTimer()
    val tts = remember { TtsC(ctx, book) }
    SideEffect { READER.color = "rgba(" + (accent.red * 255).toInt() + "," + (accent.green * 255).toInt() + "," + (accent.blue * 255).toInt() + ",0.4)" }
    var info by remember { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { tts.release() } }
    LaunchedEffect(progress) { if (progress > 0f) sp.edit().putFloat("prog_" + book.id, progress).putLong("last_" + book.id, System.currentTimeMillis()).apply() }
    DisposableEffect(Unit) { val sv = sp.getFloat("r_bright", -1f); if (sv >= 0f) { val lp = act.window.attributes; lp.screenBrightness = sv; act.window.attributes = lp }; onDispose { val lp = act.window.attributes; lp.screenBrightness = -1f; act.window.attributes = lp } }
    var hlMode by remember { mutableStateOf(false) }
    var hlKey by remember { mutableStateOf("gold") }
    var pdfSel by remember { mutableStateOf<PdfSel?>(null) }
    var pdfNote by remember { mutableStateOf<PdfSel?>(null) }
    val addPdf: (PdfSel, String, String) -> Unit = { ps, k, t -> all = all + Note(UUID.randomUUID().toString(), book.id, book.title, 0, 0, 0, 0f, ps.text, k, t, System.currentTimeMillis(), ps.page, ps.rects); Notes.save(ctx, all); pdfSel = null }

    fun update(n: ReaderPrefs) {
        rp = n
        saveRp(ctx, n)
    }

    fun add(i: SelInfo, color: String, text: String) {
        val n = Note(UUID.randomUUID().toString(), book.id, book.title, i.ch, i.s, i.l,
            i.frac, i.text, color, text, System.currentTimeMillis())
        all = all + n
        Notes.save(ctx, all)
        sel = null
        clearKey += 1
    }

    DisposableEffect(orient) {
        act.requestedOrientation = when (orient) {
            "portrait" -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            "landscape" -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            else -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        onDispose { }
    }

    DisposableEffect(Unit) {
        val window = act.window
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
            act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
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

    LaunchedEffect(chrome, panel) {
        if (chrome && !panel) {
            delay(3500)
            chrome = false
        }
    }

    Column(
        Modifier.fillMaxSize().background(bg)
            .windowInsetsPadding(WindowInsets.displayCutout)
    ) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            val tap = { if (panel) panel = false else chrome = !chrome }
            if (book.format == "epub") {
                key(jump) { EpubView3(book, rp, bg, fg, mine, clearKey,
                    { p, l -> progress = p; label = l }, { tap() }, { sel = it }) }
            } else {
                key(jump) { PagesView3(book, fg, mine, pdfSel, hlKey, { pdfSel = it }, { p, l -> progress = p; label = l }, { tap() }) }
            }
            if (panel) {
                Box(Modifier.fillMaxSize()
                    .pointerInput(Unit) { detectTapGestures { panel = false } }
                    .pointerInput(Unit) { detectVerticalDragGestures { _, d -> if (d > 12f) panel = false } })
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
                    IconButton(onClick = {
                        val l = act.resources.configuration.orientation ==
                            android.content.res.Configuration.ORIENTATION_LANDSCAPE
                        val n = if (l) "portrait" else "landscape"
                        orient = n
                        sp.edit().putString("r_orient", n).apply()
                    }) { Icon(Icons.Outlined.ScreenRotation, "Girar", tint = fg) }
                    IconButton(onClick = { tts.show() }, Modifier.size(40.dp)) { Icon(Icons.Outlined.Headphones, "Leer en voz alta", tint = if (tts.playing) accent else fg) }
                    IconButton(onClick = { info = true }, Modifier.size(40.dp)) { Icon(Icons.Outlined.Info, "Información", tint = fg) }
                    TimerButton(tm, fg, accent)
                    TextButton(onClick = { panel = !panel }) {
                        Text("Aa", color = fg, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            TopChrome(
                visible = panel,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it }
            ) {
                ReaderPanel3(book.format == "epub", rp, orient, bg, fg, appBg, appFg, { update(it) }) {
                    orient = it
                    sp.edit().putString("r_orient", it).apply()
                }
            }
            TopChrome(visible = chrome, modifier = Modifier.align(Alignment.TopCenter).padding(top = 70.dp), enter = fadeIn(), exit = fadeOut()) { BrightnessBar(act, accent, fg, bg) }
            TopChrome(visible = chrome && !panel, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp), enter = fadeIn(), exit = fadeOut()) { if (!tts.open) PageBar(progress, label, accent, fg, bg, doJump) }
            if (tts.open) { if (!panel) TtsPanel(tts, bg, fg, accent, Modifier.align(Alignment.BottomCenter)) }
            val ps = pdfSel
            if (ps != null && !panel && book.format != "epub") { SelectionBar2(bg, fg, { k -> addPdf(ps, k, "") }, { pdfNote = ps }, { wiki(ctx, ps.text) }, { defText = ps.text }, { pdfSel = null }, Modifier.align(Alignment.BottomCenter)) }
            pdfNote?.let { info -> var t2 by remember { mutableStateOf("") }; AlertDialog(onDismissRequest = { pdfNote = null }, title = { Text("Agregar nota") }, text = { OutlinedTextField(value = t2, onValueChange = { t2 = it }, label = { Text("Tu nota") }, modifier = Modifier.fillMaxWidth()) }, confirmButton = { TextButton(onClick = { addPdf(info, "gold", t2); pdfNote = null }) { Text("Guardar") } }, dismissButton = { TextButton(onClick = { pdfNote = null }) { Text("Cancelar") } }) }
            val s = sel
            if (s != null && !panel) {
                SelectionBar2(bg, fg, { k -> add(s, k, "") }, { noteFor = s }, { wiki(ctx, s.text) }, { defText = s.text },
                    { sel = null; clearKey += 1 }, Modifier.align(Alignment.BottomCenter))
            }
        }
        StatusLine2(progress, label, fg, accent, tm.left)
    }

    TimerDialogs(tm)
    if (info) InfoSheet(book) { info = false }
    defText?.let { DefineSheet(it) { defText = null } }
    TimerSheet(tm)
    noteFor?.let { info ->
        var t by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { noteFor = null },
            title = { Text("Agregar nota") },
            text = {
                OutlinedTextField(value = t, onValueChange = { t = it },
                    label = { Text("Tu nota") }, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                TextButton(onClick = { add(info, "gold", t); noteFor = null }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { noteFor = null }) { Text("Cancelar") } }
        )
    }
}
