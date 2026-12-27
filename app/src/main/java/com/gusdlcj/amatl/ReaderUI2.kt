package com.gusdlcj.amatl

import android.app.Activity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.platform.LocalConfiguration
import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Build
import android.view.WindowManager
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun SliderRow(
    icon: ImageVector, label: String, value: Float, range: ClosedFloatingPointRange<Float>,
    shown: String, accent: Color, fg: Color, onChange: (Float) -> Unit, onDone: () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(20.dp), tint = fg.copy(alpha = 0.8f))
            Spacer(Modifier.width(10.dp))
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            Text(shown, style = MaterialTheme.typography.labelLarge, color = accent)
        }
        Slider(
            value = value, onValueChange = onChange, valueRange = range,
            onValueChangeFinished = onDone,
            colors = SliderDefaults.colors(
                thumbColor = accent, activeTrackColor = accent,
                inactiveTrackColor = fg.copy(alpha = 0.15f)
            )
        )
    }
}

@Composable
fun ReaderPanel2(
    rp: ReaderPrefs, orient: String, bg: Color, fg: Color, appBg: Color, appFg: Color,
    onChange: (ReaderPrefs) -> Unit, onOrient: (String) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val cs = MaterialTheme.colorScheme.copy(onSurface = fg, background = bg, surface = bg)
    var size by remember(rp.size) { mutableStateOf(rp.size.toFloat()) }
    var line by remember(rp.line) { mutableStateOf(rp.line) }
    var margin by remember(rp.margin) { mutableStateOf(rp.margin.toFloat()) }
    val card = fg.copy(alpha = 0.07f)
    MaterialTheme(colorScheme = cs, typography = AmatlTypography) {
        Surface(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = bg, contentColor = fg,
            border = BorderStroke(1.dp, fg.copy(alpha = 0.12f)),
            shadowElevation = 12.dp
        ) {
            Column(
                Modifier.heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.75f).coerceAtMost(460f).dp).verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp).padding(bottom = 16.dp)
            ) {
                Box(Modifier.align(Alignment.CenterHorizontally).padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp).clip(RoundedCornerShape(2.dp))
                    .background(fg.copy(alpha = 0.3f)))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(card).padding(16.dp)) {
                    SliderRow(Icons.Outlined.TextFields, "Tamaño de letra", size, 12f..34f,
                        size.roundToInt().toString(), accent, fg, { size = it },
                        { onChange(rp.copy(size = size.roundToInt())) })
                    SliderRow(Icons.Outlined.FormatLineSpacing, "Interlineado", line, 1.2f..2.4f,
                        "%.1f".format((line * 10).roundToInt() / 10f), accent, fg, { line = it },
                        { onChange(rp.copy(line = (line * 10).roundToInt() / 10f)) })
                    SliderRow(Icons.Outlined.SwapHoriz, "Márgenes", margin, 6f..60f,
                        margin.roundToInt().toString(), accent, fg, { margin = it },
                        { onChange(rp.copy(margin = margin.roundToInt())) })
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(card)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Fuente", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    FontPicker(Modifier.weight(3f), rp.font) { onChange(rp.copy(font = it)) }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(card)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.ScreenRotation, null, Modifier.size(20.dp), tint = fg.copy(alpha = 0.8f))
                    Spacer(Modifier.width(10.dp))
                    Text("Giro", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    Segmented(
                        listOf("auto" to "Sistema", "portrait" to "Vertical", "landscape" to "Horizontal"),
                        orient, onOrient
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(card).padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("app" to "App", "cream" to "Crema", "sepia" to "Sepia", "dark" to "Oscuro", "amoled" to "AMOLED")
                        .forEach { (k, l) ->
                            val c = readerColors(k, appBg, appFg)
                            val sel = rp.theme == k
                            Column(
                                Modifier.clickable { onChange(rp.copy(theme = k)) },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    Modifier.size(44.dp).clip(CircleShape).background(c.first)
                                        .border(if (sel) 3.dp else 1.dp,
                                            if (sel) accent else fg.copy(alpha = 0.3f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) { Text("A", color = c.second) }
                                Spacer(Modifier.height(4.dp))
                                Text(l, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                }
            }
        }
    }
}


@Composable
fun ReaderPanel3(
    epub: Boolean, rp: ReaderPrefs, orient: String, bg: Color, fg: Color, appBg: Color, appFg: Color,
    onChange: (ReaderPrefs) -> Unit, onOrient: (String) -> Unit
) {
    if (epub) {
        ReaderPanel2(rp, orient, bg, fg, appBg, appFg, onChange, onOrient)
    } else {
        val cs = MaterialTheme.colorScheme.copy(onSurface = fg, background = bg, surface = bg)
        val card = fg.copy(alpha = 0.07f)
        MaterialTheme(colorScheme = cs, typography = AmatlTypography) {
            Surface(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = bg, contentColor = fg,
                border = BorderStroke(1.dp, fg.copy(alpha = 0.12f)),
                shadowElevation = 12.dp
            ) {
                Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
                    Box(Modifier.align(Alignment.CenterHorizontally).padding(vertical = 12.dp)
                        .size(width = 36.dp, height = 4.dp).clip(RoundedCornerShape(2.dp))
                        .background(fg.copy(alpha = 0.3f)))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(card).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Info, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("El tamaño de letra, la fuente y los temas solo funcionan en libros EPUB. Los PDF y CBZ son páginas fijas, como una imagen.",
                            style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(card)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.ScreenRotation, null, Modifier.size(20.dp), tint = fg.copy(alpha = 0.8f))
                        Spacer(Modifier.width(10.dp))
                        Text("Giro", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                        Segmented(
                            listOf("auto" to "Sistema", "portrait" to "Vertical", "landscape" to "Horizontal"),
                            orient, onOrient
                        )
                    }
                }
            }
        }
    }
}
