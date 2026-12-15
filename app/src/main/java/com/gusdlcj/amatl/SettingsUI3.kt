package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AccentHeader(title: String, onBack: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Box(
            Modifier.size(52.dp).clip(CircleShape).background(fg.copy(alpha = 0.08f))
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver") }
        Spacer(Modifier.height(36.dp))
        Text(title, Modifier.padding(horizontal = 4.dp), style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun SectionTitle(t: String) {
    Text(t, Modifier.padding(start = 28.dp, top = 20.dp, bottom = 8.dp),
        style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
}

@Composable
fun GoldBadge(icon: ImageVector) {
    val a = MaterialTheme.colorScheme.primary
    Box(Modifier.size(52.dp).clip(RoundedCornerShape(18.dp)).background(a.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center) { Icon(icon, null, tint = a) }
}

@Composable
fun PrefRow(icon: ImageVector, title: String, subtitle: String, soon: Boolean, onClick: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    Row(
        Modifier.fillMaxWidth().clickable(enabled = !soon, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GoldBadge(icon)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.7f))
        }
        if (soon) Text("Pronto", style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.5f))
        else Icon(Icons.Outlined.ChevronRight, null, tint = fg.copy(alpha = 0.6f))
    }
}

private data class PItem(val icon: ImageVector, val title: String, val sub: String, val key: String?)
private data class PSec(val name: String, val items: List<PItem>)

@Composable
fun SettingsScreen3(onBack: () -> Unit, go: (String) -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val secs = listOf(
        PSec("Interfaz y apariencia", listOf(
            PItem(Icons.Outlined.Person, "Perfil", "Estadísticas, medallas e historial", "profile"),
            PItem(Icons.Outlined.Palette, "Apariencia", "Tema, color de acento y AMOLED", "appearance"))),
        PSec("Lectura", listOf(
            PItem(Icons.Outlined.AutoStories, "Libros y lectura", "Fuente, interlineado y márgenes", "reading"),
            PItem(Icons.Outlined.Translate, "Diccionario", "En línea y sin conexión (StarDict)", "dict"),
            PItem(Icons.Outlined.Timer, "Temporizador", "Sesiones de lectura y rachas", "timer"),
            PItem(Icons.Outlined.AutoAwesome, "Inteligencia artificial", "Proveedor, modelo y clave de API", "ai"))),
        PSec("Biblioteca", listOf(
            PItem(Icons.Outlined.LocalLibrary, "Carpetas y filtros", "Rutas de búsqueda y archivos ignorados", "folders"))),
        PSec("Información", listOf(
            PItem(Icons.Outlined.Favorite, "Apoyo", "Comparte, da una estrella o invítame un café", "support"),
            PItem(Icons.Outlined.Info, "Acerca de", "Amatl 0.1.0, autor y código abierto", "about")))
    )
    var q by remember { mutableStateOf("") }
    val shown = secs.map { s ->
        PSec(s.name, s.items.filter { it.title.contains(q, true) || it.sub.contains(q, true) })
    }.filter { it.items.isNotEmpty() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        AccentHeader("Preferencias", onBack)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(30.dp)).background(fg.copy(alpha = 0.07f))
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Box(Modifier.weight(1f)) {
                if (q.isEmpty()) Text("Buscar ajustes...", color = fg.copy(alpha = 0.5f))
                BasicTextField(
                    value = q, onValueChange = { q = it }, singleLine = true,
                    textStyle = TextStyle(color = fg, fontSize = 16.sp),
                    cursorBrush = SolidColor(fg), modifier = Modifier.fillMaxWidth()
                )
            }
        }
        shown.forEach { s ->
            SectionTitle(s.name)
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(28.dp)).background(fg.copy(alpha = 0.07f))
            ) {
                s.items.forEachIndexed { i, p ->
                    if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = fg.copy(alpha = 0.08f))
                    PrefRow(p.icon, p.title, p.sub, p.key == null) { p.key?.let(go) }
                }
            }
        }
        if (shown.isEmpty()) Text("Sin resultados", Modifier.padding(24.dp), color = fg.copy(alpha = 0.6f))
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
fun AppearanceScreen2(
    accentKey: String, onAccent: (String) -> Unit, mode: String, onMode: (String) -> Unit,
    dark: Boolean, amoled: Boolean, onAmoled: (Boolean) -> Unit, onBack: () -> Unit
) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val onAcc = if (accent.luminance() > 0.4f) Color(0xFF1E1A10) else Color.White
    val card = fg.copy(alpha = 0.07f)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        AccentHeader("Apariencia", onBack)
        SectionTitle("Tema")
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(28.dp)).background(card).padding(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("dark" to "Oscuro", "light" to "Claro", "system" to "Sistema").forEach { (k, l) ->
                    val sel = mode == k
                    Row(
                        Modifier.weight(1f).height(56.dp).clip(RoundedCornerShape(28.dp))
                            .background(if (sel) accent else fg.copy(alpha = 0.08f))
                            .clickable { onMode(k) },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (sel) {
                            Icon(Icons.Outlined.Check, null, Modifier.size(18.dp), tint = onAcc)
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(l, color = if (sel) onAcc else fg, maxLines = 1)
                    }
                }
            }
        }
        SectionTitle("Color de acento")
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(28.dp))
                .background(card).horizontalScroll(rememberScrollState()).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ACCENTS.forEach { a ->
                val c = if (dark) a.dark else a.light
                val sel = a.key == accentKey
                Column(Modifier.clickable { onAccent(a.key) }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(52.dp).clip(CircleShape).background(c)
                            .then(if (sel) Modifier.border(3.dp, fg, CircleShape) else Modifier),
                        contentAlignment = Alignment.Center
                    ) {
                        if (sel) Icon(Icons.Outlined.Check, null,
                            tint = if (c.luminance() > 0.4f) Color(0xFF1E1A10) else Color.White)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(a.name, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        SectionTitle("Fondo")
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(28.dp))
                .background(card).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Modo negro AMOLED", style = MaterialTheme.typography.titleMedium)
                Text("Usar fondo negro puro para temas oscuros", style = MaterialTheme.typography.bodyMedium,
                    color = fg.copy(alpha = 0.7f))
            }
            Switch(checked = amoled, onCheckedChange = onAmoled, enabled = dark)
        }
        SectionTitle("Icono")
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(28.dp)).background(card)) {
            PrefRow(Icons.Outlined.Apps, "Icono de la app", "6 variantes del logo", true) { }
        }
        Spacer(Modifier.height(32.dp))
    }
}
