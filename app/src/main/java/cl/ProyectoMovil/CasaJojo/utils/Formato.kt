package cl.ProyectoMovil.CasaJojo.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
fun fechaDeHoy(): String {
    val formato = SimpleDateFormat("EEEE d 'de' MMMM", Locale.forLanguageTag("es-CL"))
    return formato.format(Date()).replaceFirstChar { it.uppercase() }
}

// Horas de retiro disponibles: "12:00", "12:15", ... "16:00".
fun horasDeRetiro(): List<String> =
    (RETIRO_DESDE_MIN..RETIRO_HASTA_MIN step RETIRO_INTERVALO_MIN).map {
        String.format(Locale.ROOT, "%02d:%02d", it / 60, it % 60)
    }
