package com.gusdlcj.amatl

import android.app.Activity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.platform.LocalConfiguration
import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Build
import android.view.WindowManager
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun SliderRow(
    icon: ImageVector, label: String, value: Float, range: ClosedFloatingPointRange<Float>,
    shown: String, accent: Color, fg: Color, onChange: (Float) -> Unit, onDone: () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(20.dp), tint = fg.copy(alpha = 0.8f))
            Spacer(Modifier.width(10.dp))
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            Text(shown, style = MaterialTheme.typography.labelLarge, color = accent)
        }
        Slider(
            value = value, onValueChange = onChange, valueRange = range,
            onValueChangeFinished = onDone,
            colors = SliderDefaults.colors(
                thumbColor = accent, activeTrackColor = accent,
                inactiveTrackColor = fg.copy(alpha = 0.15f)
            )
        )
    }
}

@Composable
fun ReaderPanel2(
    rp: ReaderPrefs, orient: String, bg: Color, fg: Color, appBg: Color, appFg: Color,
    onChange: (ReaderPrefs) -> Unit, onOrient: (String) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val cs = MaterialTheme.colorScheme.copy(onSurface = fg, background = bg, surface = bg)
    var size by remember(rp.size) { mutableStateOf(rp.size.toFloat()) }
    var line by remember(rp.line) { mutableStateOf(rp.line) }
    var margin by remember(rp.margin) { mutableStateOf(rp.margin.toFloat()) }
    val card = fg.copy(alpha = 0.07f)
    MaterialTheme(colorScheme = cs, typography = AmatlTypography) {
        Surface(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = bg, contentColor = fg,
            border = BorderStroke(1.dp, fg.copy(alpha = 0.12f)),
            shadowElevation = 12.dp
        ) {
            Column(
                Modifier.heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.75f).coerceAtMost(460f).dp).verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp).padding(bottom = 16.dp)
            ) {
                Box(Modifier.align(Alignment.CenterHorizontally).padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp).clip(RoundedCornerShape(2.dp))
                    .background(fg.copy(alpha = 0.3f)))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(card).padding(16.dp)) {
                    SliderRow(Icons.Outlined.TextFields, "Tamaño de letra", size, 12f..34f,
                        size.roundToInt().toString(), accent, fg, { size = it },
                        { onChange(rp.copy(size = size.roundToInt())) })
                    SliderRow(Icons.Outlined.FormatLineSpacing, "Interlineado", line, 1.2f..2.4f,
                        "%.1f".format((line * 10).roundToInt() / 10f), accent, fg, { line = it },
                        { onChange(rp.copy(line = (line * 10).roundToInt() / 10f)) })
                    SliderRow(Icons.Outlined.SwapHoriz, "Márgenes", margin, 6f..60f,
                        margin.roundToInt().toString(), accent, fg, { margin = it },
                        { onChange(rp.copy(margin = margin.roundToInt())) })
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(card)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Fuente", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    FontPicker(Modifier.weight(3f), rp.font) { onChange(rp.copy(font = it)) }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(card)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.ScreenRotation, null, Modifier.size(20.dp), tint = fg.copy(alpha = 0.8f))
                    Spacer(Modifier.width(10.dp))
                    Text("Giro", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    Segmented(
                        listOf("auto" to "Sistema", "portrait" to "Vertical", "landscape" to "Horizontal"),
                        orient, onOrient
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(card).padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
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
                                        .border(if (sel) 3.dp else 1.dp,
                                            if (sel) accent else fg.copy(alpha = 0.3f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) { Text("A", color = c.second) }
                                Spacer(Modifier.height(4.dp))
                                Text(l, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                }
            }
        }
    }
}

@Composable
fun ReaderScreen3(book: Book, onBack: () -> Unit) {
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

    fun update(n: ReaderPrefs) {
        rp = n
        saveRp(ctx, n)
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
                EpubView2(book, rp, bg, fg, { p, l -> progress = p; label = l }, { tap() })
            } else {
                PagesView(book, fg, { p, l -> progress = p; label = l }, { tap() })
            }
            if (panel) { Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { panel = false } }.pointerInput(Unit) { detectVerticalDragGestures { _, d -> if (d > 12f) panel = false } }) }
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
                    IconButton(onClick = { val l = act.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE; val n = if (l) "portrait" else "landscape"; orient = n; sp.edit().putString("r_orient", n).apply() }) { Icon(Icons.Outlined.ScreenRotation, "Girar", tint = fg) }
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
        }
        StatusLine(progress, label, fg, accent)
    }
}

@Composable
fun ReaderPanel3(
    epub: Boolean, rp: ReaderPrefs, orient: String, bg: Color, fg: Color, appBg: Color, appFg: Color,
    onChange: (ReaderPrefs) -> Unit, onOrient: (String) -> Unit
) {
    if (epub) {
        ReaderPanel2(rp, orient, bg, fg, appBg, appFg, onChange, onOrient)
    } else {
        val cs = MaterialTheme.colorScheme.copy(onSurface = fg, background = bg, surface = bg)
        val card = fg.copy(alpha = 0.07f)
        MaterialTheme(colorScheme = cs, typography = AmatlTypography) {
            Surface(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = bg, contentColor = fg,
                border = BorderStroke(1.dp, fg.copy(alpha = 0.12f)),
                shadowElevation = 12.dp
            ) {
                Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
                    Box(Modifier.align(Alignment.CenterHorizontally).padding(vertical = 12.dp)
                        .size(width = 36.dp, height = 4.dp).clip(RoundedCornerShape(2.dp))
                        .background(fg.copy(alpha = 0.3f)))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(card).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Info, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("El tamaño de letra, la fuente y los temas solo funcionan en libros EPUB. Los PDF y CBZ son páginas fijas, como una imagen.",
                            style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(card)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.ScreenRotation, null, Modifier.size(20.dp), tint = fg.copy(alpha = 0.8f))
                        Spacer(Modifier.width(10.dp))
                        Text("Giro", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                        Segmented(
                            listOf("auto" to "Sistema", "portrait" to "Vertical", "landscape" to "Horizontal"),
                            orient, onOrient
                        )
                    }
                }
            }
        }
    }
}
