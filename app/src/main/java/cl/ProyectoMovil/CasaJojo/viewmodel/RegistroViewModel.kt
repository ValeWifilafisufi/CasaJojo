package cl.ProyectoMovil.CasaJojo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.ProyectoMovil.CasaJojo.data.repository.UsuarioRepository
import cl.ProyectoMovil.CasaJojo.data.room.AppDatabase
import cl.ProyectoMovil.CasaJojo.data.room.UsuarioEntity
import cl.ProyectoMovil.CasaJojo.utils.MIN_PASSWORD
import cl.ProyectoMovil.CasaJojo.utils.esContraseñaValida
import cl.ProyectoMovil.CasaJojo.utils.esEmailValido
import cl.ProyectoMovil.CasaJojo.utils.esNombreValido
import cl.ProyectoMovil.CasaJojo.utils.esTelefonoValido
import cl.ProyectoMovil.CasaJojo.utils.hashPassword
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistroUiState(
    val correo: String = "",
    val nombre: String = "",
    val telefono: String = "",
    val contraseña: String = "",
    val confirmacionContraseña: String = "",
    val error: String? = null,
    val exito: Boolean = false
)

class RegistroViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository = UsuarioRepository(AppDatabase.getInstance(application).usuarioDao())
    private val privEstado = MutableStateFlow(RegistroUiState())
    val estado: StateFlow<RegistroUiState> = privEstado.asStateFlow()

    fun cambioCorreo(nuevo: String) = privEstado.update { it.copy(correo = nuevo, error = null) }
    fun cambioNombre(nuevo: String) = privEstado.update { it.copy(nombre = nuevo, error = null) }

    // Solo permite dígitos y corta automáticamente en 9 caracteres
    fun cambioTelefono(nuevo: String) {
        val soloNueveDigitos = nuevo.filter { it.isDigit() }.take(9)
        privEstado.update { it.copy(telefono = soloNueveDigitos, error = null) }
    }

    fun cambioContraseña(nuevo: String) = privEstado.update { it.copy(contraseña = nuevo, error = null) }
    fun cambioConfirmacion(nuevo: String) = privEstado.update { it.copy(confirmacionContraseña = nuevo, error = null) }

    fun registrar() {
        val actual = privEstado.value

        if (!esNombreValido(actual.nombre)) {
            privEstado.update { it.copy(error = "El nombre no puede estar vacío.") }
            return
        }
        if (!esEmailValido(actual.correo)) {
            privEstado.update { it.copy(error = "El formato del correo no es válido.") }
            return
        }
        if (!esTelefonoValido(actual.telefono)) {
            privEstado.update { it.copy(error = "El teléfono debe tener 9 dígitos y empezar con 9 (ej: 912345678).") }
            return
        }
        if (!esContraseñaValida(actual.contraseña)) {
            privEstado.update { it.copy(error = "La contraseña debe tener al menos $MIN_PASSWORD caracteres.") }
            return
        }
        if (actual.contraseña != actual.confirmacionContraseña) {
            privEstado.update { it.copy(error = "Las contraseñas no coinciden.") }
            return
        }

        viewModelScope.launch {
            val existe = usuarioRepository.buscarPorCorreo(actual.correo.trim())
            if (existe != null) {
                privEstado.update { it.copy(error = "El correo ya está registrado.") }
                return@launch
            }

            usuarioRepository.registrar(
                UsuarioEntity(
                    correo = actual.correo.trim(),
                    nombre = actual.nombre.trim(),
                    telefono = actual.telefono.trim(),
                    contraseña = hashPassword(actual.contraseña) // Guardada con SHA-256
                )
            )

            privEstado.update { it.copy(exito = true, error = null) }
        }
    }
}