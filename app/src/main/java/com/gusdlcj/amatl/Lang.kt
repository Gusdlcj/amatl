package com.gusdlcj.amatl

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object Lang {
    @Volatile var en = false
    private val dict = HashMap<String, String>()
    private val upper = HashMap<String, String>()
    private val cache = HashMap<String, String>()

    val aiName: String get() = if (en) "inglés" else "español"
    val dayFmt: String get() = if (en) "EEEE, MMMM d" else "EEEE d 'de' MMMM"
    val weekInit: String get() = if (en) "MTWTFSS" else "LMXJVSD"

    private fun prefs(c: Context) = c.getSharedPreferences("amatl", Context.MODE_PRIVATE)

    fun code(c: Context): String =
        prefs(c).getString("lang", null) ?: (if (Locale.getDefault().language == "en") "en" else "es")

    fun load(c: Context) {
        en = code(c) == "en"
        if (en && dict.isEmpty()) readDict(c)
    }

    @Synchronized
    fun set(c: Context, code: String) {
        prefs(c).edit().putString("lang", code).apply()
        cache.clear()
        load(c)
    }

    fun wrap(base: Context): Context {
        val s = prefs(base).getString("lang", null) ?: return base
        val loc = Locale(s)
        Locale.setDefault(loc)
        val cfg = Configuration(base.resources.configuration)
        cfg.setLocale(loc)
        return base.createConfigurationContext(cfg)
    }

    private fun readDict(c: Context) {
        try {
            c.assets.open("lang/en.tsv").bufferedReader().useLines { ls ->
                for (l in ls) {
                    val i = l.indexOf('\t')
                    if (i <= 0) continue
                    val k = l.substring(0, i).replace("\\n", "\n")
                    val v = l.substring(i + 1).replace("\\n", "\n")
                    dict[k] = v
                    val ku = k.uppercase()
                    if (ku != k) upper[ku] = v.uppercase()
                }
            }
        } catch (e: Exception) { }
    }

    @Synchronized
    fun tr(s: String): String {
        if (!en || s.isEmpty()) return s
        cache[s]?.let { return it }
        val r = dict[s] ?: upper[s] ?: ruleTr(s) ?: s
        if (cache.size < 5000) cache[s] = r
        return r
    }
}

fun tr(s: String): String = Lang.tr(s)
