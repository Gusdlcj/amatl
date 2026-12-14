package com.gusdlcj.amatl

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.util.Locale

var CUR_TTS: TtsC? = null

class TtsC(private val c: Context, val b: Book) {
    private val h = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var ready = false
    private var doc: EpubDoc? = null
    private var ch = 0
    private var sents: List<String> = emptyList()
    private var offs = IntArray(0)
    private var token = 0
    private var focus: AudioFocusRequest? = null
    var open by mutableStateOf(false)
    var playing by mutableStateOf(false)
    var idx by mutableStateOf(0)
    var total by mutableStateOf(0)
    var rate by mutableStateOf(1f)
    var sleepEnd by mutableStateOf(0L)
    var now by mutableStateOf(System.currentTimeMillis())
    var msg by mutableStateOf("")
    var showSpeed by mutableStateOf(false)

    private val tickR = object : Runnable {
        override fun run() {
            tick()
            if (sleepEnd > 0L) h.postDelayed(this, 1000)
        }
    }

    init { CUR_TTS = this }

    private fun appCtx() = c.applicationContext

    private fun svcStart() {
        try { appCtx().startForegroundService(Intent(appCtx(), TtsService::class.java)) } catch (e: Exception) { }
    }
    private fun svcUpdate() { try { TtsService.inst?.update() } catch (e: Exception) { } }
    private fun svcStop() { try { appCtx().stopService(Intent(appCtx(), TtsService::class.java)) } catch (e: Exception) { } }

    private fun focusOn() {
        try {
            val am = appCtx().getSystemService(Context.AUDIO_SERVICE) as AudioManager
            if (focus == null) {
                focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(
                        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
                    )
                    .setOnAudioFocusChangeListener { f ->
                        if (f == AudioManager.AUDIOFOCUS_LOSS || f == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) h.post { pause() }
                    }.build()
            }
            am.requestAudioFocus(focus!!)
        } catch (e: Exception) { }
    }

    private fun focusOff() {
        try {
            val am = appCtx().getSystemService(Context.AUDIO_SERVICE) as AudioManager
            focus?.let { am.abandonAudioFocusRequest(it) }
        } catch (e: Exception) { }
    }

    fun show() {
        open = true
        if (b.format != "epub") {
            msg = "La lectura en voz alta solo funciona con EPUB."
            return
        }
        msg = ""
        askNotif(c)
        if (tts == null) {
            tts = TextToSpeech(appCtx()) { st ->
                h.post {
                    if (st == TextToSpeech.SUCCESS) {
                        val r = tts?.setLanguage(Locale("es"))
                        ready = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
                        if (!ready) msg = "Instala la voz en español en Ajustes del teléfono, Salida de texto a voz."
                        try {
                            tts?.setAudioAttributes(
                                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
                            )
                        } catch (e: Exception) { }
                        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(id: String?) {}
                            override fun onDone(id: String?) { adv(id) }
                            @Deprecated("Deprecated in Java")
                            override fun onError(id: String?) { adv(id) }
                        })
                        if (ready) begin()
                    } else msg = "No se pudo iniciar el motor de voz."
                }
            }
        } else if (ready) begin()
    }

    private fun adv(id: String?) {
        val t = id?.substringBefore('_')?.removePrefix("u")?.toIntOrNull() ?: return
        h.post {
            if (playing && t == token) {
                idx += 1
                speakNow()
            }
        }
    }

    private fun begin() {
        try { doc?.zip?.close() } catch (e: Exception) { }
        doc = openEpub(Library.bookFile(c, b))
        val d = doc ?: run { msg = "No se pudo abrir el libro."; return }
        val s = (c.getSharedPreferences("amatl", Context.MODE_PRIVATE).getString("pos_" + b.id, "0;0") ?: "0;0").split(";")
        ch = (s[0].toIntOrNull() ?: 0).coerceIn(0, d.spine.size - 1)
        val frac = (s.getOrNull(1)?.toFloatOrNull() ?: 0f).coerceAtLeast(0f)
        loadCh(ch)
        idx = (frac * sents.size).toInt().coerceIn(0, maxOf(0, sents.size - 1))
        play()
    }

    private fun loadCh(n: Int) {
        val d = doc ?: return
        val e = d.zip.getEntry(d.spine[n])
        val txt = if (e == null) "" else try {
            htmlToText(decodeEnt(d.zip.getInputStream(e).bufferedReader().readText()), true)
        } catch (x: Exception) { "" }
        sents = txt.split(Regex("(?<=[.!?…])\\s+|\\n+")).map { it.trim() }.filter { it.length > 1 }.flatMap { it.chunked(3500) }
        total = sents.size
        offs = IntArray(sents.size)
        var a = 0
        sents.forEachIndexed { i, s ->
            offs[i] = a
            a += s.count { !it.isWhitespace() }
        }
    }

    fun play() {
        if (!ready) return
        playing = true
        token += 1
        focusOn()
        speakNow()
        svcStart()
        svcUpdate()
    }

    private fun speakNow() {
        val d = doc ?: return
        while (idx >= sents.size) {
            if (ch + 1 >= d.spine.size) {
                playing = false
                token += 1
                idx = 0
                READER.clear()
                focusOff()
                svcUpdate()
                return
            }
            ch += 1
            loadCh(ch)
            idx = 0
        }
        tts?.setSpeechRate(rate)
        tts?.speak(sents[idx], TextToSpeech.QUEUE_FLUSH, null, "u" + token + "_" + idx)
        READER.mark(ch, sents[idx], offs[idx])
    }

    fun pause() {
        playing = false
        token += 1
        tts?.stop()
        focusOff()
        svcUpdate()
    }

    fun toggle() { if (playing) pause() else play() }

    fun skip(n: Int) {
        if (sents.isEmpty()) return
        val d = doc
        val t = idx + n
        if (t < 0 && ch > 0 && d != null) {
            ch -= 1
            loadCh(ch)
            idx = (sents.size + t).coerceAtLeast(0)
        } else idx = t.coerceAtLeast(0)
        if (playing) {
            token += 1
            speakNow()
        } else {
            idx = idx.coerceAtMost(sents.size - 1)
            READER.mark(ch, sents[idx], offs[idx])
        }
    }

    fun changeRate(r: Float) {
        rate = r
        if (playing) {
            token += 1
            speakNow()
        }
        svcUpdate()
    }

    fun cycleRate() {
        val l = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)
        changeRate(l[(l.indexOf(rate) + 1) % l.size])
    }

    fun sleep(min: Int) {
        sleepEnd = System.currentTimeMillis() + min * 60000L
        h.removeCallbacks(tickR)
        h.post(tickR)
    }

    fun extend() {
        sleepEnd = (if (sleepEnd > 0L) sleepEnd else System.currentTimeMillis()) + 15 * 60000L
        h.removeCallbacks(tickR)
        h.post(tickR)
    }

    fun clearSleep() {
        sleepEnd = 0L
        h.removeCallbacks(tickR)
    }

    fun tick() {
        now = System.currentTimeMillis()
        if (sleepEnd > 0L && now >= sleepEnd) {
            pause()
            sleepEnd = 0L
        }
    }

    fun stop() {
        pause()
        clearSleep()
        open = false
        showSpeed = false
        READER.clear()
        svcStop()
    }

    fun release() {
        stop()
        try { tts?.shutdown() } catch (e: Exception) { }
        try { doc?.zip?.close() } catch (e: Exception) { }
        tts = null
        ready = false
        h.removeCallbacksAndMessages(null)
        if (CUR_TTS === this) CUR_TTS = null
    }

    val left: Int get() = if (sleepEnd == 0L) 0 else ((sleepEnd - now) / 1000L).toInt().coerceAtLeast(0)
}

