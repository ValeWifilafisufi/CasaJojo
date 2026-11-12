package cl.ProyectoMovil.CasaJojo.utils

import java.security.MessageDigest

const val MIN_PASSWORD = 7

private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
private val TELEFONO_REGEX = Regex("^9[0-9]{8}$")

fun hashPassword(contraseña: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(contraseña.toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}

fun esNombreValido(nombre: String): Boolean {
    return nombre.trim().isNotEmpty()
}

fun esEmailValido(email: String): Boolean {
    return EMAIL_REGEX.matches(email.trim())
}

fun esEmailAdmin(email: String): Boolean {
    return email.trim().endsWith("@AdminCasaJojo.cl", ignoreCase = true)
}

fun esTelefonoValido(telefono: String): Boolean {
    return TELEFONO_REGEX.matches(telefono.trim())
}

fun esContraseñaValida(contraseña: String): Boolean {
    return contraseña.length >= MIN_PASSWORD
}