package com.gusdlcj.amatl

import android.content.Context
import java.io.File

object StoreWarm {
    private val busy = java.util.concurrent.ConcurrentHashMap<String, Boolean>()
    private var warmed = false

    fun refresh(u: String, f: File) {
        if (busy.putIfAbsent(u, true) != null) return
        Thread {
            try {
                val c = Store.open(u)
                if (c.responseCode in 200..299) f.writeText(c.inputStream.bufferedReader().readText())
            } catch (e: Exception) { }
            busy.remove(u)
        }.start()
    }

    fun warm(c: Context) {
        if (warmed) return
        warmed = true
        Store.dir = c.cacheDir
        Thread {
            for (l in listOf("es", "en", "")) {
                try {
                    val p = Store.fetch(Store.url("", l))
                    for (g in p.items.take(10)) Store.cover(g.cover)
                } catch (e: Exception) { }
            }
        }.start()
    }
}
