package cl.ProyectoMovil.CasaJojo.notificaciones

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

// Android lo llama cuando llega la hora del recordatorio, aunque la app esté cerrada.
class RecordatorioReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Recordatorio.mostrar(context)
        Recordatorio.programarSiguiente(context) // deja agendado el siguiente día
    }
}

// Android lo llama al reiniciar el teléfono o actualizar la app (ahí se borran las alarmas).
class ArranqueReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Recordatorio.programarSiguiente(context)
    }
}
