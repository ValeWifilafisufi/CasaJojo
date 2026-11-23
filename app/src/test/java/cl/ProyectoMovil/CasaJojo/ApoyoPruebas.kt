package cl.ProyectoMovil.CasaJojo

import android.app.Application
import android.content.SharedPreferences
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk

fun crearPreferenciasEnMemoria(): SharedPreferences {
    val datos = mutableMapOf<String, Any?>()
    val editor = mockk<SharedPreferences.Editor>()
    every { editor.putString(any(), any()) } answers {
        datos[firstArg()] = secondArg<String?>()
        editor
    }
    every { editor.putBoolean(any(), any()) } answers {
        datos[firstArg()] = secondArg<Boolean>()
        editor
    }
    every { editor.clear() } answers {
        datos.clear()
        editor
    }
    every { editor.apply() } just Runs

    val preferencias = mockk<SharedPreferences>()
    every { preferencias.edit() } returns editor
    every { preferencias.getString(any(), any()) } answers { datos[firstArg()] as? String ?: secondArg() }
    every { preferencias.getBoolean(any(), any()) } answers { datos[firstArg()] as? Boolean ?: secondArg() }
    return preferencias
}

fun crearAplicacionFalsa(preferencias: SharedPreferences = crearPreferenciasEnMemoria()): Application {
    val aplicacion = mockk<Application>(relaxed = true)
    every { aplicacion.applicationContext } returns aplicacion
    every { aplicacion.getSharedPreferences(any(), any()) } returns preferencias
    return aplicacion
}
