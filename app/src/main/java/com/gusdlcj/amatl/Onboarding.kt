package com.gusdlcj.amatl

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.core.content.ContextCompat
import android.content.Context
import android.content.ContextWrapper
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

object Onboard {
    var show by mutableStateOf(false)
    fun needed(c: Context): Boolean =
        !c.getSharedPreferences("amatl", Context.MODE_PRIVATE).getBoolean("onboarded", false)
}

private const val OB_LAST = 8

private class ObSlide(val glyph: Glyph, val title: String, val body: String)

private val OB_INTRO = listOf(
    ObSlide(G_SOL, "Lee con calma", "Una biblioteca personal, sencilla y sin distracciones, hecha para disfrutar cada página."),
    ObSlide(G_PIRAMIDE, "Tu estantería", "Importa tus libros EPUB, PDF y CBZ desde el teléfono y colócalos en tu propia estantería."),
    ObSlide(G_OJO, "Subraya lo que importa", "Resalta textos, escribe notas, consulta definiciones y escucha tu libro en voz alta."),
    ObSlide(G_CARACOL, "Tu hábito, a tu ritmo", "Sigue tu racha, usa el temporizador de lectura y recibe un aviso diario si quieres.")
)

private fun Context.findActivity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

@Composable
private fun ObPage(
    glyph: Glyph, title: String, body: String, glyphSize: Dp,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))
        GlyphIcon(glyph, glyphSize, accent)
        Spacer(Modifier.height(24.dp))
        Text(title, fontFamily = Literata, fontSize = 30.sp, lineHeight = 36.sp, textAlign = TextAlign.Center, color = fg)
        Text(body, Modifier.padding(top = 12.dp), fontSize = 17.sp, lineHeight = 26.sp,
            textAlign = TextAlign.Center, color = fg.copy(alpha = 0.75f))
        Spacer(Modifier.height(24.dp))
        content()
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ObWelcome(onStart: () -> Unit, onSkip: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    Column(Modifier.fillMaxSize().padding(horizontal = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(1f))
        Image(painterResource(R.drawable.ic_prev_water), null, Modifier.size(112.dp).clip(RoundedCornerShape(26.dp)))
        Text("Amatl.", Modifier.padding(top = 20.dp), fontFamily = Literata, fontSize = 56.sp, color = fg)
        Text("UNA BIBLIOTECA PERSONAL", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp,
            color = fg.copy(alpha = 0.6f))
        Text("Lee con calma. Subraya lo que importa.", Modifier.padding(top = 18.dp), textAlign = TextAlign.Center,
            color = fg.copy(alpha = 0.75f))
        Spacer(Modifier.weight(1.2f))
        Button(onClick = onStart, shape = RoundedCornerShape(6.dp), modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Comenzar", style = MaterialTheme.typography.titleMedium)
        }
        TextButton(onClick = onSkip, modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)) {
            Text("Omitir presentación", color = fg.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun rememberNotifRequest(): () -> Unit {
    val ctx = LocalContext.current
    var tried by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    return {
        val granted = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (!granted && !tried) {
            tried = true
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else if (!granted || !NotificationManagerCompat.from(ctx).areNotificationsEnabled()) {
            ctx.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}

@Composable
private fun PermRow(title: String, desc: String, ok: Boolean, onAsk: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
        }
        if (ok) Icon(Icons.Outlined.Check, "Concedido", tint = accent)
        else OutlinedButton(onClick = onAsk, shape = RoundedCornerShape(6.dp)) { Text("Permitir") }
    }
}

@Composable
private fun ObPermissions() {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val askN = rememberNotifRequest()
    var files by remember { mutableStateOf(hasStorage(ctx)) }
    var notif by remember { mutableStateOf(NotificationManagerCompat.from(ctx).areNotificationsEnabled()) }
    LaunchedEffect(Unit) {
        while (true) {
            files = hasStorage(ctx)
            notif = NotificationManagerCompat.from(ctx).areNotificationsEnabled()
            delay(700)
        }
    }
    ObPage(G_ESCUDO, "Permisos", "Amatl los pide solo para lo necesario. Puedes continuar sin concederlos y hacerlo después.", 110.dp) {
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
        PermRow("Acceso a tus archivos", "Para encontrar tus libros EPUB, PDF y CBZ en el teléfono. Nada sale de tu dispositivo.", files) { askStorage(ctx) }
        HorizontalDivider(color = fg.copy(alpha = 0.1f))
        PermRow("Notificaciones", "Para el recordatorio diario de lectura y el aviso del temporizador.", notif) { askN() }
        HorizontalDivider(color = fg.copy(alpha = 0.14f))
    }
}

@Composable
private fun ObLanguage() {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(6.dp)
    ObPage(G_QUINCUNCE, "Idioma", "Elige el idioma de la app. Puedes cambiarlo después en Ajustes, Apariencia.", 110.dp) {
        listOf("es" to "Español", "en" to "English").forEach { (code, name) ->
            val on = Lang.code(ctx) == code
            Box(
                Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(shape)
                    .border(if (on) 2.dp else 1.dp, if (on) accent else fg.copy(alpha = 0.2f), shape)
                    .clickable { if (!on) { Lang.set(ctx, code); ctx.findActivity()?.recreate() } }
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) { androidx.compose.material3.Text(name, style = MaterialTheme.typography.titleMedium) }
        }
    }
}

@Composable
private fun ObName() {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val focus = LocalFocusManager.current
    var name by remember {
        mutableStateOf((sp.getString("p_name", "Lector") ?: "Lector").let { if (it == "Lector") "" else it })
    }
    ObPage(G_CRUZ, "¿Cómo te llamamos?", "Tu nombre aparecerá en el saludo de inicio y en tu perfil.", 110.dp) {
        OutlinedTextField(
            value = name,
            onValueChange = { v ->
                name = v.take(30)
                val t = name.trim()
                val u = t.lowercase().filter { ch -> ch.isLetterOrDigit() || ch == '_' }.take(20)
                val ed = sp.edit().putString("p_name", if (t.isEmpty()) "Lector" else t)
                if (u.isNotEmpty()) ed.putString("p_user", u)
                ed.apply()
            },
            label = { Text("Tu nombre") }, singleLine = true, shape = RoundedCornerShape(6.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ObTimeDialog(h: Int, m: Int, onOk: (Int, Int) -> Unit, onCancel: () -> Unit) {
    val ctx = LocalContext.current
    val st = rememberTimePickerState(initialHour = h, initialMinute = m, is24Hour = DateFormat.is24HourFormat(ctx))
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Hora del recordatorio") },
        text = { TimePicker(state = st) },
        confirmButton = { TextButton(onClick = { onOk(st.hour, st.minute) }) { Text("Aceptar") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancelar") } }
    )
}

@Composable
private fun ObReminder() {
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val askN = rememberNotifRequest()
    var on by remember { mutableStateOf(Reminder.enabled(ctx)) }
    var h by remember { mutableStateOf(Reminder.hour(ctx)) }
    var m by remember { mutableStateOf(Reminder.minute(ctx)) }
    var phrase by remember { mutableStateOf(Reminder.phrase(ctx)) }
    var pick by remember { mutableStateOf(false) }
    val timeTxt = LocalTime.of(h, m).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
    ObPage(G_DIAMANTE, "Un aviso para leer", "Recibe una notificación diaria con una frase que te invite a abrir tu libro.", 110.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Recordarme leer", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Switch(checked = on, onCheckedChange = {
                on = it
                Reminder.setEnabled(ctx, it)
                if (it && !NotificationManagerCompat.from(ctx).areNotificationsEnabled()) askN()
            })
        }
        if (on) {
            HorizontalDivider(Modifier.padding(top = 8.dp), color = fg.copy(alpha = 0.1f))
            Row(
                Modifier.fillMaxWidth().clickable { pick = true }.padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Hora", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Text(timeTxt, fontFamily = Literata, fontSize = 24.sp, color = accent)
            }
            HorizontalDivider(color = fg.copy(alpha = 0.1f))
            OutlinedTextField(
                value = phrase, onValueChange = { phrase = it.take(120); Reminder.setPhrase(ctx, phrase) },
                label = { Text("Tu frase (opcional)") }, maxLines = 2, shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp)
            )
            Text("«" + Reminder.todayPhrase(ctx) + "»", Modifier.padding(top = 12.dp), fontFamily = Literata,
                fontSize = 16.sp, lineHeight = 24.sp, textAlign = TextAlign.Center, color = fg)
        }
    }
    if (pick) ObTimeDialog(h, m, { nh, nm -> h = nh; m = nm; Reminder.setTime(ctx, nh, nm); pick = false }) { pick = false }
}

@Composable
fun OnboardingHost() {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { if (Onboard.needed(ctx)) Onboard.show = true }
    if (Onboard.show) OnboardingDialog { Onboard.show = false }
}

@Composable
private fun OnboardingDialog(onDone: () -> Unit) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("amatl", Context.MODE_PRIVATE) }
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    var page by remember { mutableStateOf(sp.getInt("ob_page", 0).coerceIn(0, OB_LAST)) }
    fun go(p: Int) {
        page = p.coerceIn(0, OB_LAST)
        sp.edit().putInt("ob_page", page).apply()
    }
    fun finish() {
        sp.edit().putBoolean("onboarded", true).putInt("ob_page", 0).apply()
        onDone()
    }
    val prog by animateFloatAsState(page / OB_LAST.toFloat(), tween(220), label = "obp")
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        val focus = LocalFocusManager.current
        LaunchedEffect(page) { focus.clearFocus() }
        BackHandler(enabled = page > 0) { go(page - 1) }
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
                if (page > 0) {
                    Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).height(3.dp).background(fg.copy(alpha = 0.12f))) {
                        Box(Modifier.fillMaxWidth(prog).fillMaxHeight().background(accent))
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { if (page <= 4) go(5) else finish() }) {
                            Text("Omitir", color = fg.copy(alpha = 0.7f))
                        }
                    }
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    AnimatedContent(
                        targetState = page,
                        transitionSpec = {
                            val fwd = targetState > initialState
                            (slideInHorizontally(tween(220)) { w -> if (fwd) w / 5 else -w / 5 } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(tween(180)) { w -> if (fwd) -w / 5 else w / 5 } + fadeOut(tween(150)))
                        },
                        label = "ob"
                    ) { p ->
                        when (p) {
                            0 -> ObWelcome({ go(1) }, { go(5) })
                            1, 2, 3, 4 -> {
                                val s = OB_INTRO[p - 1]
                                ObPage(s.glyph, s.title, s.body, 150.dp)
                            }
                            5 -> ObPermissions()
                            6 -> ObLanguage()
                            7 -> ObName()
                            else -> ObReminder()
                        }
                    }
                }
                if (page > 0) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { go(page - 1) }) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver", tint = fg) }
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = { if (page == OB_LAST) finish() else go(page + 1) },
                            shape = RoundedCornerShape(6.dp), modifier = Modifier.width(170.dp).height(52.dp)
                        ) { Text(if (page == OB_LAST) "Empezar a leer" else "Siguiente") }
                    }
                }
            }
        }
    }
}
