package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class SItem(val icon: ImageVector, val title: String, val key: String?)

@Composable
fun SettingsScreen2(onBack: () -> Unit, go: (String) -> Unit) {
    val items = listOf(
        SItem(Icons.Outlined.Palette, "Apariencia", "appearance"),
        SItem(Icons.Outlined.AutoStories, "Libros y lectura", null),
        SItem(Icons.Outlined.AutoAwesome, "Diccionario con IA", null),
        SItem(Icons.Outlined.Timer, "Temporizador", null),
        SItem(Icons.Outlined.Info, "Acerca de", "about")
    )
    var q by remember { mutableStateOf("") }
    val fg = MaterialTheme.colorScheme.onSurface
    val shown = items.filter { it.title.contains(q, ignoreCase = true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        BigHeader("Ajustes", onBack)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(30.dp)).background(fg.copy(alpha = 0.07f))
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, null, tint = fg.copy(alpha = 0.6f))
            Spacer(Modifier.width(12.dp))
            Box(Modifier.weight(1f)) {
                if (q.isEmpty()) Text("Buscar ajustes", color = fg.copy(alpha = 0.5f))
                BasicTextField(
                    value = q, onValueChange = { q = it }, singleLine = true,
                    textStyle = TextStyle(color = fg, fontSize = 16.sp),
                    cursorBrush = SolidColor(fg),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        shown.forEach { s ->
            val soon = s.key == null
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(30.dp)).background(fg.copy(alpha = 0.07f))
                    .clickable(enabled = !soon) { go(s.key!!) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(52.dp).clip(CircleShape).background(fg.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center) { Icon(s.icon, null) }
                Spacer(Modifier.width(16.dp))
                Text(s.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                if (soon) Text("Pronto", style = MaterialTheme.typography.labelMedium,
                    color = fg.copy(alpha = 0.5f))
            }
        }
        if (shown.isEmpty()) Text("Sin resultados", Modifier.padding(24.dp),
            color = fg.copy(alpha = 0.6f))
        Spacer(Modifier.height(24.dp))
    }
}
