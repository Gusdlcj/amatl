package com.gusdlcj.amatl

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.time.LocalDate
import java.util.Calendar

object Reminder {
    private const val CH = "amatl_reminder"
    val PHRASES = listOf(
        "Un capítulo hoy, una historia más en tu vida.",
        "Tu libro te espera justo donde lo dejaste.",
        "Diez minutos de lectura también cuentan.",
        "Apaga el ruido, abre un libro.",
        "Leer con calma es el mejor descanso del día.",
        "Una página hoy es una página menos mañana.",
        "Regálate un rato de silencio y lectura."
    )

    private fun sp(c: Context) = c.getSharedPreferences("amatl", Context.MODE_PRIVATE)
    fun enabled(c: Context): Boolean = sp(c).getBoolean("rem_on", false)
    fun hour(c: Context): Int = sp(c).getInt("rem_h", 20)
    fun minute(c: Context): Int = sp(c).getInt("rem_m", 0)
    fun skipIfRead(c: Context): Boolean = sp(c).getBoolean("rem_skip", true)
    fun phrase(c: Context): String = (sp(c).getString("rem_phrase", "") ?: "").trim()
    fun setEnabled(c: Context, on: Boolean) { sp(c).edit().putBoolean("rem_on", on).apply(); schedule(c) }
    fun setTime(c: Context, h: Int, m: Int) { sp(c).edit().putInt("rem_h", h).putInt("rem_m", m).apply(); schedule(c) }
    fun setSkip(c: Context, v: Boolean) { sp(c).edit().putBoolean("rem_skip", v).apply() }
    fun setPhrase(c: Context, t: String) { sp(c).edit().putString("rem_phrase", t.trim()).apply() }

    fun todayPhrase(c: Context): String {
        val p = phrase(c)
        return if (p.isNotEmpty()) p else PHRASES[LocalDate.now().dayOfYear % PHRASES.size]
    }

    private fun pending(c: Context): PendingIntent =
        PendingIntent.getBroadcast(c, 4711, Intent(c, ReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    fun schedule(c: Context) {
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pending(c)
        am.cancel(pi)
        if (!enabled(c)) return
        val t = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour(c)); set(Calendar.MINUTE, minute(c))
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t.timeInMillis, pi)
    }

    @SuppressLint("MissingPermission")
    fun notifyNow(c: Context) {
        Lang.load(c)
        if (Build.VERSION.SDK_INT >= 33 &&
            c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val nm = NotificationManagerCompat.from(c)
        if (!nm.areNotificationsEnabled()) return
        nm.createNotificationChannel(
            NotificationChannelCompat.Builder(CH, NotificationManagerCompat.IMPORTANCE_DEFAULT).setName(tr("Recordatorio de lectura")).build()
        )
        val streak = Stats.streak(c)
        val title = tr(if (streak > 0) "Mantén tu racha de " + streak + (if (streak == 1) " día" else " días") else "Hora de leer")
        val text = tr(todayPhrase(c))
        val open = c.packageManager.getLaunchIntentForPackage(c.packageName)
            ?.apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP }
        val tap = open?.let { PendingIntent.getActivity(c, 4712, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE) }
        val n = NotificationCompat.Builder(c, CH).setSmallIcon(R.drawable.ic_reminder)
            .setContentTitle(title).setContentText(text).setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true).setContentIntent(tap).build()
        nm.notify(4713, n)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if (!Reminder.enabled(c)) return
        val readToday = Stats.day(c, LocalDate.now()) > 0L
        if (!(Reminder.skipIfRead(c) && readToday)) Reminder.notifyNow(c)
        Reminder.schedule(c)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) { Reminder.schedule(c) }
}
