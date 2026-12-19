package com.gusdlcj.amatl

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Build
import android.view.WindowManager
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import java.util.UUID

@Composable
fun ReaderScreen5(book: Book, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val act = ctx as Activity
    val view = LocalView.current
    val accent = MaterialTheme.colorScheme.primary
    val appBg = MaterialTheme.colorScheme.background
    val appFg = MaterialTheme.colorScheme.onBackground
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    var rp by remember { mutableStateOf(loadRp(ctx)) }
    var orient by remember { mutableStateOf(sp.getString("r_orient", "auto") ?: "auto") }
    var align by remember { mutableStateOf(sp.getString("r_align", "justify") ?: "justify") }
    val (bg, fg) = readerColors(rp.theme, appBg, appFg)
    var chrome by remember { mutableStateOf(true) }
    var settings by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf(false) }
    var defText by remember { mutableStateOf<String?>(null) }
    var progress by remember { mutableStateOf(0f) }
    var label by remember { mutableStateOf("") }
    var all by remember { mutableStateOf(Notes.load(ctx)) }
    val mine = all.filter { it.bookId == book.id }
    var sel by remember { mutableStateOf<SelInfo?>(null) }
    var noteFor by remember { mutableStateOf<SelInfo?>(null) }
    var clearKey by remember { mutableStateOf(0) }
    var jump by remember { mutableStateOf(0) }
    val doJump: (Float) -> Unit = { f -> if (jumpTo2(sp, book, label, f)) jump += 1 }
    var pdfSel by remember { mutableStateOf<PdfSel?>(null) }
    var pdfNote by remember { mutableStateOf<PdfSel?>(null) }
    val hlKey = "gold"
    val tm = rememberTimer()
    val tts = remember { TtsC(ctx, book) }

    fun addEpub(i: SelInfo, color: String, text: String) {
        all = all + Note(UUID.randomUUID().toString(), book.id, book.title, i.ch, i.s, i.l,
            i.frac, i.text, color, text, System.currentTimeMillis())
        Notes.save(ctx, all)
        sel = null
        clearKey += 1
    }
    fun addPdf(ps: PdfSel, k: String, t: String) {
        all = all + Note(UUID.randomUUID().toString(), book.id, book.title, 0, 0, 0, 0f,
            ps.text, k, t, System.currentTimeMillis(), ps.page, ps.rects)
        Notes.save(ctx, all)
        pdfSel = null
    }

    DisposableEffect(Unit) { onDispose { tts.release(); READER.turn = null } }
    LaunchedEffect(progress) {
        if (progress > 0f) sp.edit().putFloat("prog_" + book.id, progress).putLong("last_" + book.id, System.currentTimeMillis()).apply()
    }
    SideEffect {
        READER.color = "rgba(" + (accent.red * 255).toInt() + "," + (accent.green * 255).toInt() + "," + (accent.blue * 255).toInt() + ",0.4)"
    }
    DisposableEffect(Unit) {
        val sv = -1f
        if (sv >= 0f) {
            val lp = act.window.attributes
            lp.screenBrightness = sv
            act.window.attributes = lp
        }
        onDispose {
            val lp = act.window.attributes
            lp.screenBrightness = -1f
            act.window.attributes = lp
        }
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
    LaunchedEffect(chrome, settings, menu) {
        if (chrome && !settings && !menu) {
            delay(3500)
            chrome = false
        }
    }

    Column(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.displayCutout)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (book.format == "epub") {
                key(jump) {
                    EpubView3(book, rp, bg, fg, mine, clearKey,
                        { p, l -> progress = p; label = l }, { chrome = !chrome }, { sel = it })
                }
            } else {
                key(jump) {
                    PagesView3(book, fg, mine, pdfSel, hlKey, { pdfSel = it },
                        { p, l -> progress = p; label = l }, { chrome = !chrome })
                }
            }
            TopChrome(
                visible = chrome,
                modifier = Modifier.align(Alignment.TopCenter),
                enter = fadeIn(androidx.compose.animation.core.tween(160)),
                exit = fadeOut(androidx.compose.animation.core.tween(200))
            ) {
                Column {
                    ReaderBar(book, bg, fg, accent, tm.left, onBack, { menu = true }, { settings = true })
                }
            }
            TopChrome(
                visible = false,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
                enter = fadeIn(androidx.compose.animation.core.tween(160)),
                exit = fadeOut(androidx.compose.animation.core.tween(200))
            ) { PageBar2(book, progress, label, accent, fg, bg, doJump) }
            if (tts.open) TtsPanel(tts, bg, fg, accent, Modifier.align(Alignment.BottomCenter))
            val s = sel
            if (s != null && !settings) {
                SelectionBar2(bg, fg, { k -> addEpub(s, k, "") }, { noteFor = s }, { wiki(ctx, s.text) },
                    { defText = s.text }, { sel = null; clearKey += 1 }, Modifier.align(Alignment.BottomCenter))
            }
            val ps = pdfSel
            if (ps != null && !settings && book.format != "epub") {
                SelectionBar2(bg, fg, { k -> addPdf(ps, k, "") }, { pdfNote = ps }, { wiki(ctx, ps.text) },
                    { defText = ps.text }, { pdfSel = null }, Modifier.align(Alignment.BottomCenter))
            }
        }
        StatusLine2(progress, label, fg, accent, tm.left)
    }

    val cfgO = androidx.compose.ui.platform.LocalConfiguration.current.orientation
    if (menu) key(cfgO) {
        ReaderMenuSheet(bg, fg, listOf(
            Triple(Icons.Outlined.Info, "Información del libro") { info = true },
            Triple(Icons.Outlined.Headphones, "Leer en voz alta") { tts.show() },
            Triple(Icons.Outlined.Timer, "Temporizador de lectura") { tm.dialog = true },
            Triple(Icons.Outlined.ScreenRotation, "Girar pantalla") {
                val l = act.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
                val n = if (l) "portrait" else "landscape"
                orient = n
                sp.edit().putString("r_orient", n).apply()
            }
        )) { menu = false }
    }
    if (settings) key(cfgO) {
        ReaderSettingsSheet(
            book.format == "epub", rp, orient, align, bg, fg, appBg, appFg,
            { n -> rp = n; saveRp(ctx, n) },
            { o -> orient = o; sp.edit().putString("r_orient", o).apply() },
            { a -> align = a; sp.edit().putString("r_align", a).apply(); jump += 1 },
            { settings = false }
        )
    }
    TimerDialogs(tm)
    TimerFull(tm)
    if (info) InfoSheet(book) { info = false }
    defText?.let { DefineSheet(it) { defText = null } }
    noteFor?.let { i ->
        var t by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { noteFor = null },
            title = { Text("Agregar nota") },
            text = { OutlinedTextField(value = t, onValueChange = { t = it }, label = { Text("Tu nota") }, modifier = Modifier.fillMaxWidth()) },
            confirmButton = { TextButton(onClick = { addEpub(i, "gold", t); noteFor = null }) { Text("Guardar") } },
            dismissButton = { TextButton(onClick = { noteFor = null }) { Text("Cancelar") } }
        )
    }
    pdfNote?.let { i ->
        var t by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { pdfNote = null },
            title = { Text("Agregar nota") },
            text = { OutlinedTextField(value = t, onValueChange = { t = it }, label = { Text("Tu nota") }, modifier = Modifier.fillMaxWidth()) },
            confirmButton = { TextButton(onClick = { addPdf(i, "gold", t); pdfNote = null }) { Text("Guardar") } },
            dismissButton = { TextButton(onClick = { pdfNote = null }) { Text("Cancelar") } }
        )
    }
}
