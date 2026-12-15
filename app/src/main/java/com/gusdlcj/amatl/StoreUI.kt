package com.gusdlcj.amatl

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun GCover(u: String, mod: Modifier) {
    val a = MaterialTheme.colorScheme.primary
    val bmp by produceState<Bitmap?>(null, u) { value = withContext(Dispatchers.IO) { Store.cover(u) } }
    Box(mod.clip(RoundedCornerShape(10.dp)).background(a.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
        val b = bmp
        if (b != null) Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Icon(Icons.Outlined.MenuBook, null, tint = a)
    }
}

@Composable
fun StoreRow(g: GBook, book: Book?, loading: Boolean, onGet: () -> Unit, onRead: (Book) -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(fg.copy(alpha = 0.07f)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GCover(g.cover, Modifier.width(64.dp).height(94.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(g.title, maxLines = 3, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
            if (g.author.isNotBlank()) {
                Text(g.author + " · " + g.lang.uppercase(), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.7f))
            }
        }
        Spacer(Modifier.width(8.dp))
        if (book != null) {
            FilledTonalButton(onClick = { onRead(book) }) { Text("Leer") }
        } else if (loading) {
            CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
        } else {
            IconButton(onClick = onGet) { Icon(Icons.Outlined.Download, "Descargar", tint = accent) }
        }
    }
}

@Composable
fun StoreScreen(books: List<Book>, onAdded: (Book) -> Unit, onRead: (Book) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    Store.dir = ctx.cacheDir
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val langs = listOf("es", "en", "")
    var q by remember { mutableStateOf("") }
    var li by remember { mutableStateOf(0) }
    var list by remember { mutableStateOf<List<GBook>>(emptyList()) }
    var next by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(true) }
    var err by remember { mutableStateOf("") }
    var getting by remember { mutableStateOf(setOf<Int>()) }
    var mine by remember { mutableStateOf(mapOf<Int, Book>()) }

    LaunchedEffect(q, li) {
        if (q.isNotBlank()) delay(450)
        busy = true
        err = ""
        list = emptyList()
        next = null
        try {
            val p = withContext(Dispatchers.IO) { Store.fetch(Store.url(q, langs[li])) }
            list = p.items
            next = p.next
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            list = emptyList()
            next = null
            err = "La tienda no respondió (puede estar lenta). Cambia de pestaña para reintentar."
        }
        busy = false
    }

    fun more() {
        val n = next ?: return
        if (busy) return
        busy = true
        scope.launch {
            try {
                val p = withContext(Dispatchers.IO) { Store.fetch(n) }
                list = list + p.items
                next = p.next
            } catch (e: Exception) {
                err = "No se pudo cargar más."
            }
            busy = false
        }
    }

    fun bookOf(g: GBook): Book? {
        mine[g.id]?.let { return it }
        val bid = sp.getString("gut_" + g.id, null) ?: return null
        return books.firstOrNull { it.id == bid }
    }

    fun get(g: GBook) {
        if (g.id in getting) return
        getting = getting + g.id
        scope.launch {
            val f = withContext(Dispatchers.IO) { Store.download(ctx, g) }
            val b = if (f == null) null else withContext(Dispatchers.IO) {
                val r = Library.add(ctx, f)
                f.delete()
                r
            }
            if (b != null) {
                sp.edit().putString("gut_" + g.id, b.id).apply()
                mine = mine + (g.id to b)
                onAdded(b)
            } else {
                err = "No se pudo descargar «" + g.title + "»."
            }
            getting = getting - g.id
        }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Libros", Modifier.padding(start = 4.dp, top = 24.dp),
                    style = MaterialTheme.typography.headlineMedium, color = accent)
                Text("Descarga gratis desde Project Gutenberg", Modifier.padding(start = 4.dp, bottom = 12.dp),
                    color = fg.copy(alpha = 0.7f))
                TextField(
                    value = q, onValueChange = { q = it }, singleLine = true,
                    placeholder = { Text("Buscar título o autor") },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    shape = RoundedCornerShape(28.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = fg.copy(alpha = 0.07f),
                        unfocusedContainerColor = fg.copy(alpha = 0.07f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                PillTabs(listOf("Español", "Inglés", "Todos"), li) { li = it }
            }
        }
        items(list, key = { it.id }) { g -> StoreRow(g, bookOf(g), g.id in getting, { get(g) }, onRead) }
        item {
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                if (busy) CircularProgressIndicator()
                else if (err.isNotEmpty()) Text(err, color = MaterialTheme.colorScheme.error)
                else if (list.isEmpty()) Text("Sin resultados.", color = fg.copy(alpha = 0.7f))
                else if (next != null) TextButton(onClick = { more() }) { Text("Cargar más") }
            }
        }
    }
}
