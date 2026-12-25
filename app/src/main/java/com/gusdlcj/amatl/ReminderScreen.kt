package com.gusdlcj.amatl

import android.content.Intent
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(h: Int, m: Int, onOk: (Int, Int) -> Unit, onCancel: () -> Unit) {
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
private fun SwitchRow(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.65f))
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun ReminderScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val ctx = LocalContext.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(6.dp)
    var on by remember { mutableStateOf(Reminder.enabled(ctx)) }
    var h by remember { mutableStateOf(Reminder.hour(ctx)) }
    var m by remember { mutableStateOf(Reminder.minute(ctx)) }
    var skip by remember { mutableStateOf(Reminder.skipIfRead(ctx)) }
    var phrase by remember { mutableStateOf(Reminder.phrase(ctx)) }
    var pick by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("") }
    val allowed = NotificationManagerCompat.from(ctx).areNotificationsEnabled()
    val timeTxt = LocalTime.of(h, m).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        EditorialHeader("Recordatorio de racha", onBack)
        SwitchRow("Recordarme leer", "Un aviso diario a la hora que elijas.", on) {
            on = it
            Reminder.setEnabled(ctx, it)
            if (it) askNotif(ctx)
        }
        HorizontalDivider(color = fg.copy(alpha = 0.1f))
        if (on) {
            if (!allowed) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    Text("Las notificaciones están desactivadas para Amatl, así que el aviso no se mostrará.",
                        color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = {
                        ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }) { Text("Abrir ajustes de notificaciones") }
                }
                HorizontalDivider(color = fg.copy(alpha = 0.1f))
            }
            Row(Modifier.fillMaxWidth().clickable { pick = true }.padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("Hora", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Text(timeTxt, fontFamily = Literata, fontSize = 24.sp, color = accent)
            }
            HorizontalDivider(color = fg.copy(alpha = 0.1f))
            SwitchRow("No avisar si ya leí hoy", "Evita el aviso si ya tienes lectura registrada.", skip) {
                skip = it
                Reminder.setSkip(ctx, it)
            }
            HorizontalDivider(color = fg.copy(alpha = 0.1f))
            EdSection("Frase del aviso")
            OutlinedTextField(
                value = phrase, onValueChange = { phrase = it.take(120); Reminder.setPhrase(ctx, phrase) },
                label = { Text("Tu frase (opcional)") }, maxLines = 2, shape = shape,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            )
            Text("Si la dejas vacía, Amatl elige una frase distinta cada día.", Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f))
            Text("«" + (if (phrase.isNotBlank()) phrase.trim() else Reminder.PHRASES[0]) + "»", Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                fontFamily = Literata, fontSize = 17.sp, lineHeight = 26.sp)
            OutlinedButton(
                onClick = { askNotif(ctx); Reminder.notifyNow(ctx); msg = "Prueba enviada. Si no la ves, revisa el permiso de notificaciones." },
                shape = shape, modifier = Modifier.padding(20.dp)
            ) { Text("Enviar una prueba") }
            if (msg.isNotEmpty()) Text(msg, Modifier.padding(horizontal = 20.dp), color = accent)
        }
        Text("La hora puede variar unos minutos para cuidar la batería. En algunos teléfonos (Xiaomi, Huawei y otros) hay que permitir el inicio automático y quitar el ahorro de batería para Amatl.",
            Modifier.padding(20.dp), style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.6f))
        Spacer(Modifier.height(48.dp))
    }
    if (pick) TimeDialog(h, m, { nh, nm -> h = nh; m = nm; Reminder.setTime(ctx, nh, nm); pick = false }) { pick = false }
}
