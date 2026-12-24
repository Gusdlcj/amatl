package com.gusdlcj.amatl

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

object AppIcon {
    val KEYS = listOf("Main", "Mono", "Paper", "Green", "Water", "Night")

    fun current(c: Context): String =
        c.getSharedPreferences("amatl", Context.MODE_PRIVATE).getString("app_icon", "Main") ?: "Main"

    fun set(c: Context, key: String) {
        val pm = c.packageManager
        fun cn(k: String) = ComponentName(c.packageName, "com.gusdlcj.amatl.Icon" + k)
        pm.setComponentEnabledSetting(cn(key), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
        KEYS.filter { it != key }.forEach {
            pm.setComponentEnabledSetting(cn(it), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
        }
        c.getSharedPreferences("amatl", Context.MODE_PRIVATE).edit().putString("app_icon", key).apply()
    }
}

private val ICONS = listOf(
    Triple("Main", "Clásico", R.drawable.ic_prev_main),
    Triple("Mono", "Tinta", R.drawable.ic_prev_mono),
    Triple("Paper", "Papel", R.drawable.ic_prev_paper),
    Triple("Green", "Esmeralda", R.drawable.ic_prev_green),
    Triple("Water", "Acuarela", R.drawable.ic_prev_water),
    Triple("Night", "Noche", R.drawable.ic_prev_night)
)

@Composable
fun IconPicker() {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(6.dp)
    var cur by remember { mutableStateOf(AppIcon.current(ctx)) }
    var msg by remember { mutableStateOf("") }
    EdSection("Icono de la app")
    Text("Elige cómo se ve Amatl en tu pantalla de inicio. El cambio puede tardar unos segundos.",
        Modifier.padding(horizontal = 20.dp, vertical = 4.dp), color = fg.copy(alpha = 0.75f))
    ICONS.chunked(3).forEach { row ->
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            row.forEach { (k, name, res) ->
                val on = cur == k
                Column(
                    Modifier.weight(1f).clip(shape)
                        .border(if (on) 2.dp else 1.dp, if (on) accent else fg.copy(alpha = 0.14f), shape)
                        .clickable { AppIcon.set(ctx, k); cur = k; msg = "Icono cambiado a «" + name + "»." }
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(painterResource(res), name, Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)))
                    Spacer(Modifier.height(8.dp))
                    Text(name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
    if (msg.isNotEmpty()) Text(msg, Modifier.padding(horizontal = 20.dp, vertical = 8.dp), color = accent)
}
