package com.gusdlcj.amatl

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun fontFam(f: String): FontFamily = when (f) {
    "literata" -> Literata
    "sans", "roboto", "droidsans", "myriad" -> FontFamily.SansSerif
    "courier" -> FontFamily.Monospace
    else -> FontFamily.Serif
}

@Composable
fun ReaderPreview(font: String, size: Float, line: Float, margin: Float, fg: Color) {
    Box(
        Modifier.fillMaxWidth().padding(top = 16.dp)
            .border(1.dp, fg.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
            .padding(horizontal = (margin / 2f).dp, vertical = 14.dp)
    ) {
        Text("Era un día frío y brillante de abril y los relojes daban las trece.", fontFamily = fontFam(font),
            fontSize = size.sp, lineHeight = (size * line).sp, color = fg)
    }
}
