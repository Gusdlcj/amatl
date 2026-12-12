package com.gusdlcj.amatl

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

val BADGES = listOf(Color(0xFFD4AF5A), Color(0xFF3B9BF0), Color(0xFF3FA66B))

@Composable
fun LineField(label: String, value: String, prefix: String, onChange: (String) -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.5f))
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (prefix.isNotEmpty()) Text(prefix + " ", fontSize = 20.sp, color = fg.copy(alpha = 0.5f))
            BasicTextField(
                value = value, onValueChange = onChange, singleLine = true,
                textStyle = TextStyle(color = fg, fontSize = 20.sp),
                cursorBrush = SolidColor(fg), modifier = Modifier.weight(1f)
            )
        }
        HorizontalDivider(Modifier.padding(top = 10.dp), color = fg.copy(alpha = 0.12f))
    }
}

@Composable
fun StepBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    Box(
        Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(fg.copy(alpha = 0.08f)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, Modifier.size(20.dp)) }
}

@Composable
fun EditProfileScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val bg = MaterialTheme.colorScheme.background
    var name by remember { mutableStateOf(sp.getString("p_name", "Lector") ?: "Lector") }
    var user by remember { mutableStateOf(sp.getString("p_user", "lector") ?: "lector") }
    var badge by remember { mutableStateOf(sp.getInt("p_badge", -1)) }
    var goal by remember { mutableStateOf(Stats.goal(ctx)) }
    var ver by remember { mutableStateOf(0) }
    val avatar = remember(ver) { loadImg(ctx, "p_avatar.jpg") }
    val banner = remember(ver) { loadImg(ctx, "p_banner.jpg") }
    val pickAvatar = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { u ->
        if (u != null) scope.launch {
            withContext(Dispatchers.IO) { saveImg(ctx, u, "p_avatar.jpg", 600) }
            ver += 1
        }
    }
    val pickBanner = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { u ->
        if (u != null) scope.launch {
            withContext(Dispatchers.IO) { saveImg(ctx, u, "p_banner.jpg", 1400) }
            ver += 1
        }
    }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(fg.copy(alpha = 0.08f)).clickable(onClick = onBack),
                    contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Close, "Cerrar") }
                Spacer(Modifier.width(14.dp))
                Text("Editar perfil", style = MaterialTheme.typography.titleLarge)
            }
            Box(Modifier.fillMaxWidth().height(215.dp).padding(horizontal = 16.dp)) {
                Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(28.dp))
                    .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.6f), accent.copy(alpha = 0.15f))))) {
                    if (banner != null) Image(banner, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    Box(Modifier.align(Alignment.TopEnd).padding(12.dp).size(44.dp).clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f)).clickable { pickBanner.launch("image/*") },
                        contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Image, "Cambiar portada", tint = Color.White) }
                }
                Box(Modifier.align(Alignment.BottomStart).padding(start = 16.dp).size(104.dp)) {
                    Box(Modifier.fillMaxSize().clip(CircleShape).background(bg).padding(4.dp).clip(CircleShape)
                        .background(accent.copy(alpha = 0.25f)).clickable { pickAvatar.launch("image/*") },
                        contentAlignment = Alignment.Center) {
                        if (avatar != null) Image(avatar, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        else Icon(Icons.Outlined.Person, null, Modifier.size(46.dp), tint = accent)
                    }
                    Box(Modifier.align(Alignment.BottomEnd).size(36.dp).clip(CircleShape).background(bg)
                        .border(1.dp, fg.copy(alpha = 0.25f), CircleShape).clickable { pickAvatar.launch("image/*") },
                        contentAlignment = Alignment.Center) { Icon(Icons.Outlined.PhotoCamera, "Cambiar foto", Modifier.size(18.dp)) }
                }
                Row(Modifier.align(Alignment.BottomStart).padding(start = 130.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { File(ctx.filesDir, "p_avatar.jpg").delete(); ver += 1 },
                        contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Quitar foto", color = fg.copy(alpha = 0.7f)) }
                    Text("·", color = fg.copy(alpha = 0.5f))
                    TextButton(onClick = { File(ctx.filesDir, "p_banner.jpg").delete(); ver += 1 },
                        contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Quitar portada", color = fg.copy(alpha = 0.7f)) }
                }
            }
            Spacer(Modifier.height(8.dp))
            LineField("NOMBRE", name, "") { name = it.take(30); sp.edit().putString("p_name", name).apply() }
            LineField("NOMBRE DE USUARIO", user, "@") {
                user = it.filter { ch -> ch.isLetterOrDigit() || ch == '_' }.take(20).lowercase()
                sp.edit().putString("p_user", user).apply()
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Insignia", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                BADGES.forEachIndexed { i, c ->
                    val on = badge == i
                    Box(
                        Modifier.padding(start = 10.dp).size(48.dp).clip(CircleShape)
                            .then(if (on) Modifier.border(2.dp, fg, CircleShape) else Modifier)
                            .clickable { badge = if (on) -1 else i; sp.edit().putInt("p_badge", badge).apply() },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.Verified, null, Modifier.size(34.dp), tint = c) }
                }
            }
            HorizontalDivider(Modifier.padding(horizontal = 24.dp), color = fg.copy(alpha = 0.12f))
            Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Meta diaria", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                StepBtn(Icons.Outlined.Remove) { goal = (goal - 5).coerceAtLeast(5); Stats.setGoal(ctx, goal) }
                Text(goal.toString() + " min", Modifier.width(84.dp), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium)
                StepBtn(Icons.Outlined.Add) { goal = (goal + 5).coerceAtMost(240); Stats.setGoal(ctx, goal) }
            }
            Spacer(Modifier.height(16.dp))
        }
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).height(60.dp),
            shape = RoundedCornerShape(30.dp)
        ) { Text("Listo", style = MaterialTheme.typography.titleMedium) }
    }
}
