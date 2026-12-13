package com.gusdlcj.amatl

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoSheet(b: Book, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cover = remember(b.id) {
        if (b.hasCover) BitmapFactory.decodeFile(Library.coverFile(ctx, b).path)?.asImageBitmap() else null
    }
    var desc by remember { mutableStateOf(AI2.cached(ctx, b)) }
    var rec by remember { mutableStateOf(AI2.cachedRec(ctx, b)) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    val hasKey = AI.key(ctx).isNotBlank()

    fun gen(force: Boolean) {
        if (busy) return
        busy = true
        err = null
        scope.launch {
            if (desc == null || force) {
                val r = withContext(Dispatchers.IO) { AI2.describe(ctx, b) }
                r.onSuccess { desc = it }
                r.onFailure { err = it.message ?: "Error" }
            }
            if (err == null && (rec == null || force)) {
                val r2 = withContext(Dispatchers.IO) { AI2.recommend(ctx, b) }
                r2.onSuccess { rec = it }
                r2.onFailure { err = it.message ?: "Error" }
            }
            busy = false
        }
    }
    LaunchedEffect(Unit) { if (hasKey && (desc == null || rec == null)) gen(false) }

    ModalBottomSheet(onDismissRequest = onClose, sheetState = state, containerColor = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
                .navigationBarsPadding().padding(bottom = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(96.dp).height(142.dp).clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                    if (cover != null) Image(cover, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    else Icon(Icons.Outlined.MenuBook, null, tint = accent)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(b.title, style = MaterialTheme.typography.titleLarge, maxLines = 4, overflow = TextOverflow.Ellipsis)
                    if (b.author.isNotBlank()) Text(b.author, color = fg.copy(alpha = 0.7f))
                    Spacer(Modifier.height(8.dp))
                    Text(b.format.uppercase(), Modifier.clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.18f)).padding(horizontal = 10.dp, vertical = 4.dp),
                        color = accent, style = MaterialTheme.typography.labelMedium)
                }
            }
            Spacer(Modifier.height(20.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(fg.copy(alpha = 0.07f)).padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AutoAwesome, null, Modifier.size(18.dp), tint = accent)
                    Spacer(Modifier.width(8.dp))
                    Text("DESCRIPCIÓN", style = MaterialTheme.typography.labelLarge, color = fg.copy(alpha = 0.6f))
                }
                Spacer(Modifier.height(10.dp))
                val d = desc
                when {
                    d != null -> Text(d)
                    busy -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(12.dp))
                        Text("Generando con IA...")
                    }
                    !hasKey -> Text("Agrega tu clave en Preferencias, Inteligencia artificial, para ver la descripción y las recomendaciones.",
                        color = fg.copy(alpha = 0.7f))
                    else -> Text("No se pudo generar la descripción.", color = fg.copy(alpha = 0.7f))
                }
            }
            Spacer(Modifier.height(12.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(fg.copy(alpha = 0.07f)).padding(18.dp)) {
                Text("RECOMENDACIONES", style = MaterialTheme.typography.labelLarge, color = fg.copy(alpha = 0.6f))
                Spacer(Modifier.height(10.dp))
                val r = rec
                if (r != null) {
                    r.lines().map { it.trim().trimStart('-', '*', '•', ' ') }.filter { it.isNotBlank() }.forEach {
                        Text(it, Modifier.padding(vertical = 6.dp))
                    }
                } else if (busy) {
                    Text("Buscando recomendaciones...", color = fg.copy(alpha = 0.7f))
                } else {
                    Text("Aún sin recomendaciones.", color = fg.copy(alpha = 0.7f))
                }
            }
            if (err != null && !busy) {
                Spacer(Modifier.height(8.dp))
                Text(err ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (hasKey) {
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { gen(true) }, enabled = !busy) { Text("Regenerar") }
                }
            }
            Text("Generado con IA, puede tener errores.", style = MaterialTheme.typography.bodySmall,
                color = fg.copy(alpha = 0.5f))
        }
    }
}
