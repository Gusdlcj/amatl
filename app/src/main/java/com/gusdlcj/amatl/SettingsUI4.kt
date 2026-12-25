package com.gusdlcj.amatl

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class SItem4(val icon: ImageVector, val title: String, val sub: String, val key: String)
private data class SSec4(val name: String, val items: List<SItem4>)

@Composable
fun SettingsScreen4(onBack: () -> Unit, go: (String) -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    var q by remember { mutableStateOf("") }
    val secs = listOf(
        SSec4("PERSONALIZACIÓN", listOf(
            SItem4(Icons.Outlined.Palette, "Apariencia", "Modo claro u oscuro, color de la app y fondo", "appearance"),
            SItem4(Icons.Outlined.AutoStories, "Libros y lectura", "Tamaño de letra, fuente, tema de lectura y giro de pantalla", "reading"))),
        SSec4("HERRAMIENTAS", listOf(
            SItem4(Icons.Outlined.Timer, "Temporizador", "Duraciones rápidas, aviso al terminar y meta diaria de lectura", "timer"),
            SItem4(Icons.Outlined.Notifications, "Recordatorio de racha", "Un aviso diario para leer, con una frase", "reminder"),
            SItem4(Icons.Outlined.Translate, "Diccionario", "Define palabras al mantener pulsado un texto, con o sin internet", "dict"),
            SItem4(Icons.Outlined.AutoAwesome, "Inteligencia artificial", "Descripciones y recomendaciones de tus libros con Gemini", "ai"),
            SItem4(Icons.Outlined.LocalLibrary, "Carpetas y filtros", "Qué archivos busca Amatl y qué carpetas debe ignorar", "folders"))),
        SSec4("INFORMACIÓN", listOf(
            SItem4(Icons.Outlined.Favorite, "Apoyo", "Comparte o reporta un problema", "support"),
            SItem4(Icons.Outlined.Info, "Acerca de", "Amatl, autor y código abierto", "about")))
    )
    val shown = secs.map { s ->
        SSec4(s.name, s.items.filter { it.title.contains(q, true) || it.sub.contains(q, true) })
    }.filter { it.items.isNotEmpty() }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Text("Ajustes", Modifier.padding(top = 28.dp), fontFamily = Literata, fontSize = 34.sp, color = fg)
        Text("Personaliza tu biblioteca.", Modifier.padding(top = 4.dp), color = fg.copy(alpha = 0.65f))
        Box(Modifier.fillMaxWidth().padding(top = 22.dp)) {
            if (q.isEmpty()) Text("Buscar ajustes", color = fg.copy(alpha = 0.5f), fontSize = 18.sp)
            BasicTextField(
                value = q, onValueChange = { q = it }, singleLine = true,
                textStyle = TextStyle(color = fg, fontSize = 18.sp), cursorBrush = SolidColor(accent),
                modifier = Modifier.fillMaxWidth()
            )
        }
        HorizontalDivider(Modifier.padding(top = 8.dp), color = fg.copy(alpha = 0.3f))
        shown.forEach { s ->
            Text(s.name, Modifier.padding(top = 28.dp, bottom = 6.dp), style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
            HorizontalDivider(color = fg.copy(alpha = 0.14f))
            s.items.forEach { p ->
                Row(
                    Modifier.fillMaxWidth().clickable(
                        interactionSource = remember { MutableInteractionSource() }, indication = null
                    ) { go(p.key) }.padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(p.icon, null, Modifier.size(24.dp), tint = fg)
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.title, style = MaterialTheme.typography.titleMedium)
                        Text(p.sub, style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
                    }
                    Icon(Icons.Outlined.ChevronRight, null, tint = fg.copy(alpha = 0.5f))
                }
                HorizontalDivider(color = fg.copy(alpha = 0.1f))
            }
        }
        if (shown.isEmpty()) Text("Sin resultados.", Modifier.padding(top = 24.dp), color = fg.copy(alpha = 0.65f))
        Spacer(Modifier.height(48.dp))
    }
}
