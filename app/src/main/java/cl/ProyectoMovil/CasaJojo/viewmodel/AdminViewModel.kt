package cl.ProyectoMovil.CasaJojo.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cl.ProyectoMovil.CasaJojo.data.repository.MenuRepository
import cl.ProyectoMovil.CasaJojo.data.room.AppDatabase
import cl.ProyectoMovil.CasaJojo.data.room.PedidoEntity
import cl.ProyectoMovil.CasaJojo.data.room.PlatoEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: MenuRepository) : ViewModel() {

    val pedidos: StateFlow<List<PedidoEntity>> = repository.pedidosActuales
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val platosCatalogo: StateFlow<List<PlatoEntity>> = repository.todosLosPlatos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun cambiarEstado(pedido: PedidoEntity, estado: String) {
        viewModelScope.launch {
            repository.cambiarEstadoPedido(pedido, estado)
        }
    }

    fun eliminarPlato(plato: PlatoEntity) {
        viewModelScope.launch {
            repository.eliminarPlato(plato)
        }
    }

    fun guardarPlato(plato: PlatoEntity, esNuevo: Boolean) {
        viewModelScope.launch {
            if (esNuevo) {
                repository.insertarPlato(plato)
            } else {
                repository.actualizarPlato(plato)
            }
        }
    }

    // Fábrica manual para inyectar el repositorio
    class Factory(private val context: Context) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = AppDatabase.getInstance(context)
            val repository = MenuRepository(db.platoDao(), db.agregadoDao(), db.pedidoDao())
            @Suppress("UNCHECKED_CAST")
            return AdminViewModel(repository) as T
        }
    }
}