package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun BigHeader(title: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Box(
            Modifier.size(48.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f))
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver") }
        Spacer(Modifier.height(20.dp))
        Text(title, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SettingItem(icon: ImageVector, tint: Color, title: String, subtitle: String, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(52.dp).clip(CircleShape).background(tint.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center) { Icon(icon, null, tint = tint) }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        }
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit, go: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        BigHeader("Ajustes", onBack)
        Spacer(Modifier.height(8.dp))
        SettingItem(Icons.Outlined.Palette, Color(0xFFD6336C), "Apariencia",
            "Tema, modo AMOLED e icono de la app.") { go("appearance") }
        SettingItem(Icons.Outlined.AutoStories, Color(0xFF3B6FD4), "Libros y lectura",
            "Fuente, interlineado y márgenes. (Próximamente)")
        SettingItem(Icons.Outlined.AutoAwesome, Color(0xFF1B8A8F), "Diccionario con IA",
            "Define palabras al mantenerlas pulsadas. (Próximamente)")
        SettingItem(Icons.Outlined.Timer, Color(0xFFE08A1E), "Temporizador",
            "Sesiones de lectura y rachas. (Próximamente)")
        SettingItem(Icons.Outlined.Info, Color(0xFF2E9E5B), "Acerca de",
            "Amatl 0.1.0, toca para más info.") { go("about") }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun FlatRow(icon: ImageVector, title: String, subtitle: String = "", trailing: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)),
            contentAlignment = Alignment.Center) { Icon(icon, null, Modifier.size(22.dp)) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (subtitle.isNotEmpty()) Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        }
        trailing()
    }
}

@Composable
fun Segmented(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    val on = MaterialTheme.colorScheme.onSurface
    Row(Modifier.clip(RoundedCornerShape(16.dp)).background(on.copy(alpha = 0.08f)).padding(4.dp)) {
        options.forEach { (k, l) ->
            val sel = k == selected
            Box(
                Modifier.clip(RoundedCornerShape(12.dp))
                    .background(if (sel) accent else Color.Transparent)
                    .clickable { onSelect(k) }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(l, style = MaterialTheme.typography.labelMedium,
                    color = if (sel) Color.White else on.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
fun AppearanceScreen(
    mode: String, onMode: (String) -> Unit, dark: Boolean,
    amoled: Boolean, onAmoled: (Boolean) -> Unit, onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        BigHeader("Apariencia", onBack)
        Text("TEMA Y FONDO", Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
        ) {
            FlatRow(Icons.Outlined.Brightness6, "Tema") {
                Segmented(listOf("system" to "Sistema", "light" to "Claro", "dark" to "Oscuro"), mode, onMode)
            }
            HorizontalDivider(Modifier.padding(start = 70.dp, end = 16.dp))
            FlatRow(Icons.Outlined.DarkMode, "Modo AMOLED", "Negro puro. Requiere tema oscuro.") {
                Switch(checked = amoled, onCheckedChange = onAmoled, enabled = dark)
            }
            HorizontalDivider(Modifier.padding(start = 70.dp, end = 16.dp))
            FlatRow(Icons.Outlined.Apps, "Icono de la app") {
                Text("Próximamente", style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
