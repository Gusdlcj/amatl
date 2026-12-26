package com.gusdlcj.amatl

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

sealed class GOp
class GDisc(val x: Float, val y: Float, val r: Float) : GOp()
class GRing(val x: Float, val y: Float, val r: Float, val w: Float) : GOp()
class GLine(val x1: Float, val y1: Float, val x2: Float, val y2: Float, val w: Float) : GOp()
class GPoly(val pts: FloatArray, val closed: Boolean, val fill: Boolean, val w: Float) : GOp()
class Glyph(val name: String, val ops: List<GOp>)

private fun DrawScope.drawOps(g: Glyph, topLeft: Offset, size: Float, color: Color, extra: Float) {
    val k = size / 100f
    val e = extra * k
    for (op in g.ops) {
        when (op) {
            is GDisc -> drawCircle(color, op.r * k + e / 2f, Offset(topLeft.x + op.x * k, topLeft.y + op.y * k))
            is GRing -> drawCircle(
                color, op.r * k, Offset(topLeft.x + op.x * k, topLeft.y + op.y * k),
                style = Stroke(width = op.w * k + e)
            )
            is GLine -> drawLine(
                color, Offset(topLeft.x + op.x1 * k, topLeft.y + op.y1 * k),
                Offset(topLeft.x + op.x2 * k, topLeft.y + op.y2 * k), strokeWidth = op.w * k + e, cap = StrokeCap.Round
            )
            is GPoly -> {
                val p = Path()
                var i = 0
                while (i + 1 < op.pts.size) {
                    val x = topLeft.x + op.pts[i] * k
                    val y = topLeft.y + op.pts[i + 1] * k
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                    i += 2
                }
                if (op.closed) p.close()
                if (op.fill) {
                    drawPath(p, color)
                    if (e > 0f) drawPath(p, color, style = Stroke(width = e, cap = StrokeCap.Round, join = StrokeJoin.Round))
                } else {
                    drawPath(p, color, style = Stroke(width = op.w * k + e, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
}

fun DrawScope.drawGlyph(g: Glyph, topLeft: Offset, size: Float, color: Color, halo: Color = Color.Unspecified) {
    if (halo != Color.Unspecified) drawOps(g, topLeft, size, halo, 7f)
    drawOps(g, topLeft, size, color, 0f)
}

@Composable
fun GlyphIcon(g: Glyph, dp: Dp, color: Color, modifier: Modifier = Modifier, halo: Color = Color.Unspecified) {
    Canvas(modifier.size(dp)) { drawGlyph(g, Offset.Zero, this.size.minDimension, color, halo) }
}

val G_SOL = Glyph("sol", listOf(
    GDisc(50.0f, 50.0f, 13.0f),
    GRing(50.0f, 50.0f, 24.0f, 6.0f),
    GLine(84.0f, 50.0f, 96.0f, 50.0f, 7.0f),
    GLine(79.4f, 67.0f, 89.8f, 73.0f, 7.0f),
    GLine(67.0f, 79.4f, 73.0f, 89.8f, 7.0f),
    GLine(50.0f, 84.0f, 50.0f, 96.0f, 7.0f),
    GLine(33.0f, 79.4f, 27.0f, 89.8f, 7.0f),
    GLine(20.6f, 67.0f, 10.2f, 73.0f, 7.0f),
    GLine(16.0f, 50.0f, 4.0f, 50.0f, 7.0f),
    GLine(20.6f, 33.0f, 10.2f, 27.0f, 7.0f),
    GLine(33.0f, 20.6f, 27.0f, 10.2f, 7.0f),
    GLine(50.0f, 16.0f, 50.0f, 4.0f, 7.0f),
    GLine(67.0f, 20.6f, 73.0f, 10.2f, 7.0f),
    GLine(79.4f, 33.0f, 89.8f, 27.0f, 7.0f)
))

val G_FLOR = Glyph("flor", listOf(
    GRing(50.0f, 50.0f, 17.0f, 7.0f),
    GDisc(50.0f, 50.0f, 6.0f),
    GLine(79.0f, 50.0f, 92.0f, 50.0f, 13.0f),
    GLine(70.5f, 70.5f, 79.7f, 79.7f, 13.0f),
    GLine(50.0f, 79.0f, 50.0f, 92.0f, 13.0f),
    GLine(29.5f, 70.5f, 20.3f, 79.7f, 13.0f),
    GLine(21.0f, 50.0f, 8.0f, 50.0f, 13.0f),
    GLine(29.5f, 29.5f, 20.3f, 20.3f, 13.0f),
    GLine(50.0f, 21.0f, 50.0f, 8.0f, 13.0f),
    GLine(70.5f, 29.5f, 79.7f, 20.3f, 13.0f)
))

val G_CARACOL = Glyph("caracol", listOf(
    GPoly(floatArrayOf(53.0f, 50.0f, 53.4f, 50.7f, 53.6f, 51.6f, 53.6f, 52.7f, 53.3f, 53.7f, 52.7f, 54.7f, 51.7f, 55.7f, 50.6f, 56.4f, 49.1f, 56.8f, 47.6f, 57.0f, 45.9f, 56.7f, 44.2f, 56.1f, 42.7f, 55.0f, 41.3f, 53.5f, 40.3f, 51.7f, 39.7f, 49.6f, 39.5f, 47.3f, 39.9f, 45.0f, 40.8f, 42.6f, 42.3f, 40.5f, 44.2f, 38.6f, 46.6f, 37.2f, 49.4f, 36.3f, 52.3f, 36.0f, 55.4f, 36.3f, 58.4f, 37.4f, 61.3f, 39.1f, 63.7f, 41.4f, 65.7f, 44.4f, 67.0f, 47.7f, 67.6f, 51.4f, 67.4f, 55.2f, 66.3f, 59.0f, 64.4f, 62.5f, 61.8f, 65.7f, 58.4f, 68.2f, 54.5f, 70.1f, 50.2f, 71.0f, 45.6f, 71.1f, 41.1f, 70.1f, 36.8f, 68.2f, 32.9f, 65.3f, 29.6f, 61.6f, 27.2f, 57.2f, 25.7f, 52.3f, 25.2f, 47.1f, 25.9f, 41.8f, 27.8f, 36.6f, 30.8f, 31.9f, 34.7f, 27.9f, 39.5f, 24.7f, 45.0f, 22.6f, 50.9f, 21.7f, 57.0f, 22.0f, 62.9f, 23.7f, 68.5f, 26.6f, 73.3f, 30.7f, 77.3f, 35.8f, 80.2f, 41.7f, 81.7f, 48.3f, 81.9f, 55.0f, 80.5f, 61.8f, 77.8f, 68.2f, 73.7f, 74.0f, 68.3f, 78.9f, 62.0f, 82.5f, 55.0f, 84.8f, 47.5f, 85.6f, 39.9f, 84.7f, 32.6f, 82.2f, 25.9f, 78.2f, 20.1f, 72.8f, 15.5f, 66.2f, 12.4f, 58.7f, 10.9f, 50.6f, 11.2f, 42.3f, 13.2f, 34.1f, 17.0f, 26.4f, 22.4f, 19.7f, 29.1f, 14.1f, 37.0f, 10.1f), false, false, 8.0f)
))

val G_CRUZ = Glyph("cruz", listOf(
    GPoly(floatArrayOf(38.0f, 10.0f, 62.0f, 10.0f, 62.0f, 38.0f, 90.0f, 38.0f, 90.0f, 62.0f, 62.0f, 62.0f, 62.0f, 90.0f, 38.0f, 90.0f, 38.0f, 62.0f, 10.0f, 62.0f, 10.0f, 38.0f, 38.0f, 38.0f), true, false, 6.5f),
    GRing(50.0f, 50.0f, 10.0f, 5.0f),
    GDisc(50.0f, 50.0f, 3.5f)
))

val G_ESCUDO = Glyph("escudo", listOf(
    GRing(50.0f, 50.0f, 41.0f, 7.0f),
    GRing(50.0f, 50.0f, 25.0f, 5.0f),
    GDisc(50.0f, 50.0f, 9.0f),
    GLine(75.0f, 50.0f, 91.0f, 50.0f, 6.0f),
    GLine(50.0f, 75.0f, 50.0f, 91.0f, 6.0f),
    GLine(25.0f, 50.0f, 9.0f, 50.0f, 6.0f),
    GLine(50.0f, 25.0f, 50.0f, 9.0f, 6.0f)
))

val G_DIAMANTE = Glyph("diamante", listOf(
    GPoly(floatArrayOf(50.0f, 20.0f, 80.0f, 50.0f, 50.0f, 80.0f, 20.0f, 50.0f), true, false, 7.0f),
    GDisc(50.0f, 50.0f, 7.0f),
    GLine(87.0f, 50.0f, 97.0f, 50.0f, 7.0f),
    GLine(50.0f, 87.0f, 50.0f, 97.0f, 7.0f),
    GLine(13.0f, 50.0f, 3.0f, 50.0f, 7.0f),
    GLine(50.0f, 13.0f, 50.0f, 3.0f, 7.0f),
    GLine(71.9f, 71.9f, 80.4f, 80.4f, 6.0f),
    GLine(28.1f, 71.9f, 19.6f, 80.4f, 6.0f),
    GLine(28.1f, 28.1f, 19.6f, 19.6f, 6.0f),
    GLine(71.9f, 28.1f, 80.4f, 19.6f, 6.0f)
))

val G_OBSIDIANA = Glyph("obsidiana", listOf(
    GPoly(floatArrayOf(50.0f, 8.0f, 78.0f, 62.0f, 78.0f, 92.0f, 22.0f, 92.0f, 22.0f, 62.0f), true, false, 7.0f),
    GPoly(floatArrayOf(50.0f, 38.0f, 61.0f, 66.0f, 39.0f, 66.0f), true, true, 0.0f)
))

val G_OJO = Glyph("ojo", listOf(
    GPoly(floatArrayOf(10.0f, 50.0f, 10.5f, 46.6f, 12.0f, 43.2f, 14.4f, 40.0f, 17.6f, 37.1f, 21.7f, 34.4f, 26.5f, 32.2f, 31.8f, 30.4f, 37.6f, 29.1f, 43.7f, 28.3f, 50.0f, 28.0f, 56.3f, 28.3f, 62.4f, 29.1f, 68.2f, 30.4f, 73.5f, 32.2f, 78.3f, 34.4f, 82.4f, 37.1f, 85.6f, 40.0f, 88.0f, 43.2f, 89.5f, 46.6f, 90.0f, 50.0f, 89.5f, 53.4f, 88.0f, 56.8f, 85.6f, 60.0f, 82.4f, 62.9f, 78.3f, 65.6f, 73.5f, 67.8f, 68.2f, 69.6f, 62.4f, 70.9f, 56.3f, 71.7f, 50.0f, 72.0f, 43.7f, 71.7f, 37.6f, 70.9f, 31.8f, 69.6f, 26.5f, 67.8f, 21.7f, 65.6f, 17.6f, 62.9f, 14.4f, 60.0f, 12.0f, 56.8f, 10.5f, 53.4f), true, false, 6.5f),
    GRing(50.0f, 50.0f, 11.0f, 5.5f),
    GDisc(50.0f, 50.0f, 4.5f),
    GLine(20.0f, 32.4f, 14.0f, 21.4f, 6.0f),
    GLine(20.0f, 67.6f, 14.0f, 78.6f, 6.0f),
    GLine(35.0f, 26.6f, 32.0f, 15.6f, 6.0f),
    GLine(35.0f, 73.4f, 32.0f, 84.4f, 6.0f),
    GLine(50.0f, 25.0f, 50.0f, 14.0f, 6.0f),
    GLine(50.0f, 75.0f, 50.0f, 86.0f, 6.0f),
    GLine(65.0f, 26.6f, 68.0f, 15.6f, 6.0f),
    GLine(65.0f, 73.4f, 68.0f, 84.4f, 6.0f),
    GLine(80.0f, 32.4f, 86.0f, 21.4f, 6.0f),
    GLine(80.0f, 67.6f, 86.0f, 78.6f, 6.0f)
))

val G_GRECA = Glyph("greca", listOf(
    GPoly(floatArrayOf(14.0f, 86.0f, 14.0f, 14.0f, 86.0f, 14.0f, 86.0f, 86.0f, 36.0f, 86.0f, 36.0f, 36.0f, 64.0f, 36.0f, 64.0f, 64.0f, 50.0f, 64.0f), false, false, 8.0f)
))

val G_PIRAMIDE = Glyph("piramide", listOf(
    GPoly(floatArrayOf(8.0f, 90.0f, 8.0f, 74.0f, 22.0f, 74.0f, 22.0f, 58.0f, 36.0f, 58.0f, 36.0f, 42.0f, 64.0f, 42.0f, 64.0f, 58.0f, 78.0f, 58.0f, 78.0f, 74.0f, 92.0f, 74.0f, 92.0f, 90.0f), true, false, 7.0f),
    GPoly(floatArrayOf(43.0f, 42.0f, 43.0f, 26.0f, 57.0f, 26.0f, 57.0f, 42.0f), false, false, 7.0f),
    GDisc(50.0f, 11.0f, 6.0f)
))

val G_QUINCUNCE = Glyph("quincunce", listOf(
    GRing(50.0f, 23.0f, 14.0f, 7.0f),
    GRing(50.0f, 77.0f, 14.0f, 7.0f),
    GRing(23.0f, 50.0f, 14.0f, 7.0f),
    GRing(77.0f, 50.0f, 14.0f, 7.0f),
    GDisc(50.0f, 50.0f, 11.0f)
))

val ALL_GLYPHS = listOf(G_SOL, G_FLOR, G_CARACOL, G_CRUZ, G_ESCUDO, G_DIAMANTE, G_OBSIDIANA, G_OJO, G_GRECA, G_PIRAMIDE, G_QUINCUNCE)
