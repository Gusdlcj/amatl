package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val AKO_URL = "https://keepandroidopen.org/es/"
private var akoSession = false

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AndroidOpenNotice() {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(10.dp)
    var show by remember { mutableStateOf(!sp.getBoolean("ako_hide", false) && !akoSession) }
    AnimatedVisibility(visible = show, enter = fadeIn(tween(300)), exit = fadeOut(tween(200))) {
        Column(
            Modifier.fillMaxWidth().padding(top = 16.dp).clip(shape)
                .border(1.dp, fg.copy(alpha = 0.2f), shape).padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp)
        ) {
            Text("ANDROID Y EL CÓDIGO ABIERTO", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = accent)
            Text(
                "Google exigirá que toda app instalada en dispositivos Android certificados venga de un desarrollador verificado, también las que se instalan fuera de Google Play, como este APK. Google lo presenta como una medida contra el malware; F-Droid y organizaciones como la EFF advierten que limita la libertad de instalar software libre.",
                Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.85f)
            )
            FlowRow(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { openUrl(ctx, AKO_URL) }) { Text("Más información") }
                TextButton(onClick = { akoSession = true; show = false }) { Text("Ahora no", color = fg.copy(alpha = 0.7f)) }
                TextButton(onClick = { sp.edit().putBoolean("ako_hide", true).apply(); show = false }) {
                    Text("No volver a mostrar", color = fg.copy(alpha = 0.7f))
                }
            }
        }
    }
}
