package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

val FONTS = listOf(
    "literata" to "Literata", "serif" to "Serif", "sans" to "Sans", "roboto" to "Roboto", "slab" to "Roboto Slab",
    "droidserif" to "Droid Serif", "droidsans" to "Droid Sans", "courier" to "Courier",
    "minion" to "Minion", "myriad" to "Myriad"
)

fun fontCss(f: String): String = when (f) {
    "sans" -> "Roboto,Arial,sans-serif"
    "literata" -> "AmLit,Georgia,serif"
    "roboto" -> "Roboto,sans-serif"
    "slab" -> "AmRS,\"Roboto Slab\",serif"
    "droidserif" -> "\"Droid Serif\",\"Noto Serif\",serif"
    "droidsans" -> "\"Droid Sans\",\"Noto Sans\",sans-serif"
    "courier" -> "\"Courier Std\",\"Courier New\",\"Courier Prime\",Courier,monospace"
    "minion" -> "\"Minion Pro\",\"Crimson Text\",\"Crimson Pro\",Georgia,serif"
    "myriad" -> "\"Myriad Pro\",\"Source Sans Pro\",\"Segoe UI\",Roboto,sans-serif"
    else -> "Georgia,serif"
}

@Composable
fun FontPicker(modifier: Modifier, sel: String, onSel: (String) -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    val fg = MaterialTheme.colorScheme.onSurface
    val onAcc = if (accent.luminance() > 0.4f) Color(0xFF1E1A10) else Color.White
    Row(modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FONTS.forEach { (k, l) ->
            val on = k == sel
            Box(
                Modifier.clip(RoundedCornerShape(16.dp))
                    .background(if (on) accent else fg.copy(alpha = 0.1f))
                    .clickable { onSel(k) }.padding(horizontal = 14.dp, vertical = 8.dp)
            ) { Text(l, color = if (on) onAcc else fg, style = MaterialTheme.typography.labelLarge) }
        }
    }
}
