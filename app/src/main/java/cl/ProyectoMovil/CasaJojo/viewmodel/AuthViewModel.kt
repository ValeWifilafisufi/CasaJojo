
package cl.ProyectoMovil.CasaJojo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cl.ProyectoMovil.CasaJojo.data.preferences.SesionPreferencias
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SesionUiState(
    val nombreUsuario: String? = null,
    val esAdmin: Boolean = false
)

// La sesión se guarda en el dispositivo: al abrir la app se recupera la que había.
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencias = SesionPreferencias(application)

    private val _sesion = MutableStateFlow(
        SesionUiState(
            nombreUsuario = preferencias.nombreUsuario(),
            esAdmin = preferencias.esAdmin()
        )
    )
    val sesion: StateFlow<SesionUiState> = _sesion.asStateFlow()

    fun iniciarSesion(nombre: String, esAdmin: Boolean) {
        preferencias.guardar(nombre, esAdmin)
        _sesion.update { SesionUiState(nombreUsuario = nombre, esAdmin = esAdmin) }
    }

    fun cerrarSesion() {
        preferencias.borrar()
        _sesion.update { SesionUiState() }
    }
}
