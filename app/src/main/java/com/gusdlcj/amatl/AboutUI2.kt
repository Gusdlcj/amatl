package com.gusdlcj.amatl

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AboutScreen2(onBack: () -> Unit, onIdentity: () -> Unit) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val links = listOf(
        Triple(Icons.Outlined.History, "Cambios", REPO + "/releases"),
        Triple(Icons.Outlined.Code, "Código en GitHub", REPO),
        Triple(Icons.Outlined.BugReport, "Reportar un problema", REPO + "/issues"),
        Triple(Icons.Outlined.Description, "Licencia MIT", REPO + "/blob/main/LICENSE"),
        Triple(Icons.Outlined.Public, "Keep Android Open", "https://keepandroidopen.org/es/")
    )
    val credits = listOf(
        "Literata y DM Sans: tipografías con licencia SIL OFL.",
        "Roboto Slab: tipografía de Google Fonts.",
        "Reconocimiento de texto en PDF: ML Kit de Google.",
        "Fotografía del papel amate: Hilos en Nogada, Pahuatlán, Puebla.",
        "Definiciones: Wikcionario y Reader Dict.",
        "Bibliotecas: Jetpack Compose y AndroidX (Apache 2.0).",
        "Descripciones con IA (opcional): Google Gemini, con tu propia clave.",
        "Símbolos de la estantería y del temporizador: dibujados para Amatl."
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        EditorialHeader("Acerca de", onBack)
        Column(Modifier.padding(horizontal = 20.dp, vertical = 28.dp)) {
            Text("Amatl.", Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onIdentity), fontFamily = Literata, fontSize = 44.sp, color = fg)
            Text("Toca el nombre para conocer su historia", Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.55f))
            Text("Lee con calma. Subraya lo que importa.", Modifier.padding(top = 6.dp), color = fg.copy(alpha = 0.75f))
            Text("VERSIÓN 1.0.0 · CÓDIGO ABIERTO", Modifier.padding(top = 14.dp),
                style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = accent)
        }
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
        links.forEach { (ic, t, u) ->
            PrefRow2(ic, t, "", false) { openUrl(ctx, u) }
            HorizontalDivider(color = fg.copy(alpha = 0.1f))
        }
        EdSection("Autor")
        Text("Gusdlcj", Modifier.padding(horizontal = 20.dp), fontFamily = Literata, fontSize = 24.sp, color = fg)
        Text("Desarrollador principal", Modifier.padding(horizontal = 20.dp, vertical = 2.dp), color = fg.copy(alpha = 0.65f))
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
        PrefRow2(Icons.Outlined.Person, "Ver mi perfil de GitHub", "", false) { openUrl(ctx, AUTHOR) }
        HorizontalDivider(color = fg.copy(alpha = 0.1f))
        EdSection("Créditos")
        credits.forEach { Text(it, Modifier.padding(horizontal = 20.dp, vertical = 5.dp), color = fg.copy(alpha = 0.75f)) }
        Spacer(Modifier.height(48.dp))
    }
}
