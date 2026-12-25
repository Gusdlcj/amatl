package com.gusdlcj.amatl

import androidx.compose.ui.graphics.Color

data class AccentOpt(val key: String, val name: String, val light: Color, val dark: Color, val swatch: Color = light)

val ACCENTS = listOf(AccentOpt("paper", "Papel y Tinta", Color(0xFF8A7C66), Color(0xFFB5AE9F)))

fun accentOf(key: String): AccentOpt = ACCENTS[0]
