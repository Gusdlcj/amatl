package com.gusdlcj.amatl

import androidx.compose.foundation.border
import android.content.Intent
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

const val COFFEE_URL = ""

@Composable
fun SupportScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        EditorialHeader("Apoyo", onBack)
        EdSection("Comparte, apoya o reporta")
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(6.dp)).border(1.dp, fg.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
        ) {
            PrefRow2(Icons.Outlined.PersonAdd, "Comparte con un amigo", "", false) {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT,
                        "Estoy leyendo con Amatl, un lector de libros gratis y de código abierto: " + REPO)
                }
                ctx.startActivity(Intent.createChooser(send, "Compartir Amatl"))
            }
            HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = fg.copy(alpha = 0.08f))
            PrefRow2(Icons.Outlined.Star, "Ver el código y dar una estrella", "", false) { openUrl(ctx, REPO) }
            HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = fg.copy(alpha = 0.08f))
            PrefRow2(Icons.Outlined.LocalCafe, "Invítame un café", "", COFFEE_URL.isBlank()) { openUrl(ctx, COFFEE_URL) }
            HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = fg.copy(alpha = 0.08f))
            PrefRow2(Icons.Outlined.BugReport, "Informar de un problema", "", false) { openUrl(ctx, REPO + "/issues") }
        }
        Spacer(Modifier.height(32.dp))
        Column(Modifier.fillMaxWidth().padding(horizontal = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(120.dp).clip(CircleShape).background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.LocalCafe, null, Modifier.size(60.dp), tint = accent)
            }
            Spacer(Modifier.height(20.dp))
            Text("Gracias por estar aquí", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text("Amatl es gratis, de código abierto y sin anuncios. Si te ayuda a leer, una estrella en GitHub o un café me alegra el día.",
                textAlign = TextAlign.Center, color = fg.copy(alpha = 0.7f))
        }
        Spacer(Modifier.height(40.dp))
    }
}