@Composable
fun TtsPanel(t: TtsC, bg: Color, fg: Color, accent: Color, modifier: Modifier) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier.padding(12.dp).shadow(10.dp, shape).clip(shape).background(bg)
            .border(1.dp, fg.copy(alpha = 0.12f), shape).padding(12.dp)
    ) {
        if (t.msg.isNotEmpty()) {
            Text(t.msg, color = fg)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { t.stop() }) { Text("Cerrar") }
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { t.showSpeed = !t.showSpeed }) {
                    Icon(Icons.Outlined.Settings, "Velocidad", tint = if (t.showSpeed) accent else fg)
                }
                IconButton(onClick = { t.skip(-10) }) { Icon(Icons.Outlined.FastRewind, "Atrás 10", tint = fg) }
                IconButton(onClick = { t.skip(-1) }) { Icon(Icons.Outlined.SkipPrevious, "Frase anterior", tint = fg) }
                IconButton(onClick = { t.toggle() }) {
                    Icon(if (t.playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, "Reproducir o pausar",
                        Modifier.size(32.dp), tint = accent)
                }
                IconButton(onClick = { t.skip(1) }) { Icon(Icons.Outlined.SkipNext, "Frase siguiente", tint = fg) }
                IconButton(onClick = { t.skip(10) }) { Icon(Icons.Outlined.FastForward, "Adelante 10", tint = fg) }
                IconButton(onClick = { t.stop() }) { Icon(Icons.Outlined.Stop, "Detener", tint = fg) }
            }
            if (t.showSpeed) {
                Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf(0.75f, 1f, 1.25f, 1.5f, 2f).forEach { r ->
                        val on = r == t.rate
                        Box(
                            Modifier.clip(RoundedCornerShape(16.dp))
                                .background(if (on) accent.copy(alpha = 0.2f) else fg.copy(alpha = 0.08f))
                                .clickable { t.changeRate(r) }.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) { Text(r.toString() + "x", color = if (on) accent else fg, style = MaterialTheme.typography.labelLarge) }
                    }
                }
            }
            Text("Frase " + (if (t.total == 0) 0 else t.idx + 1) + " de " + t.total,
                Modifier.padding(top = 8.dp, start = 8.dp), color = fg.copy(alpha = 0.6f),
                style = MaterialTheme.typography.labelMedium)
            HorizontalDivider(Modifier.padding(vertical = 8.dp), color = fg.copy(alpha = 0.1f))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (t.sleepEnd == 0L) {
                    Text("Apagar tras", Modifier.weight(1f).padding(start = 8.dp), color = fg.copy(alpha = 0.7f))
                    TextButton(onClick = { t.sleep(15) }) { Text("15 min") }
                    TextButton(onClick = { t.sleep(30) }) { Text("30 min") }
                } else {
                    Column(Modifier.weight(1f).padding(start = 8.dp)) {
                        Text("Apagar tras", color = fg.copy(alpha = 0.6f), style = MaterialTheme.typography.labelMedium)
                        Text(mmss(t.left), color = fg)
                    }
                    TextButton(onClick = { t.extend() }) { Text("+15 min") }
                    TextButton(onClick = { t.clearSleep() }) { Text("Detener") }
                }
            }
        }
    }
}
