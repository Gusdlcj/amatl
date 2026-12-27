package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.util.Locale

fun fmtTime(s: Long): String =
    if (s >= 3600L) (s / 3600).toString() + " h " + ((s % 3600) / 60) + " min"
    else (s / 60).toString() + " min"

@Composable
fun StatBox(value: String, label: String, modifier: Modifier) {
    val fg = MaterialTheme.colorScheme.onSurface
    Column(
        modifier.clip(RoundedCornerShape(6.dp)).background(fg.copy(alpha = 0.07f))
            .padding(vertical = 18.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.7f),
            textAlign = TextAlign.Center)
    }
}
