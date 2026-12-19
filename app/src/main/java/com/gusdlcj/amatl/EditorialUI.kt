package com.gusdlcj.amatl

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EditorialHeader(title: String, onBack: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
        IconButton(onClick = onBack, Modifier.padding(top = 8.dp)) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver", tint = fg)
        }
        Text(title, Modifier.padding(start = 12.dp, top = 8.dp, bottom = 14.dp),
            fontFamily = Literata, fontSize = 32.sp, color = fg)
        HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = fg.copy(alpha = 0.14f))
    }
}

@Composable
fun EdSection(t: String) {
    val fg = MaterialTheme.colorScheme.onSurface
    Text(t.uppercase(), Modifier.padding(start = 20.dp, top = 28.dp, bottom = 10.dp),
        style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
}

@Composable
fun PrefRow2(icon: ImageVector, title: String, subtitle: String, soon: Boolean, onClick: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    Row(
        Modifier.fillMaxWidth().clickable(enabled = !soon, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, Modifier.size(24.dp), tint = fg)
        Spacer(Modifier.width(18.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (subtitle.isNotBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
        }
        if (soon) Text("Pronto", style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.5f))
        else Icon(Icons.Outlined.ChevronRight, null, tint = fg.copy(alpha = 0.5f))
    }
}
