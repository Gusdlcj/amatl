package com.gusdlcj.amatl

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.Icon
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder

class TtsService : Service() {
    companion object {
        var inst: TtsService? = null
        const val CH = "amatl_tts"
        const val NID = 77
    }

    private var session: MediaSession? = null
    private var art: Bitmap? = null
    private var artId = ""

    override fun onBind(i: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        inst = this
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(
            NotificationChannel(CH, "Lectura en voz alta", NotificationManager.IMPORTANCE_LOW)
        )
        val s = MediaSession(this, "amatl_tts")
        s.setCallback(object : MediaSession.Callback() {
            override fun onPlay() { CUR_TTS?.play() }
            override fun onPause() { CUR_TTS?.pause() }
            override fun onSkipToNext() { CUR_TTS?.skip(1) }
            override fun onSkipToPrevious() { CUR_TTS?.skip(-1) }
            override fun onStop() { CUR_TTS?.stop() }
        })
        s.isActive = true
        session = s
    }

    private fun act(a: String, icon: Int, title: String, code: Int): Notification.Action {
        val pi = PendingIntent.getService(
            this, code, Intent(this, TtsService::class.java).setAction(a),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return Notification.Action.Builder(Icon.createWithResource(this, icon), title, pi).build()
    }

    private fun build(t: TtsC): Notification {
        val b = t.b
        if (artId != b.id) {
            artId = b.id
            art = if (b.hasCover) BitmapFactory.decodeFile(Library.coverFile(this, b).path) else null
        }
        session?.setMetadata(
            MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, b.title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, if (b.author.isBlank()) "Amatl" else b.author)
                .putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, art)
                .build()
        )
        session?.setPlaybackState(
            PlaybackState.Builder()
                .setActions(
                    PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or
                        PlaybackState.ACTION_SKIP_TO_NEXT or PlaybackState.ACTION_SKIP_TO_PREVIOUS or PlaybackState.ACTION_STOP
                )
                .setState(
                    if (t.playing) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED,
                    PlaybackState.PLAYBACK_POSITION_UNKNOWN, if (t.playing) 1f else 0f
                ).build()
        )
        val open = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return Notification.Builder(this, CH)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(b.title)
            .setContentText((if (b.author.isBlank()) "" else b.author + " · ") + "Voz " + t.rate + "x")
            .setLargeIcon(art)
            .setContentIntent(open)
            .setOngoing(t.playing)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(act("prev", R.drawable.ic_tts_prev, "Anterior", 1))
            .addAction(
                act("toggle", if (t.playing) R.drawable.ic_tts_pause else R.drawable.ic_tts_play,
                    if (t.playing) "Pausar" else "Reproducir", 2)
            )
            .addAction(act("next", R.drawable.ic_tts_next, "Siguiente", 3))
            .addAction(act("speed", R.drawable.ic_tts_settings, "Velocidad", 4))
            .addAction(act("close", R.drawable.ic_tts_close, "Cerrar", 5))
            .setStyle(Notification.MediaStyle().setMediaSession(session?.sessionToken).setShowActionsInCompactView(0, 1, 2))
            .build()
    }

    fun update() {
        val t = CUR_TTS ?: return
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(NID, build(t))
    }

    override fun onStartCommand(i: Intent?, f: Int, s: Int): Int {
        val t = CUR_TTS
        when (i?.action) {
            "prev" -> t?.skip(-1)
            "next" -> t?.skip(1)
            "toggle" -> t?.toggle()
            "speed" -> t?.cycleRate()
            "close" -> {
                t?.stop()
                return START_NOT_STICKY
            }
        }
        if (t == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        val n = build(t)
        if (Build.VERSION.SDK_INT >= 29) startForeground(NID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        else startForeground(NID, n)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        inst = null
        try { session?.release() } catch (e: Exception) { }
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }
}
