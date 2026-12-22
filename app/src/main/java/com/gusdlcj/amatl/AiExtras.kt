package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object AiState {
    fun get(c: Context): Int = c.getSharedPreferences("amatl_ai", Context.MODE_PRIVATE).getInt("ai_state", -1)
    fun set(c: Context, v: Int) { c.getSharedPreferences("amatl_ai", Context.MODE_PRIVATE).edit().putInt("ai_state", v).apply() }
}

@Composable
fun AiStatusRow(saved: String, model: String, ver: Int) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    var st by remember(ver, saved) { mutableStateOf(AiState.get(ctx)) }
    var testing by remember { mutableStateOf(false) }
    val has = saved.isNotEmpty()
    val txt = when {
        !has -> "Sin clave: la IA no está conectada."
        st == 0 -> "Conectado a Google Gemini."
        st == 1 -> "La clave guardada no es válida."
        st == 2 -> "Clave guardada. Google indicó un límite de uso."
        st == 3 -> "Clave guardada, sin verificar (sin conexión)."
        else -> "Clave guardada, aún sin verificar."
    }
    Column(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(if (has && st == 0) accent else fg.copy(alpha = 0.35f)))
            Spacer(Modifier.width(10.dp))
            Text(txt, style = MaterialTheme.typography.titleSmall)
        }
        if (has) {
            Text("Clave guardada: ••••" + saved.takeLast(4), Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
            Text("Modelo: " + (if (model == "Automático") "se detecta al generar una descripción" else model),
                style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
            OutlinedButton(
                onClick = {
                    testing = true
                    scope.launch {
                        val r = withContext(Dispatchers.IO) { KeyCheck.gemini(AI.key(ctx)) }
                        AiState.set(ctx, r)
                        st = r
                        testing = false
                    }
                },
                enabled = !testing, modifier = Modifier.padding(top = 10.dp)
            ) { Text(if (testing) "Probando..." else "Probar conexión") }
        } else {
            Text("Cómo conectarla", Modifier.padding(top = 10.dp), style = MaterialTheme.typography.labelLarge)
            listOf("1. Abre Google AI Studio con el botón «Obtener una clave».",
                "2. Inicia sesión y crea una clave de API.",
                "3. Cópiala y pégala aquí abajo.").forEach {
                Text(it, Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.75f))
            }
        }
    }
}

@Composable
fun AiPrivacy() {
    val fg = MaterialTheme.colorScheme.onSurface
    EdSection("Privacidad y seguridad")
    Text("Tu clave se guarda cifrada en este teléfono con Android Keystore y no se vuelve a mostrar completa después de guardarla.",
        Modifier.padding(horizontal = 20.dp, vertical = 4.dp), color = fg.copy(alpha = 0.8f))
    Text("Las consultas salen de tu teléfono directamente a Google. Amatl no tiene servidores propios ni recibe tus libros. Lo que se envía (título, autor y un fragmento) se rige por las condiciones de Google.",
        Modifier.padding(horizontal = 20.dp, vertical = 4.dp), color = fg.copy(alpha = 0.8f))
}
