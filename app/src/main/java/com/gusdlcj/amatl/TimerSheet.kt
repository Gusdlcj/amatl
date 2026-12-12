package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun SheetRow(icon: ImageVector, title: String, value: String, tint: Color, onClick: (() -> Unit)?) {
    val fg = MaterialTheme.colorScheme.onSurface
    Row(
        Modifier.fillMaxWidth().clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(tint.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(22.dp), tint = tint)
        }
        Spacer(Modifier.width(14.dp))
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        if (value.isNotEmpty()) Text(value, color = tint, style = MaterialTheme.typography.titleMedium)
        if (onClick != null) {
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Outlined.ChevronRight, null, tint = fg.copy(alpha = 0.5f))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerSheet(tm: TimerSt) {
    if (!tm.dialog) return
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var custom by remember { mutableStateOf("") }
    val running = tm.left > 0
    val card = fg.copy(alpha = 0.07f)
    ModalBottomSheet(
        onDismissRequest = { tm.dialog = false }, sheetState = state,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
                .navigationBarsPadding().padding(bottom = 16.dp)
        ) {
            Row(Modifier.padding(start = 4.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Timer, null, tint = accent) }
                Spacer(Modifier.width(14.dp))
                Text(if (running) "Sesión en curso" else "Temporizador de lectura", style = MaterialTheme.typography.titleLarge)
            }
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(card)) {
                if (running) {
                    SheetRow(Icons.Outlined.Timer, "Tiempo restante", mmss(tm.left), accent, null)
                    HorizontalDivider(Modifier.padding(horizontal = 18.dp), color = fg.copy(alpha = 0.08f))
                    SheetRow(Icons.Outlined.Add, "Sumar 5 minutos", "", accent) { tm.extend(ctx, 5) }
                    HorizontalDivider(Modifier.padding(horizontal = 18.dp), color = fg.copy(alpha = 0.08f))
                    SheetRow(Icons.Outlined.Add, "Sumar 10 minutos", "", accent) { tm.extend(ctx, 10) }
                    HorizontalDivider(Modifier.padding(horizontal = 18.dp), color = fg.copy(alpha = 0.08f))
                    SheetRow(Icons.Outlined.Add, "Sumar 15 minutos", "", accent) { tm.extend(ctx, 15) }
                } else {
                    listOf(10, 20, 30, 45).forEachIndexed { i, m ->
                        if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 18.dp), color = fg.copy(alpha = 0.08f))
                        SheetRow(Icons.Outlined.PlayArrow, m.toString() + " minutos", "", accent) {
                            askNotif(ctx)
                            tm.start(ctx, m)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            if (running) {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(card)) {
                    SheetRow(Icons.Outlined.Close, "Detener sesión", "", fg) { tm.stop() }
                }
            } else {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(card).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = custom,
                        onValueChange = { custom = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Tus minutos") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    Button(onClick = {
                        val m = custom.toIntOrNull() ?: 0
                        if (m in 1..600) {
                            askNotif(ctx)
                            tm.start(ctx, m)
                        }
                    }) { Text("Iniciar") }
                }
            }
        }
    }
}
