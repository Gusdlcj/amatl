package com.gusdlcj.amatl

import android.content.Context
import java.time.LocalDate

object Stats {
    private fun p(c: Context) = c.getSharedPreferences("amatl_stats", Context.MODE_PRIVATE)
    private fun key(d: LocalDate) = "rd_" + d.toString()

    fun add(c: Context, secs: Int) {
        val k = key(LocalDate.now())
        val s = p(c)
        s.edit().putLong(k, s.getLong(k, 0L) + secs).apply()
    }

    fun day(c: Context, d: LocalDate): Long = p(c).getLong(key(d), 0L)

    fun total(c: Context): Long {
        var t = 0L
        for ((k, v) in p(c).all) {
            if (k.startsWith("rd_") && v is Long) t += v
        }
        return t
    }

    fun streak(c: Context): Int {
        var d = LocalDate.now()
        if (day(c, d) < 60L) d = d.minusDays(1)
        var n = 0
        while (day(c, d) >= 60L) {
            n += 1
            d = d.minusDays(1)
        }
        return n
    }

    fun goal(c: Context): Int = p(c).getInt("goal", 20)

    fun setGoal(c: Context, m: Int) {
        p(c).edit().putInt("goal", m).apply()
    }
}
