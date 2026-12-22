package com.gusdlcj.amatl

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun GuideStep(n: Int, t: String) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
        Text(n.toString(), Modifier.width(30.dp), fontFamily = Literata, fontSize = 22.sp, color = accent)
        Text(t, Modifier.weight(1f), color = fg)
    }
}

@Composable
fun DictGuide() {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    EdSection("Conseguir un diccionario")
    Text("Amatl no trae diccionarios incluidos. Reader Dict ofrece uno gratuito con definiciones en español que funciona sin internet.",
        Modifier.padding(horizontal = 20.dp, vertical = 4.dp), color = fg.copy(alpha = 0.75f))
    Spacer(Modifier.height(8.dp))
    HorizontalDivider(color = fg.copy(alpha = 0.14f))
    DictFlow()
    HorizontalDivider(color = fg.copy(alpha = 0.1f))
    GuideStep(1, "Ve al sitio con el botón de abajo.")
    GuideStep(2, "Descarga el diccionario en formato StarDict. Es un archivo .zip.")
    GuideStep(3, "Descomprímelo con tu gestor de archivos: mantén pulsado el .zip y elige Extraer.")
    GuideStep(4, "Abajo, toca Importar archivos y selecciona juntos todos los archivos de la carpeta extraída.")
    OutlinedButton(
        onClick = { openUrl(ctx, "https://www.reader-dict.com/es/download/es") },
        shape = RoundedCornerShape(6.dp), modifier = Modifier.padding(20.dp)
    ) { Text("Ir a reader-dict.com") }
    HorizontalDivider(color = fg.copy(alpha = 0.14f))
}
