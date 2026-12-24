package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
private fun OptCard(
    sel: Boolean, label: String, preview: Color, icon: ImageVector?, tint: Color,
    modifier: Modifier, onClick: () -> Unit
) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(6.dp)
    Column(
        modifier.clip(shape)
            .border(if (sel) 2.dp else 1.dp, if (sel) accent else fg.copy(alpha = 0.14f), shape)
            .clickable(onClick = onClick).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(10.dp)).background(preview),
            contentAlignment = Alignment.Center
        ) { if (icon != null) Icon(icon, null, tint = tint) }
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
fun AppearanceScreen3(
    accentKey: String, onAccent: (String) -> Unit, mode: String, onMode: (String) -> Unit,
    dark: Boolean, amoled: Boolean, onAmoled: (Boolean) -> Unit, onBack: () -> Unit
) {
    val fg = MaterialTheme.colorScheme.onSurface
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        EditorialHeader("Apariencia", onBack)
        Text("Personaliza el ambiente de tu biblioteca.", Modifier.padding(horizontal = 24.dp),
            color = fg.copy(alpha = 0.7f))
        EdSection("Modo")
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OptCard(mode == "light", "Claro", Color(0xFFF3EBDD), Icons.Outlined.LightMode, Color(0xFF292722),
                Modifier.weight(1f)) { onMode("light") }
            OptCard(mode == "dark", "Oscuro", Color(0xFF211F1B), Icons.Outlined.DarkMode, Color(0xFFEEE4D2),
                Modifier.weight(1f)) { onMode("dark") }
            OptCard(mode == "system", "Sistema", Color(0xFFDCD8CC), Icons.Outlined.PhoneAndroid, Color(0xFF292722),
                Modifier.weight(1f)) { onMode("system") }
        }
        HorizontalDivider(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), color = fg.copy(alpha = 0.12f))
        EdSection("Identidad cromática")
        ACCENTS.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { a ->
                    OptCard(a.key == accentKey, a.name, a.swatch, null, Color.Transparent,
                        Modifier.weight(1f)) { onAccent(a.key) }
                }
            }
        }
        IconPicker()
        EdSection("Fondo")
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(6.dp))
                .border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Modo negro AMOLED", style = MaterialTheme.typography.titleMedium)
                Text("Fondo negro puro en modo oscuro.", style = MaterialTheme.typography.bodyMedium,
                    color = fg.copy(alpha = 0.7f))
            }
            Switch(checked = amoled, onCheckedChange = onAmoled, enabled = dark)
        }
        Spacer(Modifier.height(32.dp))
    }
}
