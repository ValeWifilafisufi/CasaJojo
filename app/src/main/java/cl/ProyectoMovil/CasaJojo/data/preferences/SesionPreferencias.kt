package cl.ProyectoMovil.CasaJojo.data.preferences

import android.content.Context

// Guarda la sesión en un archivo de SharedPreferences (clave/valor del dispositivo), así
// sobrevive al cerrar la app. Los usuarios y pedidos siguen en Room; esto es solo
// "quién tiene la sesión iniciada".
class SesionPreferencias(context: Context) {

    private val preferencias =
        context.applicationContext.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    fun nombreUsuario(): String? = preferencias.getString(CLAVE_NOMBRE, null)

    fun esAdmin(): Boolean = preferencias.getBoolean(CLAVE_ADMIN, false)

    fun guardar(nombre: String, esAdmin: Boolean) {
        preferencias.edit()
            .putString(CLAVE_NOMBRE, nombre)
            .putBoolean(CLAVE_ADMIN, esAdmin)
            .apply()
    }

    fun borrar() {
        preferencias.edit().clear().apply()
    }

    private companion object {
        const val CLAVE_NOMBRE = "nombre_usuario"
        const val CLAVE_ADMIN = "es_admin"
    }
}
