package com.gusdlcj.amatl

private fun g(m: MatchResult, i: Int): String = m.groupValues[i]
private fun pl(n: String, a: String, b: String): String = if (n == "1") a else b

private val GREET = mapOf("Buenos días" to "Good morning", "Buenas tardes" to "Good afternoon", "Buenas noches" to "Good evening")
private val KIND = mapOf("LECTURA" to "READING", "NOTA" to "NOTE", "SUBRAYADO" to "HIGHLIGHT", "MEDALLA" to "MEDAL")
private val UNITS = listOf(
    "libros" to "books", "libro" to "book", "subrayados" to "highlights", "subrayado" to "highlight",
    "notas" to "notes", "nota" to "note", "días" to "days", "día" to "day", "horas" to "hours",
    "hora" to "hour", "minutos" to "minutes", "minuto" to "minute"
)

private fun units(s: String): String {
    var r = s
    for ((a, b) in UNITS) r = r.replace(Regex("\\b" + a + "\\b"), b)
    return r
}

private val RULES_A: List<Pair<Regex, (MatchResult) -> String>> = listOf(
    Regex("^(Buenos días|Buenas tardes|Buenas noches)(?:, (.+))?\\.$") to { m: MatchResult ->
        (GREET[g(m, 1)] ?: g(m, 1)) + (if (g(m, 2).isNotEmpty()) ", " + g(m, 2) else "") + "."
    },
    Regex("^(\\d+) libros? en tu (biblioteca|estantería)$") to { m: MatchResult ->
        g(m, 1) + pl(g(m, 1), " book", " books") + " in your " + (if (g(m, 2) == "biblioteca") "library" else "shelf")
    },
    Regex("^(\\d+) libros?$") to { m: MatchResult -> g(m, 1) + pl(g(m, 1), " book", " books") },
    Regex("^(\\d+) resultados?$") to { m: MatchResult -> g(m, 1) + pl(g(m, 1), " result", " results") },
    Regex("^(\\d+) seleccionados?$") to { m: MatchResult -> g(m, 1) + " selected" },
    Regex("^(\\d+) subrayados?$") to { m: MatchResult -> g(m, 1) + pl(g(m, 1), " highlight", " highlights") },
    Regex("^(\\d+) carpetas? ignoradas?$") to { m: MatchResult ->
        g(m, 1) + pl(g(m, 1), " ignored folder", " ignored folders")
    },
    Regex("^(\\d+) de (\\d+) conseguidas$") to { m: MatchResult -> g(m, 1) + " of " + g(m, 2) + " earned" },
    Regex("^(\\d+) de (\\d+) · Ver todas$") to { m: MatchResult -> g(m, 1) + " of " + g(m, 2) + " · See all" },
    Regex("^(\\d+) de (\\d+)$") to { m: MatchResult -> g(m, 1) + " of " + g(m, 2) },
    Regex("^(\\d[\\d.,]*\\s?(?:h|min|s)(?:\\s\\d+\\s?(?:min|s))?) de lectura$") to { m: MatchResult ->
        g(m, 1) + " of reading"
    },
    Regex("^(.+) de (\\d+) min hoy$") to { m: MatchResult -> g(m, 1) + " of " + g(m, 2) + " min today" },
    Regex("^(\\d+) tokens registrados$") to { m: MatchResult -> g(m, 1) + " tokens recorded" },
    Regex("^Enviados: (\\d+) · Recibidos: (\\d+)$") to { m: MatchResult ->
        "Sent: " + g(m, 1) + " · Received: " + g(m, 2)
    },
    Regex("^(\\d+) días?$") to { m: MatchResult -> g(m, 1) + pl(g(m, 1), " day", " days") },
    Regex("^(\\d+) minutos?$") to { m: MatchResult -> g(m, 1) + pl(g(m, 1), " minute", " minutes") },
    Regex("^de (\\d+) minutos$") to { m: MatchResult -> "of " + g(m, 1) + " minutes" }
)

