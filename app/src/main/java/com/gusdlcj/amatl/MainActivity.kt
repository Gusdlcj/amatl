package com.gusdlcj.amatl

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

const val REPO = "https://github.com/Gusdlcj/amatl"
const val AUTHOR = "https://github.com/Gusdlcj"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AmatlApp() }
    }
}

data class Book(val id: String, val title: String, val file: String)

object Library {
    private fun store(c: Context) = File(c.filesDir, "library.json")

    fun load(c: Context): List<Book> {
        val f = store(c)
        if (!f.exists()) return emptyList()
        return try {
            val a = JSONArray(f.readText())
            (0 until a.length()).map {
                val o = a.getJSONObject(it)
                Book(o.getString("id"), o.getString("title"), o.getString("file"))
            }
        } catch (e: Exception) { emptyList() }
    }

    fun save(c: Context, books: List<Book>) {
        val a = JSONArray()
        books.forEach {
            a.put(JSONObject().put("id", it.id).put("title", it.title).put("file", it.file))
        }
        store(c).writeText(a.toString())
    }

    fun import(c: Context, uri: Uri): Book? {
        val name = c.contentResolver.query(uri, null, null, null, null)?.use {
            if (it.moveToFirst()) {
                val i = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (i >= 0) it.getString(i) else null
            } else null
        } ?: "Libro.epub"
        val id = UUID.randomUUID().toString()
        val dir = File(c.filesDir, "books").apply { mkdirs() }
        val out = File(dir, id + ".epub")
        try {
            c.contentResolver.openInputStream(uri)?.use { i ->
                out.outputStream().use { o -> i.copyTo(o) }
            } ?: return null
        } catch (e: Exception) { return null }
        return Book(id, name.substringBeforeLast('.'), out.name)
    }
}

fun openUrl(c: Context, url: String) {
    c.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}

private data class Tab(val label: String, val icon: ImageVector)

