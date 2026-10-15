package cl.ProyectoMovil.CasaJojo.viewmodel

import androidx.lifecycle.ViewModel
import cl.ProyectoMovil.CasaJojo.data.room.PlatoEntity
import cl.ProyectoMovil.CasaJojo.model.ItemCarrito
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Datos del pedido ya confirmado, para mostrarlos en la alerta final.
data class PedidoConfirmado(val hora: String, val total: Int, val raciones: Int)

data class CarritoUiState(
    val items: List<ItemCarrito> = emptyList(),
    val confirmacion: PedidoConfirmado? = null
) {
    val total: Int get() = items.sumOf { it.subtotal }
    val cantidadTotal: Int get() = items.sumOf { it.cantidad }
}

// Un único CarritoViewModel se comparte entre el menú (agrega platos) y la
// pantalla del carrito (modifica y confirma). No usa Room: el carrito vive en memoria
// mientras la app está abierta (no hay pago, el pedido se retira en el local).
class CarritoViewModel : ViewModel() {

    private val _estado = MutableStateFlow(CarritoUiState())
    val estado: StateFlow<CarritoUiState> = _estado.asStateFlow()

    fun agregar(plato: PlatoEntity, acompanamiento: String) = _estado.update { actual ->
        val existe = actual.items.any { it.platoId == plato.id && it.acompanamiento == acompanamiento }
        val nuevos = if (existe) {
            actual.items.map {
                if (it.platoId == plato.id && it.acompanamiento == acompanamiento) {
                    it.copy(cantidad = it.cantidad + 1)
                } else it
            }
        } else {
            actual.items + ItemCarrito(
                platoId = plato.id,
                nombre = plato.nombre,
                imagen = plato.imagen,
                precioUnitario = plato.precio,
                acompanamiento = acompanamiento
            )
        }
        actual.copy(items = nuevos)
    }

    fun aumentar(clave: String) = cambiarCantidad(clave, +1)

    // Mínimo 1: para quitar la línea completa se usa eliminar().
    fun disminuir(clave: String) = cambiarCantidad(clave, -1)

    fun eliminar(clave: String) = _estado.update { actual ->
        actual.copy(items = actual.items.filterNot { it.clave == clave })
    }

    // Guarda el resumen del pedido (para la alerta) y deja el carrito vacío.
    fun confirmarPedido(hora: String) = _estado.update { actual ->
        if (actual.items.isEmpty()) actual
        else CarritoUiState(
            items = emptyList(),
            confirmacion = PedidoConfirmado(hora, actual.total, actual.cantidadTotal)
        )
    }

    fun cerrarConfirmacion() = _estado.update { it.copy(confirmacion = null) }

    private fun cambiarCantidad(clave: String, delta: Int) = _estado.update { actual ->
        actual.copy(items = actual.items.map {
            if (it.clave == clave) it.copy(cantidad = (it.cantidad + delta).coerceAtLeast(1)) else it
        })
    }
}
