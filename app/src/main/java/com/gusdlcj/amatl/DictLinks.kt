package com.gusdlcj.amatl

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
private fun SrcRow(title: String, sub: String, url: String) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    Row(
        Modifier.fillMaxWidth().clickable { openUrl(ctx, url) }.padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Public, null, Modifier.size(22.dp), tint = fg)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
        }
    }
    HorizontalDivider(color = fg.copy(alpha = 0.1f))
}

@Composable
fun DictSources() {
    val fg = MaterialTheme.colorScheme.onSurface
    EdSection("Dónde conseguir diccionarios")
    Text("Busca archivos en formato StarDict. Descomprime el paquete con un gestor de archivos y luego impórtalo aquí, eligiendo juntos sus archivos .ifo, .idx y .dict o .dict.dz.",
        Modifier.padding(horizontal = 20.dp, vertical = 4.dp), style = MaterialTheme.typography.bodyMedium,
        color = fg.copy(alpha = 0.75f))
    Spacer(Modifier.height(8.dp))
    HorizontalDivider(color = fg.copy(alpha = 0.14f))
    SrcRow("Guía de diccionarios de KOReader", "Lista de fuentes con diccionarios StarDict",
        "https://github.com/koreader/koreader/wiki/Dictionary-support")
    SrcRow("FreeDict", "Diccionarios bilingües libres, con descarga en StarDict",
        "https://freedict.org/downloads/")
}
