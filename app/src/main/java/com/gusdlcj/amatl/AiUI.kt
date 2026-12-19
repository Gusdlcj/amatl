package com.gusdlcj.amatl

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
private fun AiBox(content: @Composable ColumnScope.() -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(6.dp)).border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(20.dp),
        content = content
    )
}

@Composable
private fun AiHead(icon: ImageVector, title: String, sub: String) {
    val fg = MaterialTheme.colorScheme.onSurface
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(sub, style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun ValueChip(text: String, onClick: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    Box(
        Modifier.padding(top = 12.dp).clip(RoundedCornerShape(6.dp)).background(fg.copy(alpha = 0.1f))
            .clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 12.dp)
    ) { Text(text, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiScreen2(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val onAcc = if (accent.luminance() > 0.4f) Color(0xFF1E1A10) else Color.White
    var prov by remember { mutableStateOf(AI.prov(ctx)) }
    var safe by remember { mutableStateOf(AI.safe(ctx)) }
    var key by remember(prov.id) { mutableStateOf(AI.key(ctx, prov)) }
    var savedKey by remember(prov.id) { mutableStateOf(AI.key(ctx, prov)) }
    var model by remember(prov.id) { mutableStateOf(autoName(ctx, prov)) }
    var sys by remember { mutableStateOf(AI.sys(ctx)) }
    var sysSaved by remember { mutableStateOf(AI.sys(ctx)) }
    var provSheet by remember { mutableStateOf(false) }
    var modelSheet by remember { mutableStateOf(false) }
    var logOpen by remember { mutableStateOf(false) }
    var ver by remember { mutableStateOf(0) }
    val use = remember(ver) { AI.usage(ctx) }
    val log = remember(ver) { AI.log(ctx) }
    val presets = listOf(
        "Bibliotecario" to AI.DEF_PROMPT,
        "Crítico literario" to "Eres un crítico literario culto. Resumes obras con claridad, mencionas tema y estilo, sin spoilers y sin inventar datos.",
        "Sencillo y breve" to "Explicas libros de forma sencilla y amena, en pocas frases, sin spoilers ni datos inventados."
    )

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        EditorialHeader("Integración IA", onBack)
        EdSection("Proveedor de IA")
        AiBox {
            AiHead(Icons.Outlined.AutoAwesome, "Proveedor", "Elige tu proveedor de IA")
            ValueChip(prov.name) { provSheet = true }
        }
        AiBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Modo token seguro", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (safe) "ACTIVADO: rápido y barato. Envía datos mínimos."
                        else "DESACTIVADO: envía más texto del libro y gasta más tokens.",
                        style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.7f)
                    )
                }
                Switch(checked = safe, onCheckedChange = { safe = it; AI.setSafe(ctx, it) })
            }
        }
        EdSection("Credenciales")
        AiBox {
            Text("Clave API de " + prov.name, style = MaterialTheme.typography.titleMedium)
            Text("Obtener en " + prov.keyHint, style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.7f))
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = key, onValueChange = { key = it }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { forgetModel(ctx, prov); AI.setKey(ctx, key); savedKey = key.trim() }, enabled = key.trim() != savedKey) {
                    Text("Guardar")
                }
                TextButton(onClick = { openUrl(ctx, prov.url) }) { Text("Obtener clave") }
            }
        }
        EdSection("Selección de modelo")
        AiBox {
            AiHead(Icons.Outlined.Tune, "Modelo automático", "Amatl detecta el mejor modelo disponible en tu cuenta.")
            ValueChip(model) { }
        }
        EdSection("Comportamiento del prompt")
        AiBox {
            Text("Prompt del sistema", style = MaterialTheme.typography.titleMedium)
            Text("Personaliza cómo describe la IA tus libros.", style = MaterialTheme.typography.bodyMedium,
                color = fg.copy(alpha = 0.7f))
            Spacer(Modifier.height(12.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { (n, t) ->
                    Box(
                        Modifier.clip(RoundedCornerShape(20.dp)).border(1.dp, fg.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                            .clickable { sys = t }.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) { Text(n) }
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = sys, onValueChange = { sys = it }, minLines = 3, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { AI.setSys(ctx, sys); sysSaved = sys }, enabled = sys != sysSaved) { Text("Guardar") }
                OutlinedButton(onClick = { sys = AI.DEF_PROMPT; AI.setSys(ctx, sys); sysSaved = sys }) { Text("Restablecer") }
            }
        }
        EdSection("Informe de uso de IA")
        AiBox {
            AiHead(Icons.Outlined.Insights, "Consumo total", (use[0] + use[1]).toString() + " tokens registrados")
            Text("Prompt: " + use[0] + " | Salida: " + use[1], Modifier.padding(start = 38.dp),
                style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.7f))
            Spacer(Modifier.height(12.dp))
            FilledTonalButton(onClick = { AI.clearLog(ctx); ver += 1 }, modifier = Modifier.fillMaxWidth()) {
                Text("Borrar registros")
            }
        }
        Row(
            Modifier.fillMaxWidth().clickable { logOpen = !logOpen }.padding(horizontal = 28.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Registro de actividad de IA (" + log.size + ")", Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium)
            Icon(if (logOpen) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null)
        }
        if (logOpen) {
            Column(Modifier.padding(horizontal = 28.dp)) {
                if (log.isEmpty()) Text("Sin actividad todavía.", color = fg.copy(alpha = 0.6f))
                log.forEach {
                    Text(it, Modifier.padding(vertical = 6.dp), style = MaterialTheme.typography.bodySmall,
                        color = fg.copy(alpha = 0.8f))
                }
            }
        }
        Spacer(Modifier.height(40.dp))
    }

    if (provSheet) {
        ModalBottomSheet(onDismissRequest = { provSheet = false }, containerColor = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
                .navigationBarsPadding().padding(bottom = 16.dp)) {
                Text("Proveedor", Modifier.padding(8.dp), style = MaterialTheme.typography.headlineSmall)
                PROVS.forEach { p ->
                    val sel = p.id == prov.id
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(6.dp))
                            .background(if (sel) accent else fg.copy(alpha = 0.07f))
                            .clickable { AI.setProv(ctx, p.id); prov = p; provSheet = false }
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(p.name, Modifier.weight(1f), color = if (sel) onAcc else fg)
                        if (sel) Icon(Icons.Outlined.Check, null, tint = onAcc)
                    }
                }
            }
        }
    }
    if (modelSheet) {
        var custom by remember { mutableStateOf(model) }
        ModalBottomSheet(onDismissRequest = { modelSheet = false }, containerColor = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
                .navigationBarsPadding().padding(bottom = 16.dp)) {
                Text("Modelo", Modifier.padding(8.dp), style = MaterialTheme.typography.headlineSmall)
                prov.models.forEach { m ->
                    val sel = m == model
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(6.dp))
                            .background(if (sel) accent else fg.copy(alpha = 0.07f))
                            .clickable { AI.setModel(ctx, m); model = m; modelSheet = false }
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(m, Modifier.weight(1f), color = if (sel) onAcc else fg)
                        if (sel) Icon(Icons.Outlined.Check, null, tint = onAcc)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Otro modelo (nombre exacto)", Modifier.padding(horizontal = 8.dp),
                    style = MaterialTheme.typography.labelLarge, color = fg.copy(alpha = 0.7f))
                OutlinedTextField(value = custom, onValueChange = { custom = it }, singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                Button(
                    onClick = { if (custom.isNotBlank()) { AI.setModel(ctx, custom); model = custom.trim(); modelSheet = false } },
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                ) { Text("Usar este modelo") }
            }
        }
    }
}
