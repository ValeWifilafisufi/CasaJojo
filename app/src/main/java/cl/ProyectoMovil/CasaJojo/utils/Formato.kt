package cl.ProyectoMovil.CasaJojo.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.SimpleTimeZone

// 4600 -> "$4.600" formateo chileno punto como separador de miles
fun formatearPrecio(precio: Int): String {
    val simbolos = DecimalFormatSymbols(Locale.forLanguageTag("es-CL")).apply {
        groupingSeparator = '.'
    }
    return "$" + DecimalFormat("#,###", simbolos).format(precio)
}

// Fecha de hoy en español, por ejemplo: "Jueves 24 de septiembre".
// Se usa SimpleDateFormat y no java.time porque java.time exige Android 8 (API 26)
// y esta app soporta desde Android 7 (minSdk 24) posible cambio)??
// El parámetro "hoy" permite probarla con una fecha fija; por defecto es la fecha actual.
fun fechaDeHoy(hoy: Date = Date()): String {
    val formato = SimpleDateFormat("EEEE d 'de' MMMM", Locale.forLanguageTag("es-CL"))
    return formato.format(hoy).replaceFirstChar { it.uppercase() }
}

// Horas de retiro disponibles: "12:00", "12:15", ... "16:00".
fun horasDeRetiro(): List<String> =
    (RETIRO_DESDE_MIN..RETIRO_HASTA_MIN step RETIRO_INTERVALO_MIN).map {
        String.format(Locale.ROOT, "%02d:%02d", it / 60, it % 60)
    }

// Función para determinar si el local está abierto.
// Se puede pasar una hora específica para pruebas.
// Si el parámetro "esFeriado" es true, fuerza el estado a Cerrado.
fun estaAbierto(
    ahora: Calendar = Calendar.getInstance(),
    esFeriado: Boolean = false
): Boolean {
    if (esFeriado) return false // Si es feriado, está cerrado todo el día

    val horaActual = ahora.get(Calendar.HOUR_OF_DAY) // Retorna la hora en formato 0 a 23
    return horaActual in HORA_APERTURA until HORA_CIERRE
}
