package cl.ProyectoMovil.CasaJojo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.ProyectoMovil.CasaJojo.data.repository.MenuRepository
import cl.ProyectoMovil.CasaJojo.data.room.AppDatabase
import cl.ProyectoMovil.CasaJojo.data.room.PlatoEntity
import cl.ProyectoMovil.CasaJojo.utils.fechaDeHoy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

// Todo lo que la pantalla necesita para dibujarse, en un solo objeto.
data class MenuUiState(
    val fecha: String = "",
    val platos: List<PlatoEntity> = emptyList(),
    val agregados: List<String> = emptyList(),
    val busqueda: String = ""
)

// El ViewModel sobrevive a rotaciones de pantalla; la pantalla solo observa
// "estado" y le avisa de lo que hace el usuario (por ejemplo, escribir en el buscador).
class MenuViewModel(application: Application) : AndroidViewModel(application) {

    private val baseDeDatos = AppDatabase.getInstance(application)
    private val repositorio = MenuRepository(baseDeDatos.platoDao(), baseDeDatos.agregadoDao(), baseDeDatos.pedidoDao())

    private val busqueda = MutableStateFlow("")
    private val fecha = fechaDeHoy()

    // combine: cada vez que cambia la lista de platos, la de agregados o el texto
    // buscado, se recalcula el estado completo.
    val estado: StateFlow<MenuUiState> =
        combine(
            repositorio.platosDisponibles,
            repositorio.agregadosDisponibles,
            busqueda
        ) { platos, agregados, texto ->
            MenuUiState(
                fecha = fecha,
                platos = platos.filter { it.nombre.contains(texto.trim(), ignoreCase = true) },
                agregados = agregados.map { it.nombre },
                busqueda = texto
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MenuUiState(fecha = fecha)
        )

    fun onBusquedaChange(texto: String) {
        busqueda.value = texto
    }
}