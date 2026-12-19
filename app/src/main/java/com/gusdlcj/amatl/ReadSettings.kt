package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun ReadSettings(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val appBg = MaterialTheme.colorScheme.background
    var rp by remember { mutableStateOf(loadRp(ctx)) }
    var orient by remember { mutableStateOf(sp.getString("r_orient", "auto") ?: "auto") }
    var size by remember { mutableStateOf(rp.size.toFloat()) }
    var line by remember { mutableStateOf(rp.line) }
    var margin by remember { mutableStateOf(rp.margin.toFloat()) }
    fun upd(n: ReaderPrefs) { rp = n; saveRp(ctx, n) }
    val (pbg, pfg) = readerColors(rp.theme, appBg, fg)
    val fam = when (rp.font) {
        "sans", "roboto", "droidsans", "myriad" -> FontFamily.SansSerif
        "courier" -> FontFamily.Monospace
        else -> FontFamily.Serif
    }
    val card = fg.copy(alpha = 0.07f)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        EditorialHeader("Libros y lectura", onBack)
        EdSection("Vista previa")
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(6.dp)).background(pbg).padding(20.dp)) {
            Text("Era un día frío y brillante de abril y los relojes daban las trece.", color = pfg,
                fontSize = size.sp, lineHeight = (size * line).sp, fontFamily = fam)
        }
        EdSection("Texto")
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(6.dp)).border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(16.dp)) {
            SliderRow(Icons.Outlined.TextFields, "Tamaño de letra", size, 12f..34f, size.roundToInt().toString(), accent, fg,
                { size = it }, { upd(rp.copy(size = size.roundToInt())) })
            SliderRow(Icons.Outlined.FormatLineSpacing, "Interlineado", line, 1.2f..2.4f,
                "%.1f".format((line * 10).roundToInt() / 10f), accent, fg,
                { line = it }, { upd(rp.copy(line = (line * 10).roundToInt() / 10f)) })
            SliderRow(Icons.Outlined.SwapHoriz, "Márgenes", margin, 6f..60f, margin.roundToInt().toString(), accent, fg,
                { margin = it }, { upd(rp.copy(margin = margin.roundToInt())) })
        }
        EdSection("Fuente")
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(6.dp)).border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(16.dp)) {
            FontPicker(Modifier.fillMaxWidth(), rp.font) { upd(rp.copy(font = it)) }
        }
        EdSection("Tema de lectura")
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(6.dp)).border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("app" to "App", "cream" to "Crema", "sepia" to "Sepia", "dark" to "Oscuro", "amoled" to "AMOLED").forEach { (k, l) ->
                val c = readerColors(k, appBg, fg)
                val sel = rp.theme == k
                Column(Modifier.clickable { upd(rp.copy(theme = k)) }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(c.first)
                        .border(if (sel) 3.dp else 1.dp, if (sel) accent else fg.copy(alpha = 0.3f), CircleShape),
                        contentAlignment = Alignment.Center) { Text("A", color = c.second) }
                    Spacer(Modifier.height(4.dp))
                    Text(l, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        EdSection("Pantalla")
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(6.dp)).border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("Giro al leer", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            Segmented(listOf("auto" to "Sistema", "portrait" to "Vertical", "landscape" to "Horizontal"), orient) {
                orient = it
                sp.edit().putString("r_orient", it).apply()
            }
        }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = {
            val d = ReaderPrefs()
            upd(d)
            size = d.size.toFloat()
            line = d.line
            margin = d.margin.toFloat()
            orient = "auto"
            sp.edit().putString("r_orient", "auto").apply()
        }, Modifier.padding(horizontal = 16.dp)) { Text("Restablecer") }
        Spacer(Modifier.height(32.dp))
    }
}
