package com.gusdlcj.amatl

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AmatlApp() }
    }
}

private data class Tab(val label: String, val icon: ImageVector)

@Composable
fun AmatlApp() {
    var dark by remember { mutableStateOf(false) }
    var amoled by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf(0) }

    val accent = if (dark) Color(0xFFE07A5F) else Color(0xFFB23A22)
    val bg = when {
        dark && amoled -> Color.Black
        dark -> Color(0xFF1E1A18)
        else -> Color(0xFFF7F3EC)
    }
    val fg = if (dark) Color(0xFFEFE6D8) else Color(0xFF2B2623)
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val scheme = base.copy(
        primary = accent, background = bg, surface = bg,
        onBackground = fg, onSurface = fg
    )

    val tabs = listOf(
        Tab("Biblioteca", Icons.Outlined.LocalLibrary),
        Tab("Lectura", Icons.Outlined.MenuBook),
        Tab("Notas", Icons.Outlined.EditNote),
        Tab("Perfil", Icons.Outlined.Person)
    )

    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            containerColor = bg,
            bottomBar = {
                NavigationBar(containerColor = bg) {
                    tabs.forEachIndexed { i, t ->
                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { tab = i },
                            icon = { Icon(t.icon, contentDescription = t.label) },
                            label = { Text(t.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = accent,
                                selectedTextColor = accent,
                                indicatorColor = accent.copy(alpha = 0.15f),
                                unselectedIconColor = fg.copy(alpha = 0.6f),
                                unselectedTextColor = fg.copy(alpha = 0.6f)
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
                Crossfade(targetState = tab, label = "tab") { t ->
                    when (t) {
                        3 -> ProfileScreen(dark, { dark = it }, amoled, { amoled = it })
                        else -> Placeholder(tabs[t].label)
                    }
                }
            }
        }
    }
}

@Composable
fun Placeholder(title: String) {
    Column {
        Text("amatl", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text("Próximamente", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun ProfileScreen(dark: Boolean, onDark: (Boolean) -> Unit, amoled: Boolean, onAmoled: (Boolean) -> Unit) {
    val context = LocalContext.current
    Column {
        Text("Perfil", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Modo oscuro", Modifier.weight(1f))
            Switch(checked = dark, onCheckedChange = onDark)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Modo AMOLED (negro puro)", Modifier.weight(1f))
            Switch(checked = amoled, onCheckedChange = onAmoled, enabled = dark)
        }
        Spacer(Modifier.height(24.dp))
        Text("Acerca de", style = MaterialTheme.typography.titleMedium)
        Text("Amatl v0.1.0 · código abierto (MIT)")
        TextButton(onClick = {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Gusdlcj/amatl")))
        }) { Text("github.com/Gusdlcj/amatl") }
    }
}
