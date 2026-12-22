package com.gusdlcj.amatl

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun Head(t: String) {
    Text(t, Modifier.reveal().padding(top = 44.dp, bottom = 12.dp), fontFamily = Literata, fontSize = 26.sp,
        color = MaterialTheme.colorScheme.onSurface)
}

@Composable
private fun Body(t: String, d: Int = 0) {
    Text(t, Modifier.reveal(d).padding(vertical = 8.dp), fontFamily = Literata, fontSize = 17.sp, lineHeight = 29.sp,
        color = MaterialTheme.colorScheme.onSurface)
}

@Composable
fun WhatIsAmatl(onBack: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        IconButton(onClick = onBack, Modifier.padding(start = 8.dp, top = 8.dp)) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver", tint = fg)
        }
        Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            Text("Amatl.", Modifier.reveal(120), fontFamily = Literata, fontSize = 56.sp, color = fg)
            Text("Una historia escrita en papel.", Modifier.reveal(250).padding(top = 4.dp), fontFamily = Literata,
                fontStyle = FontStyle.Italic, fontSize = 22.sp, color = fg.copy(alpha = 0.8f))
        }
        Spacer(Modifier.height(16.dp))
        AmateImage(Modifier.fillMaxWidth(0.9f).align(Alignment.CenterHorizontally)
            .reveal().clip(RoundedCornerShape(8.dp)))
        Text("Papel amate, tradición artesanal mesoamericana. Fotografía: Hilos en Nogada.", Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
        Column(Modifier.padding(horizontal = 20.dp)) {
            Head("¿Qué es Amatl?")
            Body("Amatl es una palabra de origen náhuatl relacionada con el papel. Su historia está vinculada con una de las tradiciones más antiguas de Mesoamérica: la elaboración artesanal del papel amate.")
            Body("Este material, creado a partir de fibras de corteza vegetal, fue utilizado durante siglos para escribir, representar historias, conservar conocimientos y transmitir la memoria de distintas culturas.")
            Head("¿Por qué existe Amatl?")
            Body("Amatl nace de una idea sencilla: recuperar el placer de leer. En un mundo lleno de distracciones, notificaciones y contenido inmediato, queremos ofrecer un espacio donde puedas detenerte, abrir un libro y disfrutar de la lectura a tu propio ritmo.")
            Text("No buscamos que leas más rápido. Buscamos que disfrutes más lo que lees.",
                Modifier.reveal().padding(vertical = 16.dp), fontFamily = Literata, fontStyle = FontStyle.Italic,
                fontSize = 21.sp, lineHeight = 31.sp, color = accent)
            Head("Nuestra filosofía")
            Body("Leer con calma. Subrayar lo que importa. Amatl busca ser una biblioteca personal, sencilla y accesible, donde tus libros tengan un lugar y puedas regresar a ellos cuando quieras.")
            Body("Porque cada libro guarda algo más que palabras. Guarda ideas, recuerdos y mundos que merecen ser descubiertos.")
            HorizontalDivider(Modifier.padding(top = 44.dp), color = fg.copy(alpha = 0.14f))
            Text("Leer con calma.\nSubrayar lo que importa.", Modifier.fillMaxWidth().reveal().padding(vertical = 40.dp),
                fontFamily = Literata, fontStyle = FontStyle.Italic, fontSize = 26.sp, lineHeight = 36.sp,
                textAlign = TextAlign.Center, color = fg)
        }
        Spacer(Modifier.height(32.dp))
    }
}
