package com.gusdlcj.amatl

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MedalCard(r: MedalRes, fmt: SimpleDateFormat, modifier: Modifier, onClick: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    Column(
        modifier.clip(RoundedCornerShape(6.dp)).background(fg.copy(alpha = 0.07f))
            .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MedalArt(r.def, 84.dp, !r.ok)
        Spacer(Modifier.height(12.dp))
        Text(r.def.title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
            color = if (r.ok) fg else fg.copy(alpha = 0.6f))
        Text(if (r.ok) fmt.format(Date(r.date)) else "Por conseguir",
            style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.5f))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedalSheet(r: MedalRes, fmt: SimpleDateFormat, onClose: () -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val fg = MaterialTheme.colorScheme.onSurface
    var rot by remember { mutableStateOf(0f) }
    ModalBottomSheet(
        onDismissRequest = onClose, sheetState = state,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).navigationBarsPadding().padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Box(Modifier.pointerInput(Unit) { detectHorizontalDragGestures { _, d -> rot += d * 0.5f } }) {
                MedalArt(r.def, 220.dp, !r.ok, rot)
            }
            Spacer(Modifier.height(20.dp))
            Text("Arrastra la medalla para girarla", style = MaterialTheme.typography.bodySmall,
                color = fg.copy(alpha = 0.5f))
            Spacer(Modifier.height(24.dp))
            Text(r.def.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(r.def.desc, textAlign = TextAlign.Center, color = fg.copy(alpha = 0.8f))
            Spacer(Modifier.height(20.dp))
            Text(if (r.ok) "Conseguida el " + fmt.format(Date(r.date)) else "Aún por conseguir",
                style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.5f))
        }
    }
}
