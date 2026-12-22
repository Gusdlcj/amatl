package com.gusdlcj.amatl

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun GCover2(u: String, mod: Modifier) {
    val a = MaterialTheme.colorScheme.primary
    val bmp by produceState<Bitmap?>(null, u) { value = withContext(Dispatchers.IO) { Store.cover(u) } }
    Box(mod.clip(RoundedCornerShape(3.dp)).background(a.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
        val b = bmp
        if (b != null) Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else if (u.isEmpty()) Icon(Icons.Outlined.MenuBook, null, tint = a) else Box(Modifier.fillMaxSize().shimmer())
    }
}

@Composable
fun StoreLine(g: GBook, book: Book?, loading: Boolean, onGet: () -> Unit, onRead: (Book) -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    Row(Modifier.fillMaxWidth().padding(vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
        GCover2(g.cover, Modifier.width(62.dp).height(93.dp))
        Spacer(Modifier.width(20.dp))
        Column(Modifier.weight(1f)) {
            Text(g.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            val sub = (if (g.author.isNotBlank()) g.author + " · " else "") + g.lang.uppercase()
            Text(sub, maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
        }
        Spacer(Modifier.width(8.dp))
        if (book != null) {
            Row(Modifier.clickable { onRead(book) }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Check, null, Modifier.size(18.dp), tint = accent)
                Spacer(Modifier.width(6.dp))
                Text("Leer", color = accent, fontWeight = FontWeight.SemiBold)
            }
        } else if (loading) {
            CircularProgressIndicator(Modifier.size(22.dp).padding(2.dp), strokeWidth = 2.dp, color = accent)
        } else {
            IconButton(onClick = onGet) { Icon(Icons.Outlined.Download, "Descargar", tint = fg) }
        }
    }
}

@Composable
fun StoreScreen2(books: List<Book>, onAdded: (Book) -> Unit, onRead: (Book) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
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
        Store.dir = ctx.cacheDir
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
            err = "La tienda no respondió. Cambia de pestaña para reintentar."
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

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 48.dp)) {
        item {
            Column {
                Text("Libros", Modifier.padding(top = 28.dp), fontFamily = Literata, fontSize = 34.sp, color = fg)
                Text("Descarga gratis desde Project Gutenberg", Modifier.padding(top = 4.dp), color = fg.copy(alpha = 0.65f))
                Box(Modifier.fillMaxWidth().padding(top = 22.dp)) {
                    if (q.isEmpty()) Text("Buscar título o autor", color = fg.copy(alpha = 0.5f), fontSize = 18.sp)
                    BasicTextField(
                        value = q, onValueChange = { q = it }, singleLine = true,
                        textStyle = TextStyle(color = fg, fontSize = 18.sp), cursorBrush = SolidColor(accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                HorizontalDivider(Modifier.padding(top = 8.dp, bottom = 20.dp), color = fg.copy(alpha = 0.3f))
                FilterRow(listOf("Español", "Inglés", "Todos"), li) { li = it }
                HorizontalDivider(Modifier.padding(top = 14.dp), color = fg.copy(alpha = 0.14f))
            }
        }
        items(list, key = { it.id }) { g ->
            Column {
                StoreLine(g, bookOf(g), g.id in getting, { get(g) }, onRead)
                HorizontalDivider(color = fg.copy(alpha = 0.1f))
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                if (busy) { if (list.isEmpty()) SkeletonList() else CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp) }
                else if (err.isNotEmpty()) Text(err, color = MaterialTheme.colorScheme.error)
                else if (list.isEmpty()) Text("Sin resultados.", color = fg.copy(alpha = 0.65f))
                else if (next != null) TextButton(onClick = { more() }) { Text("Cargar más") }
            }
        }
    }
}
