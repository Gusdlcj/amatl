package com.gusdlcj.amatl

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

@Composable
fun BrightnessBar(act: Activity, accent: Color, fg: Color, bg: Color) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    var v by remember { mutableStateOf(sp.getFloat("r_bright", -1f)) }
    fun setBr(x: Float) {
        val lp = act.window.attributes
        lp.screenBrightness = x
        act.window.attributes = lp
    }
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(shape).background(bg.copy(alpha = 0.95f))
            .border(1.dp, fg.copy(alpha = 0.12f), shape).padding(start = 8.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { v = -1f; sp.edit().putFloat("r_bright", -1f).apply(); setBr(-1f) }) {
            Icon(Icons.Outlined.WbSunny, "Brillo del sistema", tint = if (v < 0f) accent else fg)
        }
        Slider(
            value = if (v < 0f) 0.5f else v,
            onValueChange = { v = it; setBr(it) },
            onValueChangeFinished = { sp.edit().putFloat("r_bright", v).apply() },
            valueRange = 0.02f..1f,
            colors = SliderDefaults.colors(
                thumbColor = accent, activeTrackColor = accent, inactiveTrackColor = fg.copy(alpha = 0.2f)
            )
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
fun Modifier.pageFlip(state: PagerState, page: Int): Modifier = this
    .zIndex(-page.toFloat())
    .graphicsLayer {
        val off = (state.currentPage - page) + state.currentPageOffsetFraction
        translationX = off * size.width
        if (off > 0f && off < 1f) {
            cameraDistance = 24f * density
            transformOrigin = TransformOrigin(0f, 0.5f)
            rotationY = -off * 85f
        }
        alpha = if (off >= 1f || off <= -1f) 0f else 1f
    }
    .drawWithContent {
        drawContent()
        val off = (state.currentPage - page) + state.currentPageOffsetFraction
        if (off > 0f && off < 1f) drawRect(Color.Black.copy(alpha = 0.35f * off))
    }
