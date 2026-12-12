package com.gusdlcj.amatl

import androidx.compose.ui.graphics.Color

data class AccentOpt(val key: String, val name: String, val light: Color, val dark: Color)

val ACCENTS = listOf(
    AccentOpt("gold", "Oro", Color(0xFFA5801F), Color(0xFFD4AF5A)),
    AccentOpt("terra", "Terracota", Color(0xFFB23A22), Color(0xFFE07A5F)),
    AccentOpt("green", "Salvia", Color(0xFF4F7A57), Color(0xFF8DBB95)),
    AccentOpt("blue", "Azul", Color(0xFF3B6FD4), Color(0xFF8FAEF0)),
    AccentOpt("violet", "Violeta", Color(0xFF7E57C2), Color(0xFFB79CE8)),
    AccentOpt("rose", "Rosa", Color(0xFFC2456E), Color(0xFFEE8AA8)),
    AccentOpt("teal", "Turquesa", Color(0xFF00838F), Color(0xFF4DD0E1)),
    AccentOpt("orange", "Naranja", Color(0xFFE65100), Color(0xFFFFA45C)),
    AccentOpt("lime", "Lima", Color(0xFF7C8B00), Color(0xFFC6D84A)),
    AccentOpt("indigo", "Índigo", Color(0xFF3949AB), Color(0xFF9FA8DA)),
    AccentOpt("brown", "Café", Color(0xFF6D4C41), Color(0xFFBCAAA4)),
    AccentOpt("red", "Rojo", Color(0xFFC62828), Color(0xFFEF7B7B))
)

fun accentOf(key: String): AccentOpt = ACCENTS.firstOrNull { it.key == key } ?: ACCENTS[0]
