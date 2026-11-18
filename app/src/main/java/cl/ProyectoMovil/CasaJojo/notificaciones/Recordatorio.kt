package cl.ProyectoMovil.CasaJojo.notificaciones

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import cl.ProyectoMovil.CasaJojo.MainActivity
import cl.ProyectoMovil.CasaJojo.R
import cl.ProyectoMovil.CasaJojo.ui.components.AvisoHorario
import cl.ProyectoMovil.CasaJojo.ui.components.avisoSegunHora
import cl.ProyectoMovil.CasaJojo.utils.DIAS_RECORDATORIO
import cl.ProyectoMovil.CasaJojo.utils.HORA_LIMITE_PEDIDO
import cl.ProyectoMovil.CasaJojo.utils.HORA_RECORDATORIO
import cl.ProyectoMovil.CasaJojo.utils.MINUTO_RECORDATORIO
import java.util.Calendar
import java.util.Locale

// Recordatorio local: no usa servidor. Android lo dispara a la hora indicada con la app
// abierta o cerrada. Cada vez que suena, se agenda el siguiente (próximo día de atención).
object Recordatorio {

    private const val CANAL_ID = "recordatorio_pedido"
    private const val NOTIFICACION_ID = 1001
    private const val REQUEST_ALARMA = 2001
    private const val REQUEST_ABRIR_APP = 2002

    // Desde Android 8 toda notificación necesita un canal.
    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val canal = NotificationChannel(
            CANAL_ID,
            "Recordatorio de pedido",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Aviso para pedir el almuerzo a tiempo"
            enableVibration(true)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    // Agenda (o reemplaza) la alarma del próximo recordatorio.
    fun programarSiguiente(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                proximoDisparo().timeInMillis,
                intentAlarma(context)
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Primer instante futuro con la hora del recordatorio que caiga en un día de atención.
    internal fun proximoDisparo(ahora: Calendar = Calendar.getInstance()): Calendar {
        val candidato = (ahora.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, HORA_RECORDATORIO)
            set(Calendar.MINUTE, MINUTO_RECORDATORIO)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        while (candidato.timeInMillis <= ahora.timeInMillis ||
            candidato.get(Calendar.DAY_OF_WEEK) !in DIAS_RECORDATORIO
        ) {
            candidato.add(Calendar.DAY_OF_YEAR, 1)
        }
        return candidato
    }

    fun puedeNotificar(context: Context): Boolean {
        val permiso = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return permiso && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    @SuppressLint("MissingPermission") // el permiso se comprueba en puedeNotificar()
    fun mostrar(context: Context, forzar: Boolean = false) {
        if (!puedeNotificar(context)) return

        // Solo filtra horario si NO es una prueba/demostración (forzar = true)
        if (!forzar) {
            val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            if (avisoSegunHora(hora) != AvisoHorario.PEDIR_ANTES_DEL_LIMITE) return
        }

        crearCanal(context)

        val abrirApp = PendingIntent.getActivity(
            context,
            REQUEST_ABRIR_APP,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val texto = "Pide tu almuerzo antes de las " +
            String.format(Locale.ROOT, "%02d:00", HORA_LIMITE_PEDIDO) +
            " para que esté listo a la hora que elijas."

        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle("Casa JoJo")
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(abrirApp)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICACION_ID, notificacion)
    }

    private fun intentAlarma(context: Context): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            REQUEST_ALARMA,
            Intent(context, RecordatorioReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
}
