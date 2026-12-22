package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

fun alignJs(c: Context): String =
    if ((c.getSharedPreferences("amatl", Context.MODE_PRIVATE).getString("r_align", "justify") ?: "justify") == "left")
        "if(!document.getElementById('amal')){var s=document.createElement('style');s.id='amal';s.textContent='#am,#am *{text-align:left!important}';document.head.appendChild(s);}"
    else "0"

@Composable
private fun RPill(label: String, on: Boolean, fg: Color, bg: Color, dot: Color?, onClick: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(6.dp)).border(if (on) 2.dp else 1.dp, if (on) fg else fg.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dot != null) {
            Box(Modifier.size(16.dp).clip(RoundedCornerShape(3.dp)).background(dot).border(1.dp, fg.copy(alpha = 0.3f), RoundedCornerShape(3.dp)))
            Spacer(Modifier.width(8.dp))
        }
        Text(label, color = fg, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
private fun RLabel(t: String, fg: Color) {
    Text(t, Modifier.padding(top = 20.dp, bottom = 12.dp), style = MaterialTheme.typography.labelMedium,
        letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderSettingsSheet(
    epub: Boolean, rp: ReaderPrefs, orient: String, align: String, bg: Color, fg: Color, appBg: Color, appFg: Color,
    onChange: (ReaderPrefs) -> Unit, onOrient: (String) -> Unit, onAlign: (String) -> Unit, onClose: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val st = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var size by remember(rp.size) { mutableStateOf(rp.size.toFloat()) }
    var line by remember(rp.line) { mutableStateOf(rp.line) }
    var margin by remember(rp.margin) { mutableStateOf(rp.margin.toFloat()) }
    ModalBottomSheet(
        onDismissRequest = onClose, sheetState = st, containerColor = bg, contentColor = fg, sheetMaxWidth = androidx.compose.ui.unit.Dp.Unspecified,
        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp), dragHandle = null
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 20.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.Outlined.Close, "Cerrar", tint = fg) }
                Text("Ajustes de lectura", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, color = fg)
                TextButton(onClick = { onChange(ReaderPrefs()); onOrient("auto"); onAlign("justify") }) { Text("Restablecer", color = fg) }
            }
            HorizontalDivider(color = fg.copy(alpha = 0.12f))
            Column(Modifier.padding(horizontal = 20.dp)) {
                if (epub) {
                    ReaderPreview(rp.font, size, line, margin, fg)
                    RLabel("TEMA", fg)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("app" to "App", "cream" to "Crema", "sepia" to "Sepia", "dark" to "Oscuro", "amoled" to "AMOLED").forEach { (k, l) ->
                            RPill(l, rp.theme == k, fg, bg, readerColors(k, appBg, appFg).first) { onChange(rp.copy(theme = k)) }
                        }
                    }
                    HorizontalDivider(Modifier.padding(top = 20.dp), color = fg.copy(alpha = 0.1f))
                    RLabel("TAMAÑO", fg)
                    SliderRow(Icons.Outlined.TextFields, "Letra", size, 14f..32f, size.roundToInt().toString(), accent, fg,
                        { size = it }, { onChange(rp.copy(size = size.roundToInt())) })
                    HorizontalDivider(color = fg.copy(alpha = 0.1f))
                    RLabel("FUENTE", fg)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FONTS.forEach { (k, l) -> RPill(l, rp.font == k, fg, bg, null) { onChange(rp.copy(font = k)) } }
                    }
                    HorizontalDivider(Modifier.padding(top = 20.dp), color = fg.copy(alpha = 0.1f))
                    RLabel("INTERLINEADO", fg)
                    SliderRow(Icons.Outlined.FormatLineSpacing, "Entre líneas", line, 1.2f..2.4f,
                        "%.2f".format((line * 20).roundToInt() / 20f), accent, fg,
                        { line = it }, { onChange(rp.copy(line = (line * 20).roundToInt() / 20f)) })
                    HorizontalDivider(color = fg.copy(alpha = 0.1f))
                    RLabel("MÁRGENES", fg)
                    SliderRow(Icons.Outlined.SwapHoriz, "Laterales", margin, 8f..60f, margin.roundToInt().toString(), accent, fg,
                        { margin = it }, { onChange(rp.copy(margin = margin.roundToInt())) })
                    HorizontalDivider(color = fg.copy(alpha = 0.1f))
                    RLabel("ALINEACIÓN", fg)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        RPill("Justificado", align != "left", fg, bg, null) { onAlign("justify") }
                        RPill("Izquierda", align == "left", fg, bg, null) { onAlign("left") }
                    }
                    HorizontalDivider(Modifier.padding(top = 20.dp), color = fg.copy(alpha = 0.1f))
                } else {
                    Text("El tamaño, la fuente y el tema solo cambian en EPUB. Los PDF y CBZ son páginas fijas.",
                        Modifier.padding(top = 20.dp), color = fg.copy(alpha = 0.7f))
                }
                RLabel("GIRO", fg)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("auto" to "Sistema", "portrait" to "Vertical", "landscape" to "Horizontal").forEach { (k, l) ->
                        RPill(l, orient == k, fg, bg, null) { onOrient(k) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderMenuSheet(bg: Color, fg: Color, items: List<Triple<ImageVector, String, () -> Unit>>, onClose: () -> Unit) {
    val st = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onClose, sheetState = st, containerColor = bg, contentColor = fg, sheetMaxWidth = androidx.compose.ui.unit.Dp.Unspecified,
        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp), dragHandle = null
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 12.dp)) {
            Text("MENÚ", Modifier.padding(start = 20.dp, top = 20.dp, bottom = 8.dp),
                style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = fg.copy(alpha = 0.6f))
            items.forEach { (ic, t, act) ->
                HorizontalDivider(color = fg.copy(alpha = 0.1f))
                Row(
                    Modifier.fillMaxWidth().clickable { onClose(); act() }.padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(ic, null, tint = fg)
                    Spacer(Modifier.width(16.dp))
                    Text(t, style = MaterialTheme.typography.titleMedium, color = fg)
                }
            }
        }
    }
}

@Composable
fun ReaderBar(book: Book, bg: Color, fg: Color, accent: Color, left: Int, onBack: () -> Unit, onMenu: () -> Unit, onSettings: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(bg)) {
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 18.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver", tint = fg) }
            Column(Modifier.weight(1f)) {
                Text(book.title, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                if (book.author.isNotBlank()) {
                    Text(book.author, color = fg.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            if (left > 0) Text(mmss(left), color = accent, fontSize = 13.sp, modifier = Modifier.padding(end = 4.dp))
            IconButton(onClick = onMenu) { Icon(Icons.Outlined.Menu, "Menú", tint = fg) }
            IconButton(onClick = onSettings) { Icon(Icons.Outlined.Settings, "Ajustes de lectura", tint = fg) }
        }
        HorizontalDivider(color = fg.copy(alpha = 0.12f))
    }
}
