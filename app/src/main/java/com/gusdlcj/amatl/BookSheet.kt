package com.gusdlcj.amatl

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookSheet(b: Book, onClose: () -> Unit, onRead: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cover = remember(b.id) {
        if (b.hasCover) BitmapFactory.decodeFile(Library.coverFile(ctx, b).path)?.asImageBitmap() else null
    }
    var desc by remember { mutableStateOf(AI2.cached(ctx, b)) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    val hasKey = AI.key(ctx).isNotBlank()
    val size = remember { Library.bookFile(ctx, b).length() / 1048576.0 }
    val hl = remember { Notes.load(ctx).count { it.bookId == b.id } }

    fun gen() {
        if (busy) return
        busy = true
        err = null
        scope.launch {
            val r = withContext(Dispatchers.IO) { AI2.describe(ctx, b) }
            r.onSuccess { desc = it }
            r.onFailure { err = it.message ?: "Error" }
            busy = false
        }
    }
    LaunchedEffect(Unit) { if (desc == null && hasKey) gen() }

    ModalBottomSheet(
        onDismissRequest = onClose, sheetState = state,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
                .navigationBarsPadding().padding(bottom = 24.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(onClick = onRead, shape = RoundedCornerShape(28.dp)) {
                    Icon(Icons.Outlined.MenuBook, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Leer")
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(84.dp).height(124.dp).clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                    if (cover != null) Image(cover, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    else Icon(Icons.Outlined.MenuBook, null, tint = accent)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(b.title, style = MaterialTheme.typography.titleLarge, maxLines = 3, overflow = TextOverflow.Ellipsis)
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
                when {
                    busy -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(12.dp))
                        Text("Generando con IA...")
                    }
                    desc != null -> {
                        Text(desc ?: "")
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Generada con IA, puede tener errores.", Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.5f))
                            if (hasKey) TextButton(onClick = { gen() }) { Text("Regenerar") }
                        }
                    }
                    !hasKey -> Text("Agrega tu clave de IA en Preferencias, Inteligencia artificial, para generar la descripción de este libro.",
                        color = fg.copy(alpha = 0.7f))
                    else -> Text("No se pudo generar la descripción.", color = fg.copy(alpha = 0.7f))
                }
                if (err != null && !busy) {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(err ?: "", Modifier.weight(1f), color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { gen() }) { Text("Reintentar") }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(fg.copy(alpha = 0.07f)).padding(18.dp)) {
                listOf("Formato" to b.format.uppercase(), "Tamaño" to "%.1f MB".format(size),
                    "Subrayados" to hl.toString()).forEachIndexed { i, (k, v) ->
                    if (i > 0) HorizontalDivider(Modifier.padding(vertical = 10.dp), color = fg.copy(alpha = 0.08f))
                    Row {
                        Text(k, Modifier.weight(1f), color = fg.copy(alpha = 0.6f))
                        Text(v)
                    }
                }
            }
        }
    }
}

@Composable
fun AiScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    var key by remember { mutableStateOf(AI.key(ctx)) }
    var saved by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        AccentHeader("Inteligencia artificial", onBack)
        SectionTitle("Clave de API")
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(28.dp))
            .background(fg.copy(alpha = 0.07f)).padding(20.dp)) {
            Text("Amatl usa tu propia clave de la API de Claude para describir de qué trata cada libro. La clave se guarda solo en este teléfono y se usa solo cuando abres la ficha de un libro.",
                color = fg.copy(alpha = 0.8f))
            Spacer(Modifier.height(8.dp))
            Text("Se envían el título, el autor y un fragmento corto del libro. Cada descripción se genera una vez y queda guardada.",
                style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f))
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = key, onValueChange = { key = it; saved = false },
                label = { Text("Clave de API") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { AI.setKey(ctx, key); saved = true }) { Text("Guardar") }
                OutlinedButton(onClick = { key = ""; AI.setKey(ctx, ""); saved = false }) { Text("Borrar") }
            }
            if (saved) Text("Clave guardada.", Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.primary)
            TextButton(onClick = { openUrl(ctx, "https://console.anthropic.com/") }) { Text("Obtener una clave") }
        }
        Spacer(Modifier.height(32.dp))
    }
}
