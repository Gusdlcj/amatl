package com.gusdlcj.amatl

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DetailHead(b: Book, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val cover = remember(b.id) {
        if (b.hasCover) BitmapFactory.decodeFile(Library.coverFile(ctx, b).path)?.asImageBitmap() else null
    }
    val mb = remember(b.id) { Library.bookFile(ctx, b).length() / 1048576.0 }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("AMATL / BIBLIOTECA / LIBRO", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver", tint = fg) }
        }
        HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = fg.copy(alpha = 0.14f))
        Spacer(Modifier.height(28.dp))
        Box(
            Modifier.fillMaxWidth(0.40f).widthIn(max = 170.dp).aspectRatio(2f / 3f).clip(RoundedCornerShape(4.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            if (cover != null) Image(cover, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else Icon(Icons.Outlined.MenuBook, null, tint = accent)
        }
        Spacer(Modifier.height(24.dp))
        Text(b.title, Modifier.padding(horizontal = 24.dp), fontFamily = Literata, fontSize = 26.sp,
            lineHeight = 32.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, color = fg)
        if (b.author.isNotBlank()) {
            Text(b.author, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.titleMedium,
                color = fg.copy(alpha = 0.7f))
        }
        Text(b.format.uppercase() + " · " + "%.1f MB".format(mb), Modifier.padding(top = 14.dp),
            style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
    }
}

@Composable
fun BookDetail(b: Book, onBack: () -> Unit, onRead: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val prog = remember(b.id) { sp.getFloat("prog_" + b.id, 0f) }
    var desc by remember(b.id) { mutableStateOf(AI2.cached(ctx, b)) }
    var rec by remember(b.id) { mutableStateOf(AI2.cachedRec(ctx, b)) }
    var busy by remember(b.id) { mutableStateOf(false) }
    var err by remember(b.id) { mutableStateOf<String?>(null) }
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
    LaunchedEffect(b.id) { if (hasKey && (desc == null || rec == null)) gen(false) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        DetailHead(b, onBack)
        Spacer(Modifier.height(28.dp))
        HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = fg.copy(alpha = 0.14f))
        Row(
            Modifier.fillMaxWidth().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onRead() }
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(if (prog > 0.001f) "Continuar leyendo" else "Comenzar a leer",
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (prog > 0.001f) Text((prog * 100).toInt().toString() + "% leído",
                    style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
            }
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = accent)
        }
        HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = fg.copy(alpha = 0.14f))
        Column(Modifier.padding(horizontal = 20.dp, vertical = 28.dp)) {
            Text("SOBRE ESTA OBRA", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp,
                color = fg.copy(alpha = 0.6f))
            Spacer(Modifier.height(10.dp))
            Text("Descripción", style = MaterialTheme.typography.headlineSmall, color = fg)
            Spacer(Modifier.height(12.dp))
            val d = desc
            when {
                d != null -> Text(d, fontFamily = Literata, fontSize = 17.sp, lineHeight = 28.sp, color = fg)
                busy -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Generando con IA...", color = fg.copy(alpha = 0.7f))
                }
                !hasKey -> Text("Agrega tu clave en Ajustes, Inteligencia artificial, para ver la descripción y las recomendaciones.",
                    color = fg.copy(alpha = 0.7f))
                else -> Text("No se pudo generar la descripción.", color = fg.copy(alpha = 0.7f))
            }
            val r = rec
            if (r != null) {
                Spacer(Modifier.height(32.dp))
                Text("SI TE GUSTÓ ESTA LECTURA", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp,
                    color = fg.copy(alpha = 0.6f))
                r.lines().map { it.trim().trimStart('-', '*', '•', ' ') }.filter { it.isNotBlank() }.forEach {
                    HorizontalDivider(Modifier.padding(top = 12.dp), color = fg.copy(alpha = 0.1f))
                    Text(it, Modifier.padding(top = 12.dp), color = fg)
                }
            }
            if (err != null && !busy) {
                Text(err ?: "", Modifier.padding(top = 16.dp), color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }
            if (hasKey) {
                TextButton(onClick = { gen(true) }, enabled = !busy, modifier = Modifier.padding(top = 12.dp)) {
                    Text("Regenerar")
                }
            }
            Spacer(Modifier.height(28.dp))
            HorizontalDivider(color = fg.copy(alpha = 0.14f))
            Spacer(Modifier.height(20.dp))
            Text("INFORMACIÓN", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
            listOf("Formato" to b.format.uppercase(), "Tamaño" to "%.1f MB".format(Library.bookFile(ctx, b).length() / 1048576.0), "Subrayados" to Notes.load(ctx).count { it.bookId == b.id }.toString(), "Progreso" to (prog * 100).toInt().toString() + "%").forEach { (k, v) ->
                Row(Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    Text(k, Modifier.weight(1f), color = fg.copy(alpha = 0.65f))
                    Text(v, fontWeight = FontWeight.SemiBold, color = fg)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Generado con IA, puede tener errores.", style = MaterialTheme.typography.bodySmall,
                color = fg.copy(alpha = 0.5f))
        }
        Spacer(Modifier.height(40.dp))
    }
}
