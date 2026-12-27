package com.gusdlcj.amatl

import androidx.compose.foundation.border
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

object ScanCfg {
    var ignored: Set<String> = emptySet()
    var minBytes: Long = 2048L
    var formats: Set<String> = setOf("epub", "pdf", "cbz")

    fun load(c: Context) {
        val p = c.getSharedPreferences("amatl", Context.MODE_PRIVATE)
        ignored = (p.getString("s_ignored", "") ?: "").split("\n").map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
        minBytes = p.getLong("s_min", 2048L)
        formats = (p.getString("s_formats", "epub,pdf,cbz") ?: "epub,pdf,cbz").split(",").filter { it.isNotEmpty() }.toSet()
    }
}
