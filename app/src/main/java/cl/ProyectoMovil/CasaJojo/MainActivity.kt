package cl.ProyectoMovil.CasaJojo

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cl.ProyectoMovil.CasaJojo.notificaciones.NotificacionesFCM
import cl.ProyectoMovil.CasaJojo.notificaciones.PedirPermisoNotificaciones
import cl.ProyectoMovil.CasaJojo.notificaciones.Recordatorio
import cl.ProyectoMovil.CasaJojo.ui.theme.CasaJojoTheme
import cl.ProyectoMovil.CasaJojo.ui.navigation.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La app es solo oscura: forzamos íconos claros en la barra de estado
        // y de navegación (si no, en un teléfono con tema claro se verían negros sobre negro).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        // Deja agendado el próximo recordatorio local en el sistema
        Recordatorio.crearCanal(this)
        Recordatorio.programarSiguiente(this)

        // Inicializar canal de Notificaciones Push (FCM), suscribirse al tema general e imprimir token en Logcat
        NotificacionesFCM.crearCanal(this)
        NotificacionesFCM.suscribirATema(NotificacionesFCM.TEMA_GENERAL)
        NotificacionesFCM.obtenerToken { }

        setContent {
            CasaJojoTheme {
                PedirPermisoNotificaciones(
                    onPermisoConcedido = {
                        // Una vez concedido el permiso, mostramos la notificación de prueba
                        Recordatorio.mostrar(this, forzar = true)
                    }
                )
                AppNavigation()
            }
        }
    }
}
