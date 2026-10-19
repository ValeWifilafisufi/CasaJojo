package cl.ProyectoMovil.CasaJojo.notificaciones

import android.app.PendingIntent
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import cl.ProyectoMovil.CasaJojo.MainActivity
import cl.ProyectoMovil.CasaJojo.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FirebaseMensaje : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Nuevo token FCM generado: $token")
        // Suscribirse automáticamente a los temas principales cuando se genera un nuevo token
        NotificacionesFCM.suscribirATema(NotificacionesFCM.TEMA_GENERAL)
        NotificacionesFCM.suscribirATema(NotificacionesFCM.TEMA_MENU_DIARIO)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "Notificación recibida desde FCM. De: ${remoteMessage.from}")

        // Obtener el título y el cuerpo del mensaje
        val titulo = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "Casa JoJo"

        val cuerpo = remoteMessage.notification?.body
            ?: remoteMessage.data["body"]
            ?: "Tienes un nuevo mensaje"

        mostrarNotificacion(titulo, cuerpo)
    }

    private fun mostrarNotificacion(titulo: String, cuerpo: String) {
        if (!Recordatorio.puedeNotificar(this)) return

        NotificacionesFCM.crearCanal(this)

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(this, NotificacionesFCM.CANAL_ID_FCM)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(titulo)
            .setContentText(cuerpo)
            .setStyle(NotificationCompat.BigTextStyle().bigText(cuerpo))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        try {
            val idUnico = (System.currentTimeMillis() % 10000).toInt()
            NotificationManagerCompat.from(this).notify(idUnico, notificacion)
        } catch (e: SecurityException) {
            Log.e(TAG, "Error al mostrar notificación por falta de permisos", e)
        }
    }

    companion object {
        private const val TAG = "FirebaseMensaje"
    }
}
