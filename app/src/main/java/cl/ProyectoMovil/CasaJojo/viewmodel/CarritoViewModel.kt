package cl.ProyectoMovil.CasaJojo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.ProyectoMovil.CasaJojo.data.repository.MenuRepository
import cl.ProyectoMovil.CasaJojo.data.room.AppDatabase
import cl.ProyectoMovil.CasaJojo.data.room.PedidoEntity
import cl.ProyectoMovil.CasaJojo.data.room.PlatoEntity
import cl.ProyectoMovil.CasaJojo.model.ItemCarrito
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
// pantalla del carrito (modifica y confirma). El carrito vive en memoria mientras la app
// está abierta; al CONFIRMAR, el pedido se guarda en Room para que el admin lo vea
// (no hay pago, el pedido se retira en el local).
class CarritoViewModel(application: Application) : AndroidViewModel(application) {

    private val baseDeDatos = AppDatabase.getInstance(application)
    private val repositorio =
        MenuRepository(baseDeDatos.platoDao(), baseDeDatos.agregadoDao(), baseDeDatos.pedidoDao())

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
                acompanamiento = acompanamiento,
                tipo = plato.tipo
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

    // Guarda el pedido en la base de datos (el admin lo ve en su panel), arma el resumen
    // para la alerta y deja el carrito vacío.
    fun confirmarPedido(hora: String) {
        val actual = _estado.value
        if (actual.items.isEmpty()) return

        viewModelScope.launch { repositorio.insertarPedido(armarPedido(actual, hora)) }

        _estado.value = CarritoUiState(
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

    // Convierte el carrito en un pedido listo para guardar.
    private fun armarPedido(carrito: CarritoUiState, hora: String) = PedidoEntity(
        // Todavía no hay login: cuando exista, aquí va el nombre del cliente con sesión.
        nombreCliente = "Cliente",
        descripcionItems = carrito.items.joinToString("\n") { item ->
            val agregado = if (item.acompanamiento.isBlank()) "" else " · ${item.acompanamiento}"
            "${item.cantidad}× ${item.nombre}$agregado"
        },
        total = carrito.total,
        horaRetiro = hora,
        estado = "Pendiente",
        tiposProducto = carrito.items.map { it.tipo }.distinct().joinToString(",") { it.name }
    )
}