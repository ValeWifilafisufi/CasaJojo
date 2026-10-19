package cl.ProyectoMovil.CasaJojo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.ProyectoMovil.CasaJojo.data.repository.UsuarioRepository
import cl.ProyectoMovil.CasaJojo.data.room.AppDatabase
import cl.ProyectoMovil.CasaJojo.data.room.UsuarioEntity
import cl.ProyectoMovil.CasaJojo.utils.esEmailAdmin
import cl.ProyectoMovil.CasaJojo.utils.esEmailValido
import cl.ProyectoMovil.CasaJojo.utils.esTelefonoValido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistroUiState(
    val correo: String= "",
    val nombre: String="",
    val telefono: String= "",
    val contraseña: String= "",
    val confirmacionContraseña: String= "",
    val error: String? = null,
    val exito: Boolean = false
    )

class RegistroViewModel(application: Application): AndroidViewModel(application){

    private val usuarioRepository = UsuarioRepository(AppDatabase.getInstance(application).usuarioDao())
    private val privEstado = MutableStateFlow(RegistroUiState())
    val estado: StateFlow<RegistroUiState> = privEstado.asStateFlow()

    fun cambioCorreo(nuevo: String) = privEstado.update { it.copy(correo = nuevo, error = null) }
    fun cambioNombre(nuevo: String) = privEstado.update { it.copy(nombre = nuevo, error = null)}
    fun cambioTelefono(nuevo: String) = privEstado.update { it.copy(telefono = nuevo, error = null)}
    fun cambioContraseña(nuevo: String) = privEstado.update { it.copy(contraseña = nuevo, error = null)}
    fun cambioConfirmacion(nuevo: String) = privEstado.update { it.copy(confirmacionContraseña = nuevo, error = null)}

    fun registrar(){
        val actual = privEstado.value

        if (actual.correo.isBlank() || actual.telefono.isBlank() || actual.contraseña.isBlank() || actual.confirmacionContraseña.isBlank() || actual.nombre.isBlank()){
            privEstado.update { it.copy(error= "Completa todos los campos.") }
            return
        }
        if (!esEmailValido(actual.correo)){
            privEstado.update { it.copy(error = "El formato del correo no es valido.") }
            return
        }
        if(!esTelefonoValido(actual.telefono)) {
            privEstado.update { it.copy(error = "El teléfono debe tener 9 dígitos y empezar con 9 (ej: 912345678).") }
            return
        }
        if (actual.contraseña != actual.confirmacionContraseña){
            privEstado.update{ it.copy(error = "Las contraseñas no coinciden")}
            return
        }
        viewModelScope.launch {
            val existe = usuarioRepository.buscarPorCorreo(actual.correo)
            if (existe != null){
                privEstado.update { it.copy(error = "El correo ya esta registrado.") }
                return@launch
            }

            usuarioRepository.registrar(
                UsuarioEntity(
                    correo = actual.correo.trim(),
                    nombre = actual.nombre.trim(),
                    telefono = actual.telefono.trim(),
                    contraseña = actual.contraseña
                )
            )

            privEstado.update { it.copy(exito = true, error = null) }
        }
    }


}