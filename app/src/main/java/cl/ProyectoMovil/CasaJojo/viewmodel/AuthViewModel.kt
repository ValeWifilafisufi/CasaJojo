package cl.ProyectoMovil.CasaJojo.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SesionUiState(
    val nombreUsuario: String? = null,
    val esAdmin: Boolean = false
)

class AuthViewModel : ViewModel() {

    private val _sesion = MutableStateFlow(SesionUiState())
    val sesion: StateFlow<SesionUiState> = _sesion.asStateFlow()

    fun iniciarSesion(nombre: String, esAdmin: Boolean) {
        _sesion.update { SesionUiState(nombreUsuario = nombre, esAdmin = esAdmin) }
    }

    fun cerrarSesion() {
        _sesion.update { SesionUiState() }
    }
}