package com.gusdlcj.amatl

import android.content.SharedPreferences
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

private var hintThisRun: Boolean? = null

fun identityHintWanted(sp: SharedPreferences): Boolean {
    if (sp.getBoolean("hint_id", false)) return false
    hintThisRun?.let { return it }
    val n = sp.getInt("hint_n", 0)
    val r = n < 3
    hintThisRun = r
    if (r) sp.edit().putInt("hint_n", n + 1).apply()
    return r
}

fun identityHintClose() { hintThisRun = false }

@Composable
fun IdentityHint(visible: Boolean, onTap: () -> Unit, onClose: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(6.dp)
    AnimatedVisibility(visible = visible, enter = fadeIn(tween(300)), exit = fadeOut(tween(200))) {
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp).clip(shape).background(accent.copy(alpha = 0.1f))
                .border(1.dp, accent.copy(alpha = 0.5f), shape).clickable(onClick = onTap).padding(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.TouchApp, null, Modifier.size(20.dp), tint = accent)
            Spacer(Modifier.width(10.dp))
            Text("Toca «Amatl.» para conocer su historia", Modifier.weight(1f).padding(vertical = 12.dp),
                color = fg, style = MaterialTheme.typography.bodyMedium)
            IconButton(onClick = onClose) {
                Icon(Icons.Outlined.Close, "Cerrar aviso", Modifier.size(18.dp), tint = fg.copy(alpha = 0.6f))
            }
        }
    }
}
