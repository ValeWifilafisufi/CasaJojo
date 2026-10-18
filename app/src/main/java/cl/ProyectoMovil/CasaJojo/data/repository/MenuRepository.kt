package cl.ProyectoMovil.CasaJojo.data.repository

import cl.ProyectoMovil.CasaJojo.data.room.AgregadoDao
import cl.ProyectoMovil.CasaJojo.data.room.AgregadoEntity
import cl.ProyectoMovil.CasaJojo.data.room.PedidoDao
import cl.ProyectoMovil.CasaJojo.data.room.PedidoEntity
import cl.ProyectoMovil.CasaJojo.data.room.PlatoDao
import cl.ProyectoMovil.CasaJojo.data.room.PlatoEntity
import kotlinx.coroutines.flow.Flow

// El repositorio es el único que habla con los DAO. Los ViewModel le piden
// datos a él y estos no saben si vienen de Room, de un archivo o de X lugar
class MenuRepository(
    private val platoDao: PlatoDao,
    private val agregadoDao: AgregadoDao,
    private val pedidoDao: PedidoDao
) {
    // Los platos que hoy se ofrecen (el del día, el vegetariano y los fijos).
    val platosDisponibles: Flow<List<PlatoEntity>> = platoDao.verDisponibles()

    // Los agregados de hoy entre los que el cliente elige 1.
    val agregadosDisponibles: Flow<List<AgregadoEntity>> = agregadoDao.verDisponibles()

    // Operaciones del Administrador
    val todosLosPlatos: Flow<List<PlatoEntity>> = platoDao.verTodos()
    val pedidosActuales: Flow<List<PedidoEntity>> = pedidoDao.verPedidosActuales()

    // El cliente confirma su carrito, el pedido queda guardado para el panel del admin
    suspend fun insertarPedido(pedido: PedidoEntity) {
        pedidoDao.insertar(pedido)
    }

    suspend fun cambiarEstadoPedido(pedido: PedidoEntity, nuevoEstado: String) {
        pedidoDao.actualizar(pedido.copy(estado = nuevoEstado))
    }

    suspend fun eliminarPlato(plato: PlatoEntity) {
        platoDao.eliminar(plato)
    }

    suspend fun insertarPlato(plato: PlatoEntity) {
        platoDao.insertar(plato)
    }

    suspend fun actualizarPlato(plato: PlatoEntity) {
        platoDao.actualizar(plato)
    }
}