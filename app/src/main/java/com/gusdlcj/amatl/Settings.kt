package com.gusdlcj.amatl

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SettingRow(icon: ImageVector, title: String, subtitle: String, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 24.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, Modifier.size(28.dp))
        Spacer(Modifier.width(24.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        }
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit, go: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopBar("Ajustes", onBack)
        SettingRow(Icons.Outlined.Palette, "Apariencia",
            "Tema, modo AMOLED e icono de la app.") { go("appearance") }
        SettingRow(Icons.Outlined.AutoStories, "Lectura",
            "Fuente, interlineado y márgenes. (Próximamente)")
        SettingRow(Icons.Outlined.Translate, "Diccionario con IA",
            "Define palabras al mantenerlas pulsadas. (Próximamente)")
        SettingRow(Icons.Outlined.Timer, "Temporizador",
            "Sesiones de lectura y rachas. (Próximamente)")
        SettingRow(Icons.Outlined.Info, "Acerca de",
            "Amatl 0.1.0, toca para más info.") { go("about") }
    }
}

@Composable
fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        }
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

@Composable
fun AppearanceScreen(dark: Boolean, onDark: (Boolean) -> Unit, amoled: Boolean, onAmoled: (Boolean) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopBar("Apariencia", onBack)
        SwitchRow("Modo oscuro", "Cacao oscuro con texto en crema.", dark, onDark)
        SwitchRow("Modo AMOLED", "Negro puro. Requiere modo oscuro.", amoled, onAmoled, enabled = dark)
        SettingRow(Icons.Outlined.Apps, "Icono de la app", "6 variantes del logo. (Próximamente)")
    }
}

@Composable
fun RowScope.ActionTile(icon: ImageVector, label: String, url: String) {
    val ctx = LocalContext.current
    Column(
        Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
            .clickable { openUrl(ctx, url) }
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null)
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val accent = MaterialTheme.colorScheme.primary
    var avatar by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(Unit) {
        avatar = withContext(Dispatchers.IO) {
            Library.fetchAvatar(ctx)
            BitmapFactory.decodeFile(Library.avatarFile(ctx).path)?.asImageBitmap()
        }
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth()) { TopBar("Acerca de", onBack) }
        Spacer(Modifier.height(16.dp))
        Box(Modifier.size(120.dp).clip(CircleShape).background(accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.MenuBook, null, Modifier.size(64.dp), tint = accent)
        }
        Spacer(Modifier.height(20.dp))
        Text("Amatl", style = MaterialTheme.typography.headlineLarge)
        Text("Lee con calma. Subraya lo que importa.", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        Surface(shape = RoundedCornerShape(50), color = accent.copy(alpha = 0.15f)) {
            Text("Versión 0.1.0", Modifier.padding(horizontal = 20.dp, vertical = 10.dp), color = accent)
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionTile(Icons.Outlined.History, "Cambios", REPO + "/releases")
            ActionTile(Icons.Outlined.Code, "GitHub", REPO)
            ActionTile(Icons.Outlined.BugReport, "Reportar", REPO + "/issues")
            ActionTile(Icons.Outlined.Description, "Licencia", REPO + "/blob/main/LICENSE")
        }
        Spacer(Modifier.height(24.dp))
        Text("Autor", Modifier.align(Alignment.Start).padding(horizontal = 24.dp),
            style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Surface(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
        ) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(96.dp).clip(CircleShape).background(accent),
                    contentAlignment = Alignment.Center) {
                    val a = avatar
                    if (a != null) {
                        Image(a, "Gusdlcj", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Text("G", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Gusdlcj", style = MaterialTheme.typography.titleLarge)
                Text("Desarrollador principal")
                Spacer(Modifier.height(16.dp))
                FilledTonalButton(onClick = { openUrl(ctx, AUTHOR) }) {
                    Icon(Icons.Outlined.Code, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Ver mi GitHub")
                }
            }
        }
        Spacer(Modifier.height(32.dp))
        Text("Código abierto · Licencia MIT", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(32.dp))
    }
}