@Composable
fun AmatlApp() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", false)) }
    var amoled by remember { mutableStateOf(prefs.getBoolean("amoled", false)) }
    var tab by remember { mutableStateOf(0) }
    var screen by remember { mutableStateOf("main") }
    var books by remember { mutableStateOf(Library.load(ctx)) }

    val accent = if (dark) Color(0xFFE07A5F) else Color(0xFFB23A22)
    val bg = when {
        dark && amoled -> Color.Black
        dark -> Color(0xFF1E1A18)
        else -> Color(0xFFF7F3EC)
    }
    val fg = if (dark) Color(0xFFEFE6D8) else Color(0xFF2B2623)
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val scheme = base.copy(
        primary = accent, background = bg, surface = bg,
        onBackground = fg, onSurface = fg
    )
    val tabs = listOf(
        Tab("Biblioteca", Icons.Outlined.LocalLibrary),
        Tab("Lectura", Icons.Outlined.MenuBook),
        Tab("Notas", Icons.Outlined.EditNote),
        Tab("Perfil", Icons.Outlined.Person)
    )

    BackHandler(enabled = screen != "main") {
        screen = if (screen == "settings") "main" else "settings"
    }

    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            containerColor = bg,
            bottomBar = {
                if (screen == "main") {
                    NavigationBar(containerColor = bg) {
                        tabs.forEachIndexed { i, t ->
                            NavigationBarItem(
                                selected = tab == i,
                                onClick = { tab = i },
                                icon = { Icon(t.icon, contentDescription = t.label) },
                                label = { Text(t.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = accent,
                                    selectedTextColor = accent,
                                    indicatorColor = accent.copy(alpha = 0.15f),
                                    unselectedIconColor = fg.copy(alpha = 0.6f),
                                    unselectedTextColor = fg.copy(alpha = 0.6f)
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                Crossfade(
                    targetState = if (screen == "main") "main:" + tab else screen,
                    label = "nav"
                ) { key ->
                    when (key) {
                        "main:0" -> LibraryScreen(books) { uri ->
                            Library.import(ctx, uri)?.let { b ->
                                books = books + b
                                Library.save(ctx, books)
                            }
                        }
                        "main:3" -> ProfileScreen(books.size) { screen = "settings" }
                        "settings" -> SettingsScreen({ screen = "main" }) { screen = it }
                        "appearance" -> AppearanceScreen(
                            dark, { dark = it; prefs.edit().putBoolean("dark", it).apply() },
                            amoled, { amoled = it; prefs.edit().putBoolean("amoled", it).apply() }
                        ) { screen = "settings" }
                        "about" -> AboutScreen { screen = "settings" }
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

@Composable
fun LibraryScreen(books: List<Book>, onImport: (Uri) -> Unit) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImport(uri)
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(24.dp))
            Text("amatl", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(16.dp))
            Text("Mi estante", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
            if (books.isEmpty()) {
                Text("Aún no tienes libros. Toca + para importar un EPUB.")
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(books, key = { it.id }) { BookCard(it) }
                }
            }
        }
        FloatingActionButton(
            onClick = { picker.launch(arrayOf("*/*")) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ) { Icon(Icons.Outlined.Add, "Importar libro") }
    }
}

@Composable
fun BookCard(book: Book) {
    Box(
        Modifier.fillMaxWidth().aspectRatio(0.68f)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
            .padding(14.dp)
    ) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Outlined.MenuBook, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(book.title, maxLines = 4, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun ProfileScreen(bookCount: Int, onSettings: () -> Unit) {
    Column(Modifier.padding(24.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Perfil", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            IconButton(onClick = onSettings) { Icon(Icons.Outlined.Settings, "Ajustes") }
        }
        Spacer(Modifier.height(24.dp))
        Text("Usuario", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))
        Text(bookCount.toString(), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text("Libros en tu biblioteca")
    }
}

@Composable
fun SettingRow(icon: ImageVector, title: String, subtitle: String, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 24.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, Modifier.size(28.dp))
        Spacer(Modifier.width(24.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        }
    }
}
EOFcat >> app/src/main/java/com/gusdlcj/amatl/MainActivity.kt <<'EOF'

@Composable
fun SettingsScreen(onBack: () -> Unit, go: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopBar("Ajustes", onBack)
        SettingRow(Icons.Outlined.Palette, "Apariencia",
            "Tema, modo AMOLED e icono de la app.") { go("appearance") }
        SettingRow(Icons.Outlined.AutoStories, "Lectura",
            "Fuente, interlineado y márgenes. (Próximamente)")
        SettingRow(Icons.Outlined.Translate, "Diccionario con IA",
            "Define palabras al mantenerlas pulsadas. (Próximamente)")
        SettingRow(Icons.Outlined.Timer, "Temporizador",
            "Sesiones de lectura y rachas. (Próximamente)")
        SettingRow(Icons.Outlined.Info, "Acerca de",
            "Amatl 0.1.0, toca para más info.") { go("about") }
    }
}

@Composable
fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        }
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

@Composable
fun AppearanceScreen(dark: Boolean, onDark: (Boolean) -> Unit, amoled: Boolean, onAmoled: (Boolean) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopBar("Apariencia", onBack)
        SwitchRow("Modo oscuro", "Cacao oscuro con texto en crema.", dark, onDark)
        SwitchRow("Modo AMOLED", "Negro puro. Requiere modo oscuro.", amoled, onAmoled, enabled = dark)
        SettingRow(Icons.Outlined.Apps, "Icono de la app", "6 variantes del logo. (Próximamente)")
    }
}

@Composable
fun RowScope.ActionTile(icon: ImageVector, label: String, url: String) {
    val ctx = LocalContext.current
    Column(
        Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
            .clickable { openUrl(ctx, url) }
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null)
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val accent = MaterialTheme.colorScheme.primary
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth()) { TopBar("Acerca de", onBack) }
        Spacer(Modifier.height(16.dp))
        Box(Modifier.size(120.dp).clip(CircleShape).background(accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.MenuBook, null, Modifier.size(64.dp), tint = accent)
        }
        Spacer(Modifier.height(20.dp))
        Text("Amatl", style = MaterialTheme.typography.headlineLarge)
        Text("Lee con calma. Subraya lo que importa.", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        Surface(shape = RoundedCornerShape(50), color = accent.copy(alpha = 0.15f)) {
            Text("Versión 0.1.0", Modifier.padding(horizontal = 20.dp, vertical = 10.dp), color = accent)
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionTile(Icons.Outlined.History, "Cambios", REPO + "/releases")
            ActionTile(Icons.Outlined.Code, "GitHub", REPO)
            ActionTile(Icons.Outlined.BugReport, "Reportar", REPO + "/issues")
            ActionTile(Icons.Outlined.Description, "Licencia", REPO + "/blob/main/LICENSE")
        }
        Spacer(Modifier.height(24.dp))
        Text("Autor", Modifier.align(Alignment.Start).padding(horizontal = 24.dp),
            style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Surface(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
        ) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(80.dp).clip(CircleShape).background(accent),
                    contentAlignment = Alignment.Center) {
                    Text("G", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                }
                Spacer(Modifier.height(12.dp))
                Text("Gusdlcj", style = MaterialTheme.typography.titleLarge)
                Text("Desarrollador principal")
                Spacer(Modifier.height(16.dp))
                FilledTonalButton(onClick = { openUrl(ctx, AUTHOR) }) {
                    Icon(Icons.Outlined.Code, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Ver mi GitHub")
                }
            }
        }
        Spacer(Modifier.height(32.dp))
        Text("Código abierto · Licencia MIT", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(32.dp))
    }
}
