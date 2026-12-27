package com.gusdlcj.amatl

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Cover2(b: Book, mod: Modifier) {
    val ctx = LocalContext.current
    val a = MaterialTheme.colorScheme.primary
    val bmp = remember(b.id) {
        if (b.hasCover) BitmapFactory.decodeFile(Library.coverFile(ctx, b).path)?.asImageBitmap() else null
    }
    Box(mod.clip(RoundedCornerShape(3.dp)).background(a.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
        if (bmp != null) Image(bmp, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Icon(Icons.Outlined.MenuBook, null, tint = a)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BookItem(b: Book, index: Int, onOpen: () -> Unit, onLong: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.98f else 1f, tween(120), label = "bk")
    val appear = remember { Animatable(0f) }
    LaunchedEffect(b.id) { appear.animateTo(1f, tween(260, delayMillis = (index % 6) * 30)) }
    Column(
        Modifier.graphicsLayer {
            scaleX = sc
            scaleY = sc
            alpha = appear.value
            translationY = (1f - appear.value) * 4.dp.toPx()
        }.combinedClickable(interactionSource = src, indication = null, onClick = onOpen, onLongClick = onLong)
    ) {
        Cover2(b, Modifier.fillMaxWidth().aspectRatio(2f / 3f))
        Spacer(Modifier.height(8.dp))
        Text(b.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
        if (b.author.isNotBlank()) {
            Text(b.author, maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
        }
    }
}

@Composable
fun FilterRow(labels: List<String>, sel: Int, onSel: (Int) -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        labels.forEachIndexed { i, t ->
            val on = i == sel
            val col by animateColorAsState(if (on) fg else fg.copy(alpha = 0.6f), tween(200), label = "ft")
            val line by animateColorAsState(if (on) accent else Color.Transparent, tween(200), label = "fl")
            Column(
                Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSel(i) }
            ) {
                Text(t, color = col, style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal)
                Spacer(Modifier.height(6.dp))
                Box(Modifier.height(2.dp).width(24.dp).background(line))
            }
        }
    }
}