private val RULES_B: List<Pair<Regex, (MatchResult) -> String>> = listOf(
    Regex("^Iniciar · (\\d+) min$") to { m: MatchResult -> "Start · " + g(m, 1) + " min" },
    Regex("^Continuar lectura · (\\d+)%$") to { m: MatchResult -> "Continue reading · " + g(m, 1) + "%" },
    Regex("^Continuar · (\\d+)%$") to { m: MatchResult -> "Continue · " + g(m, 1) + "%" },
    Regex("^(\\d+) ?% leído$") to { m: MatchResult -> g(m, 1) + "% read" },
    Regex("^(.+) · Cap\\. (.+)$") to { m: MatchResult -> tr(g(m, 1)) + " · Ch. " + g(m, 2) },
    Regex("^Pág\\. (.+)$") to { m: MatchResult -> "Page " + g(m, 1) },
    Regex("^Cap\\. (.+)$") to { m: MatchResult -> "Ch. " + g(m, 1) },
    Regex("^Capítulo (\\d+)$") to { m: MatchResult -> "Chapter " + g(m, 1) },
    Regex("^Página (\\d+)$") to { m: MatchResult -> "Page " + g(m, 1) },
    Regex("^PÁGINA (\\d+) DE (\\d+)$") to { m: MatchResult -> "PAGE " + g(m, 1) + " OF " + g(m, 2) },
    Regex("^Quedan (.+)$") to { m: MatchResult -> g(m, 1) + " left" },
    Regex("^Total del año: (.+)$") to { m: MatchResult -> "Year total: " + g(m, 1) },
    Regex("^Mejor mes(?::| ·) (.+)$") to { m: MatchResult -> "Best month: " + g(m, 1) },
    Regex("^Te faltan (.+)$") to { m: MatchResult -> units(g(m, 1)) + " to go" },
    Regex("^Conseguida el (.+)$") to { m: MatchResult -> "Earned on " + g(m, 1) },
    Regex("^Conseguiste «(.+)»$") to { m: MatchResult -> "You earned «" + tr(g(m, 1)) + "»" },
    Regex("^Modelo en uso: (.+)$") to { m: MatchResult -> "Model in use: " + g(m, 1) },
    Regex("^Modelo: (.+)$") to { m: MatchResult -> "Model: " + g(m, 1) },
    Regex("^Clave guardada: (.+)$") to { m: MatchResult -> "Saved key: " + g(m, 1) },
    Regex("^Clave API de (.+)$") to { m: MatchResult -> "API key for " + g(m, 1) },
    Regex("^Obtenla en (.+)\\. Se guarda cifrada en este teléfono\\.$") to { m: MatchResult ->
        "Get it at " + g(m, 1) + ". It is stored encrypted on this phone."
    },
    Regex("^Obtener en (.+)$") to { m: MatchResult -> "Get it at " + g(m, 1) },
    Regex("^Registro de actividad( de IA)? \\((\\d+)\\)$") to { m: MatchResult ->
        (if (g(m, 1).isEmpty()) "Activity log (" else "AI activity log (") + g(m, 2) + ")"
    },
    Regex("^Agregar \\((\\d+)\\)$") to { m: MatchResult -> "Add (" + g(m, 1) + ")" },
    Regex("^(Instalado|Importado): (.+)$") to { m: MatchResult ->
        (if (g(m, 1) == "Instalado") "Installed: " else "Imported: ") + g(m, 2)
    },
    Regex("^No se pudo descargar: (.+)$") to { m: MatchResult -> "Could not download: " + g(m, 1) },
    Regex("^No se pudo leer: (.+)$") to { m: MatchResult -> "Could not read: " + g(m, 1) },
    Regex("^Error (.+)$") to { m: MatchResult -> "Error " + g(m, 1) },
    Regex("^Icono cambiado a «(.+)»\\.$") to { m: MatchResult -> "Icon changed to «" + tr(g(m, 1)) + "»." },
    Regex("^Leíste (\\d+) minutos?\\. ¿Quieres seguir un rato más\\?$") to { m: MatchResult ->
        "You read " + g(m, 1) + " minutes. Want to keep going a little longer?"
    },
    Regex("^Leíste (\\d+) minutos?\\.$") to { m: MatchResult -> "You read " + g(m, 1) + " minutes." },
    Regex("^(LECTURA|NOTA|SUBRAYADO|MEDALLA) · (.+)$") to { m: MatchResult ->
        (KIND[g(m, 1)] ?: g(m, 1)) + " · " + (if (g(m, 2) == "HOY") "TODAY" else if (g(m, 2) == "AYER") "YESTERDAY" else g(m, 2))
    },
    Regex("^Mantén tu racha de (\\d+) días?$") to { m: MatchResult -> "Keep your " + g(m, 1) + "-day streak" }
)

internal fun ruleTr(s: String): String? {
    for ((re, f) in RULES_A) {
        val m = re.matchEntire(s)
        if (m != null) return f(m)
    }
    for ((re, f) in RULES_B) {
        val m = re.matchEntire(s)
        if (m != null) return f(m)
    }
    return null
}
