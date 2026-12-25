package com.gusdlcj.amatl

import android.app.Activity
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun LanguagePicker() {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(6.dp)
    EdSection("Idioma")
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        listOf("es" to "Español", "en" to "English").forEach { (code, name) ->
            val on = Lang.code(ctx) == code
            Box(
                Modifier.weight(1f).clip(shape)
                    .border(if (on) 2.dp else 1.dp, if (on) accent else fg.copy(alpha = 0.14f), shape)
                    .clickable { if (!on) { Lang.set(ctx, code); (ctx as? Activity)?.recreate() } }
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) { androidx.compose.material3.Text(name, style = MaterialTheme.typography.titleMedium) }
        }
    }
}
