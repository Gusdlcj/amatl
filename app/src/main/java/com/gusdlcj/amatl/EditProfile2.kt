package com.gusdlcj.amatl

import android.content.Context
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun EditProfileScreen2(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    val shape = RoundedCornerShape(6.dp)
    var name by remember { mutableStateOf(sp.getString("p_name", "Lector") ?: "Lector") }
    var user by remember { mutableStateOf(sp.getString("p_user", "lector") ?: "lector") }
    var badge by remember { mutableStateOf(sp.getInt("p_badge", -1)) }
    var goal by remember { mutableStateOf(Stats.goal(ctx)) }
    Column(Modifier.fillMaxSize()) {
        EditorialHeader("Editar perfil", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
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
                        Modifier.padding(start = 8.dp).size(44.dp).clip(shape)
                            .then(if (on) Modifier.border(2.dp, fg, shape) else Modifier)
                            .clickable { badge = if (on) -1 else i; sp.edit().putInt("p_badge", badge).apply() },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.Verified, null, Modifier.size(30.dp), tint = c) }
                }
            }
            HorizontalDivider(Modifier.padding(horizontal = 24.dp), color = fg.copy(alpha = 0.12f))
            Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Meta diaria", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                StepBtn(Icons.Outlined.Remove) { goal = (goal - 5).coerceAtLeast(5); Stats.setGoal(ctx, goal) }
                Text(goal.toString() + " min", Modifier.width(84.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
                StepBtn(Icons.Outlined.Add) { goal = (goal + 5).coerceAtMost(240); Stats.setGoal(ctx, goal) }
            }
        }
        Button(onClick = onBack, shape = shape, modifier = Modifier.fillMaxWidth().padding(20.dp).height(54.dp)) { Text("Listo") }
    }
}
