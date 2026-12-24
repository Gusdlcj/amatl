package com.gusdlcj.amatl

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

const val REPO = "https://github.com/Gusdlcj/amatl"
const val AUTHOR = "https://github.com/Gusdlcj"

class MainActivity : ComponentActivity() {
    override fun onPause() { super.onPause(); TIMER.pause() }
    override fun onResume() { super.onResume(); TIMER.resume(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        StoreWarm.warm(applicationContext)
        SecureKey.purgeOthers(applicationContext, PROVS.map { it.id }.toSet())
        AI.key(applicationContext)
        setContent { AmatlApp() }
    }
}

fun openUrl(c: Context, url: String) {
    c.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}

private data class Tab(val label: String, val icon: ImageVector)

@Composable
private fun FloatingNav(tabs: List<Tab>, selected: Int, onSelect: (Int) -> Unit, accent: Color, fg: Color, bg: Color) {
    val shape = RoundedCornerShape(6.dp)
    Box(Modifier.fillMaxWidth().background(bg).navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(
            Modifier.fillMaxWidth().shadow(6.dp, shape).clip(shape).background(bg)
                .border(1.dp, fg.copy(alpha = 0.14f), shape).padding(6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tabs.forEachIndexed { i, t ->
                val sel = i == selected
                val fill by animateColorAsState(
                    if (sel) accent.copy(alpha = 0.16f) else Color.Transparent, label = "tabfill")
                val tint = if (sel) accent else fg.copy(alpha = 0.65f)
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(26.dp)).background(fill)
                        .clickable { onSelect(i) }.padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(t.icon, t.label, tint = tint)
                    Text(t.label, color = tint, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun AmatlApp() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    var mode by remember { mutableStateOf(prefs.getString("theme", "light") ?: "light") }
    var amoled by remember { mutableStateOf(prefs.getBoolean("amoled", false)) }
    var accentKey by remember { mutableStateOf(prefs.getString("accent", "gold") ?: "gold") }
    var tab by remember { mutableStateOf(0) }
    var screen by remember { mutableStateOf("main") }
    var reading by remember { mutableStateOf<Book?>(null) }
    var sheetBook by remember { mutableStateOf<Book?>(null) }
    var whatFrom by remember { mutableStateOf("about") }
    var books by remember { mutableStateOf(Library.load(ctx)) }

    val sysDark = isSystemInDarkTheme()
    val dark = when (mode) { "dark" -> true; "light" -> false; else -> sysDark }
    val accent = accentOf(accentKey).let { if (dark) it.dark else it.light }
    val bg = when {
        dark && amoled -> Color.Black
        dark -> Color(0xFF211F1B)
        else -> Color(0xFFF3EBDD)
    }
    val fg = if (dark) Color(0xFFEEE4D2) else Color(0xFF292722)
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val scheme = base.copy(
        primary = accent, onPrimary = (if (accent.luminance() > 0.2f) Color(0xFF292722) else Color.White), background = bg, surface = bg,
        onBackground = fg, onSurface = fg
    )

    val act = ctx as Activity
    SideEffect {
        val w = act.window
        WindowCompat.setDecorFitsSystemWindows(w, false)
        w.statusBarColor = android.graphics.Color.TRANSPARENT
        w.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= 29) w.isNavigationBarContrastEnforced = false
        val c = WindowCompat.getInsetsController(w, w.decorView)
        c.isAppearanceLightStatusBars = !dark
        c.isAppearanceLightNavigationBars = !dark
    }

    val tabs = listOf(
        Tab("Inicio", Icons.Outlined.Home),
        Tab("Biblioteca", Icons.Outlined.MenuBook),
        Tab("Libros", Icons.Outlined.CloudDownload),
        Tab("Notas", Icons.Outlined.Bookmark),
        Tab("Temporizador", Icons.Outlined.Timer),
        Tab("Perfil", Icons.Outlined.Person)
    )

    BackHandler(enabled = screen != "main") {
        screen = when (screen) {
            "appearance", "about", "support", "ai", "dict", "reading", "timer", "folders" -> "settings"
            "editprofile", "medals", "history" -> "profile"
            "profile" -> "main"
            "settings" -> "profile"
            "whatis" -> whatFrom
            else -> "main"
        }
    }

    MaterialTheme(colorScheme = scheme, typography = AmatlTypography) {
        Scaffold(
            containerColor = bg,
            bottomBar = {
                if (screen == "main" || screen == "profile") {
                    AmatlNav2(tabs.map { it.icon }, tabs.map { it.label }, if (screen == "profile") 5 else tab, { i -> if (i == 5) screen = "profile" else { tab = i; screen = "main" } }, accent, fg, bg)
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                if (screen != "reader" && screen != "whatis") LeafBackdrop()
                Crossfade(
                    targetState = if (screen == "main") "main:" + tab else screen,
                    animationSpec = androidx.compose.animation.core.tween(160),
                    label = "nav"
                ) { key ->
                    when (key) {
                        "main:0" -> LibraryScreen3(
                            books,
                            { screen = "scan" },
                            { b -> sheetBook = b; screen = "book" },
                            onIdentity = { whatFrom = "main"; screen = "whatis" }
                        ) { b ->
                            Library.delete(ctx, b)
                            books = books.filter { it.id != b.id }
                            Library.save(ctx, books)
                        }
                        "main:3" -> NotesScreen3(books) { b, n -> openNote(ctx, b, n); reading = b; screen = "reader" }
                        "main:1" -> LibraryTab(books, { screen = "scan" }, { b -> sheetBook = b; screen = "book" }) { b -> Library.delete(ctx, b); books = books.filter { it.id != b.id }; Library.save(ctx, books) }
                        "main:4" -> TimerTab()
                        "main:2" -> StoreScreen2(books, { b -> books = books + b; Library.save(ctx, books) }) { b -> reading = b; screen = "reader" }
                        "profile" -> ProfileScreen6(books, { screen = "settings" }, { screen = "editprofile" }, { screen = "medals" }, { screen = "history" })
                        "reader" -> {
                            val b = reading
                            if (b != null) ReaderScreen5(b) { screen = "main" }
                        }
                        "scan" -> ScanScreen3({ screen = "main" }) { picked ->
                            scope.launch {
                                val added = withContext(Dispatchers.IO) {
                                    picked.mapNotNull { Library.add(ctx, File(it.path)) }
                                }
                                books = books + added
                                Library.save(ctx, books)
                                screen = "main"
                            }
                        }
                        "settings" -> SettingsScreen4({ screen = "profile" }) { screen = it }
                        "appearance" -> AppearanceScreen3(accentKey, { accentKey = it; prefs.edit().putString("accent", it).apply() },
                            mode, { mode = it; prefs.edit().putString("theme", it).apply() },
                            dark,
                            amoled, { amoled = it; prefs.edit().putBoolean("amoled", it).apply() }
                        ) { screen = "settings" }
                        "support" -> SupportScreen { screen = "settings" }
                        "medals" -> MedalsScreen2(books) { screen = "profile" }
                        "editprofile" -> EditProfileScreen2 { screen = "profile" }
                        "history" -> HistoryScreen2 { screen = "profile" }
                        "dict" -> DictScreen2 { screen = "settings" }
                        "reading" -> ReadSettings { screen = "settings" }
                        "timer" -> TimerSettings { screen = "settings" }
                        "folders" -> FolderSettings2 { screen = "settings" }
                        "book" -> { val b = sheetBook; if (b != null) BookDetail(b, { screen = "main" }) { reading = b; screen = "reader" } }
                        "ai" -> AiScreen3 { screen = "settings" }
                        "whatis" -> WhatIsAmatl { screen = whatFrom }
                        "about" -> AboutScreen2({ screen = "settings" }) { whatFrom = "about"; screen = "whatis" }
                        else -> Placeholder(tabs[tab].label)
                    }
                }
            }
        }
    }
}

@Composable
fun Placeholder(title: String) {
    Column(Modifier.padding(24.dp)) {
        Text("amatl", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text("Próximamente", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun TopBar(title: String, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver") }
        Text(title, style = MaterialTheme.typography.titleLarge)
    }
}
