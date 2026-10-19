package cl.ProyectoMovil.CasaJojo.notificaciones

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging

object NotificacionesFCM {

    const val CANAL_ID_FCM = "fcm_push_notificaciones"
    private const val TAG = "NotificacionesFCM"

    // Tema predeterminado al que se suscriben todos los usuarios de la app
    const val TEMA_GENERAL = "general"
    const val TEMA_MENU_DIARIO = "menu_diario"

    /**
     * Crea el canal de notificaciones requerido para Android 8.0 (API 26) o superior.
     */
    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID_FCM,
                "Anuncios y Promociones",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones enviadas desde el panel de Casa JoJo"
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(canal)
        }
    }

    /**
     * Suscribe el dispositivo a un tema de Firebase Cloud Messaging (ej: "general" o "menu_diario").
     * Esto permite enviar notificaciones masivas desde la consola de Firebase a todos los suscritos.
     */
    fun suscribirATema(tema: String = TEMA_GENERAL) {
        FirebaseMessaging.getInstance().subscribeToTopic(tema)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Suscrito exitosamente al tema FCM: $tema")
                } else {
                    Log.e(TAG, "Error al suscribirse al tema FCM: $tema", task.exception)
                }
            }
    }

    /**
     * Obtiene el token de registro de FCM actual del dispositivo.
     * Sirve para enviar notificaciones de prueba dirigidas específicamente a este dispositivo.
     */
    fun obtenerToken(onTokenObtenido: (String) -> Unit) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful && task.result != null) {
                val token = task.result
                Log.d(TAG, "FCM Token actual: $token")
                onTokenObtenido(token)
            } else {
                Log.e(TAG, "Error al obtener el token FCM", task.exception)
            }
        }
    }
}
