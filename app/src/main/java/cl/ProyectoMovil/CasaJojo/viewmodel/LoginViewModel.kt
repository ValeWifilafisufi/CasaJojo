package cl.ProyectoMovil.CasaJojo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.ProyectoMovil.CasaJojo.data.repository.UsuarioRepository
import cl.ProyectoMovil.CasaJojo.data.room.AppDatabase
import cl.ProyectoMovil.CasaJojo.utils.esEmailAdmin
import cl.ProyectoMovil.CasaJojo.utils.esEmailValido
import cl.ProyectoMovil.CasaJojo.utils.hashPassword
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val correo: String = "",
    val nombreUsuario: String = "",
    val contraseña: String = "",
    val esAdmin: Boolean = false,
    val error: String? = null,
    val exito: Boolean = false
)

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository = UsuarioRepository(AppDatabase.getInstance(application).usuarioDao())
    private val privEstado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = privEstado.asStateFlow()

    fun cambioCorreo(nuevo: String) = privEstado.update { it.copy(correo = nuevo, error = null) }
    fun cambioContraseña(nuevo: String) = privEstado.update { it.copy(contraseña = nuevo, error = null) }

    fun iniciarSesion() {
        val actual = privEstado.value

        if (actual.correo.isBlank() || actual.contraseña.isBlank()) {
            privEstado.update { it.copy(error = "Ingresa correo y contraseña") }
            return
        }

        if (!esEmailValido(actual.correo)) {
            privEstado.update { it.copy(error = "Formato de correo inválido.") }
            return
        }

        viewModelScope.launch {
            val correoLimpio = actual.correo.trim()
            val usuario = usuarioRepository.buscarPorCorreo(correoLimpio)

            if (usuario == null) {
                privEstado.update { it.copy(error = "Correo no registrado") }
            } else if (usuario.contraseña != hashPassword(actual.contraseña)) {
                // Compara la contraseña ingresada (hasheada en el momento) con la guardada en Room
                privEstado.update { it.copy(error = "Contraseña incorrecta") }
            } else {
                val admin = esEmailAdmin(usuario.correo)
                privEstado.update {
                    it.copy(
                        exito = true,
                        esAdmin = admin,
                        nombreUsuario = usuario.nombre,
                        error = null
                    )
                }
            }
        }
    }

    fun resetearEstado() {
        privEstado.value = LoginUiState()
    }
}