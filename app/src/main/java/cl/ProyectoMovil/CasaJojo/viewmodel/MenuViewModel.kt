package cl.ProyectoMovil.CasaJojo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.ProyectoMovil.CasaJojo.data.repository.MenuRepository
import cl.ProyectoMovil.CasaJojo.data.room.AppDatabase
import cl.ProyectoMovil.CasaJojo.data.room.PlatoEntity
import cl.ProyectoMovil.CasaJojo.utils.estaAbierto
import cl.ProyectoMovil.CasaJojo.utils.fechaDeHoy
import cl.ProyectoMovil.CasaJojo.data.repository.FeriadoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Todo lo que la pantalla necesita para dibujarse, en un solo objeto.
data class MenuUiState(
    val fecha: String = "",
    val platos: List<PlatoEntity> = emptyList(),
    val agregados: List<String> = emptyList(),
    val busqueda: String = "",
    val estaAbierto: Boolean = true // Estado reactivo de la tienda
)

// El ViewModel sobrevive a rotaciones de pantalla; la pantalla solo observa
// "estado" y le avisa de lo que hace el usuario (por ejemplo, escribir en el buscador).
class MenuViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = MenuRepository()
    private val feriadoRepository = FeriadoRepository()

    private val busqueda = MutableStateFlow("")
    private val fecha = fechaDeHoy()
    
    // Estado para guardar el mensaje del feriado si la API lo confirma
    private val _feriadoDeHoy = MutableStateFlow<String?>(null)
    val feriadoDeHoy: StateFlow<String?> = _feriadoDeHoy.asStateFlow()

    init {
        verificarFeriado()
    }

    private fun verificarFeriado() {
        viewModelScope.launch {
            val motivoFeriado = feriadoRepository.obtenerFeriadoDeHoy()
            _feriadoDeHoy.value = motivoFeriado
        }
    }

    // combine: Recalcula el estado completo cada vez que hay cambios en:
    // lista de platos, agregados, texto buscado o el estado del feriado.
    val estado: StateFlow<MenuUiState> =
        combine(
            repositorio.platosDisponibles,
            repositorio.agregadosDisponibles,
            busqueda,
            _feriadoDeHoy
        ) { platos, agregados, texto, motivoFeriado ->
            MenuUiState(
                fecha = fecha,
                platos = platos.filter { it.nombre.contains(texto.trim(), ignoreCase = true) },
                agregados = agregados.map { it.nombre },
                busqueda = texto,
                estaAbierto = estaAbierto(esFeriado = motivoFeriado != null)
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