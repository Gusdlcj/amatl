package com.gusdlcj.amatl

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AiScreen3(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(6.dp)
    var prov by remember { mutableStateOf(AI.prov(ctx)) }
    var safe by remember { mutableStateOf(AI.safe(ctx)) }
    var key by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(AI.key(ctx)) }
    var show by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var bad by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf(false) }
    var sys by remember { mutableStateOf(AI.sys(ctx)) }
    var sysSaved by remember { mutableStateOf(AI.sys(ctx)) }
    var ver by remember { mutableStateOf(0) }
    var logOpen by remember { mutableStateOf(false) }
    val use = remember(ver) { AI.usage(ctx) }
    val log = remember(ver) { AI.log(ctx) }
    val model = remember(ver, status) { autoName(ctx, prov) }
    val presets = listOf(
        "Bibliotecario" to AI.DEF_PROMPT,
        "Crítico literario" to "Eres un crítico literario culto. Resumes obras con claridad, mencionas tema y estilo, sin spoilers y sin inventar datos.",
        "Sencillo y breve" to "Explicas libros de forma sencilla y amena, en pocas frases, sin spoilers ni datos inventados."
    )

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        EditorialHeader("Inteligencia artificial", onBack)
        EdSection("Proveedor")
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
        PROVS.forEach { p ->
            Row(
                Modifier.fillMaxWidth().clickable(enabled = PROVS.size > 1) {
                    AI.setProv(ctx, p.id)
                    prov = p
                    key = ""
                    saved = key
                    status = ""
                }.padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.AutoAwesome, null, tint = fg)
                Spacer(Modifier.width(18.dp))
                Column(Modifier.weight(1f)) {
                    Text(p.name, style = MaterialTheme.typography.titleMedium)
                    Text("Proveedor activo", style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
                }
                if (p.id == prov.id) Icon(Icons.Outlined.Check, null, tint = accent)
            }
            HorizontalDivider(color = fg.copy(alpha = 0.1f))
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Modo token seguro", style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { info = true }, Modifier.size(36.dp)) {
                        Icon(Icons.Outlined.Info, "¿Qué hace este modo?", Modifier.size(20.dp), tint = fg.copy(alpha = 0.7f))
                    }
                }
                Text(
                    if (safe) "Activado: envía un fragmento corto a Google. Toca (i) para ver detalles." else "Desactivado: envía un fragmento más largo a Google. Toca (i) para ver detalles.",
                    style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f)
                )
            }
            Switch(checked = safe, onCheckedChange = { safe = it; AI.setSafe(ctx, it) })
        }
        HorizontalDivider(color = fg.copy(alpha = 0.1f))
        EdSection("Credenciales")
        Column(Modifier.padding(horizontal = 20.dp)) {
            AiStatusRow(saved, model, ver)
            Text("Clave API de " + prov.name, style = MaterialTheme.typography.titleMedium)
            Text("Obtenla en " + prov.keyHint + ". Se guarda cifrada en este teléfono.",
                style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
            OutlinedTextField(
                value = key, onValueChange = { key = it; status = "" }, singleLine = true, shape = shape, label = { Text(if (saved.isEmpty()) "Pega tu clave" else "Nueva clave (reemplaza la guardada)") },
                visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { show = !show }) {
                        Icon(if (show) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            if (show) "Ocultar clave" else "Mostrar clave")
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
            )
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val t = key.trim()
                        checking = true
                        status = ""
                        scope.launch {
                            val r = withContext(Dispatchers.IO) { KeyCheck.gemini(t) }
                            if (r == 1) {
                                bad = true
                                status = "La clave no es válida. Cópiala completa desde Google AI Studio y vuelve a intentarlo."
                            } else if (!SecureKey.set(ctx, prov.id, t)) {
                                bad = true
                                status = "No se pudo cifrar la clave en este teléfono, así que no se guardó."
                            } else {
                                forgetModel(ctx, prov)
                                saved = t
                                key = ""
                                AiState.set(ctx, r)
                                bad = false
                                status = when (r) {
                                    0 -> "Clave verificada y guardada de forma cifrada."
                                    2 -> "Clave guardada. No se pudo verificar porque Google indicó un límite de uso."
                                    3 -> "Clave guardada, pero sin verificar: no hay conexión."
                                    else -> "Clave guardada, pero no se pudo verificar ahora."
                                }
                                ver += 1
                            }
                            checking = false
                        }
                    },
                    enabled = key.trim().isNotEmpty() && key.trim() != saved && !checking,
                    shape = shape
                ) { Text(if (checking) "Verificando..." else "Guardar") }
                if (saved.isNotEmpty()) {
                    OutlinedButton(
                        onClick = {
                            SecureKey.set(ctx, prov.id, "")
                            forgetModel(ctx, prov)
                            key = ""
                            saved = ""
                            AiState.set(ctx, -1)
                            bad = false
                            status = "Clave borrada de este teléfono."
                            ver += 1
                        },
                        shape = shape
                    ) { Text("Borrar clave") }
                }
            }
            if (status.isNotEmpty()) {
                Text(status, Modifier.padding(top = 10.dp), color = if (bad) MaterialTheme.colorScheme.error else accent)
            }
            TextButton(onClick = { openUrl(ctx, prov.url) }) { Text("Obtener una clave") }
        }
        EdSection("Modelo")
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text("Modelo automático", style = MaterialTheme.typography.titleMedium)
            Text("Amatl le pregunta a Google qué modelos tiene tu clave y elige uno rápido y económico de la familia Flash. Lo detecta la primera vez que generas una descripción y vuelve a detectarlo si falla.",
                style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.7f))
            Text("Modelo en uso: " + (if (model == "Automático") "aún sin detectar" else model),
                Modifier.padding(top = 8.dp), color = accent)
        }
        AiPrivacy()
        EdSection("Comportamiento del prompt")
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
        Column(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Text("Prompt del sistema", style = MaterialTheme.typography.titleMedium)
            Text("Define el tono con que la IA describe tus libros.", style = MaterialTheme.typography.bodySmall,
                color = fg.copy(alpha = 0.65f))
            Row(Modifier.padding(top = 12.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { (n, t) ->
                    Box(
                        Modifier.clip(shape).border(1.dp, fg.copy(alpha = 0.3f), shape)
                            .clickable { sys = t }.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) { Text(n) }
                }
            }
            OutlinedTextField(value = sys, onValueChange = { sys = it }, minLines = 3, shape = shape,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { AI.setSys(ctx, sys); sysSaved = sys }, enabled = sys != sysSaved, shape = shape) { Text("Guardar") }
                OutlinedButton(onClick = { sys = AI.DEF_PROMPT; AI.setSys(ctx, sys); sysSaved = sys }, shape = shape) { Text("Restablecer") }
            }
        }
        EdSection("Consumo")
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
        Column(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Text((use[0] + use[1]).toString() + " tokens registrados", style = MaterialTheme.typography.titleMedium)
            Text("Enviados: " + use[0] + " · Recibidos: " + use[1], style = MaterialTheme.typography.bodySmall,
                color = fg.copy(alpha = 0.65f))
            OutlinedButton(onClick = { AI.clearLog(ctx); ver += 1 }, shape = shape, modifier = Modifier.padding(top = 12.dp)) {
                Text("Borrar registros")
            }
        }
        HorizontalDivider(color = fg.copy(alpha = 0.1f))
        Row(
            Modifier.fillMaxWidth().clickable { logOpen = !logOpen }.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Registro de actividad (" + log.size + ")", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            Icon(if (logOpen) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null)
        }
        if (logOpen) {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text("Solo guarda fecha, modelo, tokens y resultado. Nunca tu clave ni el texto del libro.",
                    style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f))
                if (log.isEmpty()) Text("Sin actividad todavía.", Modifier.padding(top = 8.dp), color = fg.copy(alpha = 0.65f))
                log.forEach { Text(it, Modifier.padding(vertical = 5.dp), style = MaterialTheme.typography.bodySmall) }
            }
        }
        Spacer(Modifier.height(48.dp))
    }
    if (info) {
        AlertDialog(
            onDismissRequest = { info = false },
            title = { Text("Modo token seguro") },
            text = {
                Text("Al generar la descripción de un EPUB, Amatl envía a Gemini el título, el autor y un fragmento del comienzo del libro. Con el modo activado el fragmento es corto (unas 500 letras); desactivado, más largo (unas 2.000). Con PDF y CBZ, y en las recomendaciones, solo se envían título y autor.\n\nMenos texto significa menos tokens y respuestas más rápidas. No es una protección de privacidad: lo que se envía llega igualmente a Google y se rige por sus condiciones.")
            },
            confirmButton = { TextButton(onClick = { info = false }) { Text("Entendido") } }
        )
    }
}
