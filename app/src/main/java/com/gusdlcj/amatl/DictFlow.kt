package com.gusdlcj.amatl

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
private fun FlowStep(ic: ImageVector, t: String, mod: Modifier) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    Column(mod, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(ic, null, Modifier.size(28.dp), tint = accent)
        Text(t, Modifier.padding(top = 6.dp), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, color = fg)
    }
}

@Composable
fun DictFlow() {
    val fg = MaterialTheme.colorScheme.onSurface
    val shape = RoundedCornerShape(6.dp)
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            FlowStep(Icons.Outlined.Public, "Sitio web", Modifier.weight(1f))
            Icon(Icons.Outlined.ChevronRight, null, Modifier.padding(top = 4.dp), tint = fg.copy(alpha = 0.4f))
            FlowStep(Icons.Outlined.Download, "Descargar .zip", Modifier.weight(1f))
            Icon(Icons.Outlined.ChevronRight, null, Modifier.padding(top = 4.dp), tint = fg.copy(alpha = 0.4f))
            FlowStep(Icons.Outlined.FolderOpen, "Descomprimir", Modifier.weight(1f))
            Icon(Icons.Outlined.ChevronRight, null, Modifier.padding(top = 4.dp), tint = fg.copy(alpha = 0.4f))
            FlowStep(Icons.Outlined.FileUpload, "Importar todo", Modifier.weight(1f))
        }
        Text("Ejemplo de archivos que debes seleccionar juntos:", Modifier.padding(top = 18.dp, bottom = 8.dp),
            style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.7f))
        Column(Modifier.fillMaxWidth().border(1.dp, fg.copy(alpha = 0.2f), shape).padding(12.dp)) {
            listOf("diccionario.ifo", "diccionario.idx", "diccionario.dict.dz").forEach {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = fg)
            }
        }
        Text("Los nombres reales cambian según el diccionario. Si la carpeta trae más archivos, selecciónalos todos: Amatl ignora los que no necesita.",
            Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f))
    }
}
