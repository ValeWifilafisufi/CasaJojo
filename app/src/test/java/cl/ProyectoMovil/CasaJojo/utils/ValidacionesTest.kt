package cl.ProyectoMovil.CasaJojo.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    // --- 1. HASHING ---
    @Test
    fun hashPassword() {
        val claveOriginal = "CasaJojo2026"
        val hash1 = hashPassword(claveOriginal)
        val hash2 = hashPassword(claveOriginal)
        val hashDistinto = hashPassword("OtraClave123")

        assertNotEquals(claveOriginal, hash1) // No guarda texto plano
        assertEquals(hash1, hash2)            // Misma entrada = mismo hash
        assertNotEquals(hash1, hashDistinto)  // Distinta entrada = distinto hash
        assertEquals(64, hash1.length)        // Largo fijo de SHA-256 en hexadecimal
    }

    // --- 2. NOMBRE ---
    @Test
    fun esNombreValido() {
        assertTrue(esNombreValido("Constanza"))
        assertTrue(esNombreValido("  Juan Pérez  ")) // Tiene caracteres reales además de espacios

        assertFalse(esNombreValido(""))
        assertFalse(esNombreValido("     "))         // Solo espacios en blanco
    }

    // --- 3. CORREO Y ADMIN ---
    @Test
    fun esEmailValido() {
        assertTrue(esEmailValido("cliente@gmail.com"))
        assertTrue(esEmailValido("  usuario.test+1@duocuc.cl  "))

        assertFalse(esEmailValido(""))
        assertFalse(esEmailValido("correo_sin_arroba.com"))
        assertFalse(esEmailValido("usuario@dominio"))
        assertFalse(esEmailValido("@gmail.com"))
    }

    @Test
    fun esEmailAdmin() {
        assertTrue(esEmailAdmin("cocina@AdminCasaJojo.cl"))
        assertTrue(esEmailAdmin("JEFE@admincasajojo.cl"))
        assertTrue(esEmailAdmin("  admin@AdminCasaJojo.cl  "))

        assertFalse(esEmailAdmin("cliente@gmail.com"))
        assertFalse(esEmailAdmin("admin@AdminCasaJojo.cl.otro.com"))
    }

    // --- 4. TELÉFONO ---
    @Test
    fun esTelefonoValido() {
        assertTrue(esTelefonoValido("912345678"))
        assertTrue(esTelefonoValido("  987654321  "))

        assertFalse(esTelefonoValido(""))
        assertFalse(esTelefonoValido("812345678"))  // No empieza con 9
        assertFalse(esTelefonoValido("91234567"))   // Menos de 9 dígitos (8)
        assertFalse(esTelefonoValido("9123456789")) // Más de 9 dígitos (10)
        assertFalse(esTelefonoValido("91234abcd"))  // Contiene letras
    }

    // --- 5. CONTRASEÑA ---
    @Test
    fun esContraseñaValida() {
        val claveCorta = "a".repeat(MIN_PASSWORD - 1) // 6 caracteres
        val claveExacta = "a".repeat(MIN_PASSWORD)    // 7 caracteres
        val claveLarga = "a".repeat(MIN_PASSWORD + 3) // 10 caracteres

        assertFalse(esContraseñaValida(claveCorta))
        assertTrue(esContraseñaValida(claveExacta))
        assertTrue(esContraseñaValida(claveLarga))
    }
}