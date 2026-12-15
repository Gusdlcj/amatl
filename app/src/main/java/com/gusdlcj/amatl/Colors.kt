package com.gusdlcj.amatl

import androidx.compose.ui.graphics.Color

data class AccentOpt(val key: String, val name: String, val light: Color, val dark: Color, val swatch: Color = light)

val ACCENTS = listOf(
    AccentOpt("amate", "Amate", Color(0xFF66734F), Color(0xFF9AA989), Color(0xFF66734F)),
    AccentOpt("gold", "Oro mate", Color(0xFFB8942F), Color(0xFFD0AE61), Color(0xFFB8942F)),
    AccentOpt("paper", "Papel", Color(0xFF8A7C66), Color(0xFFC9BCA4), Color(0xFFD8CBB5)),
    AccentOpt("ink", "Tinta", Color(0xFF4D4941), Color(0xFFB5AE9F), Color(0xFF4D4941)),
    AccentOpt("wood", "Madera", Color(0xFF805B43), Color(0xFFB58C68), Color(0xFF805B43)),
    AccentOpt("emerald", "Esmeralda", Color(0xFF36745C), Color(0xFF91AA91), Color(0xFF36745C))
)

fun accentOf(key: String): AccentOpt = ACCENTS.firstOrNull { it.key == key } ?: ACCENTS[1]
