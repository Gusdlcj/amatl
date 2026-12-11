package com.gusdlcj.amatl

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.os.Build
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import java.io.ByteArrayInputStream

data class ReaderPrefs(
    val size: Int = 19,
    val line: Float = 1.6f,
    val margin: Int = 22,
    val font: String = "serif",
    val theme: String = "app"
)

fun loadRp(c: Context): ReaderPrefs {
    val p = c.getSharedPreferences("amatl", Context.MODE_PRIVATE)
    return ReaderPrefs(
        p.getInt("r_size", 19), p.getFloat("r_line", 1.6f), p.getInt("r_margin", 22),
        p.getString("r_font", "serif") ?: "serif", p.getString("r_theme", "app") ?: "app"
    )
}

fun saveRp(c: Context, r: ReaderPrefs) {
    c.getSharedPreferences("amatl", Context.MODE_PRIVATE).edit()
        .putInt("r_size", r.size).putFloat("r_line", r.line).putInt("r_margin", r.margin)
        .putString("r_font", r.font).putString("r_theme", r.theme).apply()
}

fun readerColors(theme: String, appBg: Color, appFg: Color): Pair<Color, Color> = when (theme) {
    "cream" -> Color(0xFFF7F3EC) to Color(0xFF2B2623)
    "sepia" -> Color(0xFFF1E4C8) to Color(0xFF4B3621)
    "dark" -> Color(0xFF1E1A18) to Color(0xFFEFE6D8)
    "amoled" -> Color.Black to Color(0xFFD9D2C5)
    else -> appBg to appFg
}

fun fontCss(f: String): String = if (f == "sans") "Roboto,Arial,sans-serif" else "Georgia,serif"

fun readerJs3(bg: String, fg: String, size: Int, line: Float, m: Int, font: String, frac: Float): String = """
(function(){
var M=$m;
var d=document.getElementById('am');
if(!d){
d=document.createElement('div');d.id='am';
while(document.body.firstChild){d.appendChild(document.body.firstChild);}
document.body.appendChild(d);
var s=document.createElement('style');
s.textContent='html,body{margin:0!important;padding:0!important;height:auto!important;min-height:0!important;width:auto!important;overflow:hidden!important;background:$bg!important}#am,#am *{color:$fg!important;background-color:transparent!important;font-family:$font!important}#am{font-size:${size}px!important;line-height:$line!important;text-align:justify}#am p{margin:0 0 .8em 0!important}';
(document.head||document.documentElement).appendChild(s);
var im=document.createElement('style');im.id='amimg';
(document.head||document.documentElement).appendChild(im);
}
function lay(){
var W=window.innerWidth,H=window.innerHeight;
d.style.cssText='box-sizing:border-box!important;width:'+W+'px!important;height:'+H+'px!important;padding:28px '+M+'px!important;column-width:'+(W-2*M)+'px!important;column-gap:'+(2*M)+'px!important;column-fill:auto!important;';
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

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun EpubView2(book: Book, rp: ReaderPrefs, bg: Color, fg: Color, onProgress: (Float, String) -> Unit, onTap: () -> Unit) {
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
    val jsNow by rememberUpdatedState<(Float) -> String>({ f ->
        readerJs3(bgHex, fgHex, rp.size, rp.line, rp.margin, fontCss(rp.font), f)
    })
    val styleKey = "" + rp.size + rp.line + rp.margin + rp.font + bgHex + fgHex
    var lastKey by remember { mutableStateOf(styleKey) }
    val bgInt = bg.toArgb()

    fun url() = "https://amatl.local/" + android.net.Uri.encode(doc.spine[ch], "/")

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

    LaunchedEffect(web, ch) { web?.loadUrl(url()) }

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
                        view.evaluateJavascript(jsNow(pendingFrac), null)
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

@Composable
fun Stepper(label: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        IconButton(onClick = onMinus) { Icon(Icons.Outlined.Remove, "Menos") }
        Text(value, Modifier.width(44.dp), textAlign = TextAlign.Center)
        IconButton(onClick = onPlus) { Icon(Icons.Outlined.Add, "Más") }
    }
}

@Composable
fun ReaderPanel(rp: ReaderPrefs, bg: Color, fg: Color, appBg: Color, appFg: Color, onChange: (ReaderPrefs) -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    val cs = MaterialTheme.colorScheme.copy(onSurface = fg, background = bg, surface = bg)
    MaterialTheme(colorScheme = cs) {
        Surface(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = bg,
            contentColor = fg,
            border = BorderStroke(1.dp, fg.copy(alpha = 0.15f)),
            shadowElevation = 8.dp
        ) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                Stepper("Tamaño de letra", rp.size.toString(),
                    { onChange(rp.copy(size = (rp.size - 1).coerceAtLeast(12))) },
                    { onChange(rp.copy(size = (rp.size + 1).coerceAtMost(34))) })
                Stepper("Interlineado", "%.1f".format(rp.line),
                    { onChange(rp.copy(line = (Math.round((rp.line - 0.1f) * 10) / 10f).coerceAtLeast(1.2f))) },
                    { onChange(rp.copy(line = (Math.round((rp.line + 0.1f) * 10) / 10f).coerceAtMost(2.4f))) })
                Stepper("Márgenes", rp.margin.toString(),
                    { onChange(rp.copy(margin = (rp.margin - 6).coerceAtLeast(6))) },
                    { onChange(rp.copy(margin = (rp.margin + 6).coerceAtMost(60))) })
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Fuente", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    Segmented(listOf("serif" to "Serif", "sans" to "Sans"), rp.font) { onChange(rp.copy(font = it)) }
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf("app" to "App", "cream" to "Crema", "sepia" to "Sepia", "dark" to "Oscuro", "amoled" to "AMOLED")
                        .forEach { (k, l) ->
                            val c = readerColors(k, appBg, appFg)
                            val sel = rp.theme == k
                            Column(
                                Modifier.clickable { onChange(rp.copy(theme = k)) },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    Modifier.size(44.dp).clip(CircleShape).background(c.first)
                                        .border(if (sel) 3.dp else 1.dp, if (sel) accent else fg.copy(alpha = 0.3f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) { Text("A", color = c.second) }
                                Spacer(Modifier.height(4.dp))
                                Text(l, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
fun ReaderScreen2(book: Book, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val accent = MaterialTheme.colorScheme.primary
    val appBg = MaterialTheme.colorScheme.background
    val appFg = MaterialTheme.colorScheme.onBackground
    var rp by remember { mutableStateOf(loadRp(ctx)) }
    val (bg, fg) = readerColors(rp.theme, appBg, appFg)
    var chrome by remember { mutableStateOf(true) }
    var panel by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var label by remember { mutableStateOf("") }

    fun update(n: ReaderPrefs) {
        rp = n
        saveRp(ctx, n)
    }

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
                EpubView2(book, rp, bg, fg, { p, l -> progress = p; label = l }, { tap() })
            } else {
                PagesView(book, fg, { p, l -> progress = p; label = l }, { tap() })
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
                    if (book.format == "epub") {
                        TextButton(onClick = { panel = !panel }) {
                            Text("Aa", color = fg, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
            TopChrome(
                visible = panel,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it }
            ) {
                ReaderPanel(rp, bg, fg, appBg, appFg) { update(it) }
            }
        }
        StatusLine(progress, label, fg, accent)
    }
}
