package cl.ProyectoMovil.CasaJojo.utils
private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
private val TELEFONO_REGEX = Regex("^9[0-9]{8}$")

fun esEmailValido(email: String): Boolean {
    return EMAIL_REGEX.matches(email.trim())
}

fun esEmailAdmin(email: String): Boolean {
    return email.trim().endsWith("@AdminCasaJojo.cl", ignoreCase = true)
}

fun esTelefonoValido(telefono: String): Boolean {
    return TELEFONO_REGEX.matches(telefono.trim())
}