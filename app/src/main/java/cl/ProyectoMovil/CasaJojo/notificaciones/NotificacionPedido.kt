package cl.ProyectoMovil.CasaJojo.notificaciones

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import cl.ProyectoMovil.CasaJojo.MainActivity
import cl.ProyectoMovil.CasaJojo.R

object NotificacionPedido {

    private const val CANAL_ID = "estado_pedidos"

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val canal = NotificationChannel(
            CANAL_ID,
            "Estado de pedidos",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Avisos cuando tu pedido está listo para retiro o fue entregado"
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    @SuppressLint("MissingPermission")
    fun mostrar(context: Context, pedidoId: Long, nuevoEstado: String) {
        if (!Recordatorio.puedeNotificar(context)) return

        val numeroPedido = "#${pedidoId.toString().padStart(3, '0')}"

        val (titulo, texto) = when (nuevoEstado) {
            "Listo para retiro" -> "¡Pedido listo en Casa JoJo!" to "Tu pedido $numeroPedido esta listo!! Ya puedes retirarlo"
            "Entregado" -> "¡Pedido entregado!" to "Gracias por tu preferencia, Tu pedido $numeroPedido ya fue entregado"
            else -> return
        }

        crearCanal(context)

        val requestCode = pedidoId.toInt()

        val abrirApp = PendingIntent.getActivity(
            context,
            requestCode,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(abrirApp)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(requestCode, notificacion)
    }
}