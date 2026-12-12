package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import java.io.File
import java.time.LocalDate
import kotlin.math.cos
import kotlin.math.sin

class MStats(
    val books: Int, val hl: Int, val withNote: Int, val bestRun: Int, val total: Long,
    val today: Long, val goalMin: Int, val bestDay: Long, val formats: Int, val profileOk: Boolean
)

fun computeMStats(c: Context, books: List<Book>): MStats {
    val notes = Notes.load(c)
    var best = 0L
    var run = 0
    var bestRun = 0
    val end = LocalDate.now()
    var d = end.minusDays(364)
    while (!d.isAfter(end)) {
        val s = Stats.day(c, d)
        if (s > best) best = s
        if (s >= 60L) {
            run += 1
            if (run > bestRun) bestRun = run
        } else run = 0
        d = d.plusDays(1)
    }
    val sp = c.getSharedPreferences("amatl", Context.MODE_PRIVATE)
    val nm = sp.getString("p_name", "Lector") ?: "Lector"
    val prof = File(c.filesDir, "p_avatar.jpg").exists() && nm.isNotBlank() && nm != "Lector"
    return MStats(
        books.size, notes.size, notes.count { it.note.isNotBlank() }, bestRun, Stats.total(c),
        Stats.day(c, end), Stats.goal(c), best, books.map { it.format }.toSet().size, prof
    )
}

data class MedalDef(
    val id: String, val icon: ImageVector, val title: String, val desc: String,
    val tier: Int, val hex: Boolean, val ok: (MStats) -> Boolean
)

val MEDALS = listOf(
    MedalDef("first", Icons.Outlined.Flag, "Primer paso", "Bienvenido a Amatl. Esta te la regala la casa.", 0, true) { true },
    MedalDef("book1", Icons.Outlined.MenuBook, "Primer libro", "Agrega tu primer libro a la biblioteca.", 0, false) { it.books >= 1 },
    MedalDef("book5", Icons.Outlined.CollectionsBookmark, "Biblioteca de 5", "Ten 5 libros en tu estante.", 1, true) { it.books >= 5 },
    MedalDef("book15", Icons.Outlined.LibraryBooks, "Estantería llena", "Ten 15 libros en tu estante.", 2, false) { it.books >= 15 },
    MedalDef("hl1", Icons.Outlined.Edit, "Primer subrayado", "Subraya un texto mientras lees.", 0, true) { it.hl >= 1 },
    MedalDef("hl10", Icons.Outlined.BorderColor, "Subrayador", "Haz 10 subrayados.", 1, false) { it.hl >= 10 },
    MedalDef("hl50", Icons.Outlined.FormatQuote, "Coleccionista de citas", "Haz 50 subrayados.", 2, true) { it.hl >= 50 },
    MedalDef("note1", Icons.Outlined.EditNote, "Primera nota", "Escribe una nota en un subrayado.", 0, false) { it.withNote >= 1 },
    MedalDef("note10", Icons.Outlined.Lightbulb, "Pensador", "Escribe 10 notas.", 1, true) { it.withNote >= 10 },
    MedalDef("t10m", Icons.Outlined.Schedule, "Primeros minutos", "Lee 10 minutos en total.", 0, false) { it.total >= 600L },
    MedalDef("t1h", Icons.Outlined.Timer, "Una hora", "Lee 1 hora en total.", 0, true) { it.total >= 3600L },
    MedalDef("t10h", Icons.Outlined.AutoStories, "Diez horas", "Lee 10 horas en total.", 1, false) { it.total >= 36000L },
    MedalDef("t50h", Icons.Outlined.Star, "Lector incansable", "Lee 50 horas en total.", 2, true) { it.total >= 180000L },
    MedalDef("goal", Icons.Outlined.EmojiEvents, "Meta cumplida", "Cumple tu meta diaria de lectura.", 1, false) { it.today >= it.goalMin * 60L },
    MedalDef("run3", Icons.Outlined.LocalFireDepartment, "Racha de 3", "Lee 3 días seguidos.", 0, true) { it.bestRun >= 3 },
    MedalDef("run7", Icons.Outlined.FlashOn, "Racha de 7", "Lee 7 días seguidos.", 1, false) { it.bestRun >= 7 },
    MedalDef("run30", Icons.Outlined.Stars, "Racha de 30", "Lee 30 días seguidos.", 2, true) { it.bestRun >= 30 },
    MedalDef("day2h", Icons.Outlined.Speed, "Maratón", "Lee 2 horas en un solo día.", 2, false) { it.bestDay >= 7200L },
    MedalDef("fmt3", Icons.Outlined.Category, "Todoterreno", "Ten un EPUB, un PDF y un CBZ.", 1, true) { it.formats >= 3 },
    MedalDef("prof", Icons.Outlined.Face, "Perfil completo", "Pon tu nombre y tu foto de perfil.", 0, false) { it.profileOk }
)

data class MedalRes(val def: MedalDef, val ok: Boolean, val date: Long)

fun loadMedals(c: Context, books: List<Book>): List<MedalRes> {
    val st = computeMStats(c, books)
    val p = c.getSharedPreferences("amatl_medals", Context.MODE_PRIVATE)
    val e = p.edit()
    val out = MEDALS.map { m ->
        val now = m.ok(st)
        var t = p.getLong("m_" + m.id, 0L)
        if (now && t == 0L) {
            t = System.currentTimeMillis()
            e.putLong("m_" + m.id, t)
        }
        MedalRes(m, now || t > 0L, t)
    }
    e.apply()
    return out
}

fun tierColors(t: Int): Pair<Color, Color> = when (t) {
    0 -> Color(0xFFE3A76F) to Color(0xFF8C5A33)
    1 -> Color(0xFFEDEDF2) to Color(0xFF8A8A96)
    else -> Color(0xFFF8E0A4) to Color(0xFFC9923A)
}

fun hexPath(cx: Float, cy: Float, r: Float): Path {
    val p = Path()
    for (i in 0..5) {
        val a = Math.toRadians(60.0 * i - 90.0)
        val x = cx + r * cos(a).toFloat()
        val y = cy + r * sin(a).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    return p
}

@Composable
fun MedalArt(m: MedalDef, sz: Dp, locked: Boolean, rot: Float = 0f) {
    val (light, dark) = tierColors(m.tier)
    Box(
        Modifier.size(sz)
            .graphicsLayer { rotationY = rot; cameraDistance = 14f * density }
            .alpha(if (locked) 0.35f else 1f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val c = center
            val a = Brush.linearGradient(listOf(light, dark), Offset(0f, 0f), Offset(size.width, size.height))
            val b = Brush.linearGradient(listOf(dark, light), Offset(0f, 0f), Offset(size.width, size.height))
            listOf(1f to a, 0.86f to b, 0.72f to a).forEach { (k, br) ->
                if (m.hex) drawPath(hexPath(c.x, c.y, r * k), br) else drawCircle(br, r * k, c)
            }
        }
        Icon(m.icon, null, Modifier.size(sz * 0.36f), tint = Color(0xFF5B3A29))
    }
}
