package com.duoc.esfocar.app.notificaciones

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.duoc.esfocar.app.EsfocarApplication
import com.duoc.esfocar.app.MainActivity
import com.duoc.esfocar.app.R
import java.time.LocalDateTime
import java.time.ZoneId

/** Recordatorio diario de estudio: notificación local, sin servidor ni cuenta. */
object Recordatorios {

    const val CANAL = "recordatorio_estudio"
    private const val CODIGO_ALARMA = 4001
    private const val ID_NOTIFICACION = 4002

    /** Próxima vez que sea [hora]:[minuto]: hoy si aún no pasó, si no mañana. */
    fun proximaEjecucion(ahora: LocalDateTime, hora: Int, minuto: Int): LocalDateTime {
        val hoy = ahora.toLocalDate().atTime(hora, minuto)
        return if (hoy.isAfter(ahora)) hoy else hoy.plusDays(1)
    }

    fun crearCanal(contexto: Context) {
        val canal = NotificationChannel(CANAL, "Recordatorio de estudio", NotificationManager.IMPORTANCE_DEFAULT)
            .apply { description = "Aviso diario para repasar con Esfocarito" }
        contexto.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    /** Agenda la próxima alarma (inexacta: no requiere permisos especiales). */
    fun programar(contexto: Context, hora: Int, minuto: Int) {
        val momento = proximaEjecucion(LocalDateTime.now(), hora, minuto)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        contexto.getSystemService(AlarmManager::class.java)
            .setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, momento, intentAlarma(contexto))
    }

    fun cancelar(contexto: Context) {
        contexto.getSystemService(AlarmManager::class.java).cancel(intentAlarma(contexto))
    }

    private fun intentAlarma(contexto: Context): PendingIntent = PendingIntent.getBroadcast(
        contexto, CODIGO_ALARMA, Intent(contexto, RecordatorioReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun mostrarNotificacion(contexto: Context, nombre: String) {
        val abrir = PendingIntent.getActivity(
            contexto, 0, Intent(contexto, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val saludo = if (nombre.isBlank()) "¡A estudiar!" else "¡Hola, $nombre!"
        val notificacion = NotificationCompat.Builder(contexto, CANAL)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(saludo)
            .setContentText("Esfocarito te espera: unos minutos de repaso hoy mantienen tu racha.")
            .setContentIntent(abrir)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(contexto).notify(ID_NOTIFICACION, notificacion)
        } catch (_: SecurityException) {
            // Sin permiso de notificaciones: el aviso simplemente no se muestra.
        }
    }
}

/** Se dispara a la hora elegida: muestra el aviso y agenda el del día siguiente. */
class RecordatorioReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = (context.applicationContext as EsfocarApplication).preferencias
        val r = prefs.recordatorio.value
        if (!r.activo) return
        Recordatorios.mostrarNotificacion(context, prefs.nombre.value)
        Recordatorios.programar(context, r.hora, r.minuto)
    }
}

/** Tras reiniciar el teléfono las alarmas se pierden: se vuelven a agendar. */
class ArranqueReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val r = (context.applicationContext as EsfocarApplication).preferencias.recordatorio.value
        if (r.activo) Recordatorios.programar(context, r.hora, r.minuto)
    }
}
