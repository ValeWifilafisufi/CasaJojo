package cl.ProyectoMovil.CasaJojo.data.repository

import cl.ProyectoMovil.CasaJojo.data.room.AgregadoEntity
import cl.ProyectoMovil.CasaJojo.data.room.PedidoEntity
import cl.ProyectoMovil.CasaJojo.data.room.PlatoEntity
import cl.ProyectoMovil.CasaJojo.model.TipoProducto
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class MenuRepository {

    // Instancia de Firestore (Base de datos en la nube)
    private val db = FirebaseFirestore.getInstance()

    // Los platos que hoy se ofrecen (el del día, el vegetariano y los fijos).
    // Usamos callbackFlow para convertir el "oyente" de Firebase en un Flow.
    // Así la pantalla se actualiza sola al detectar cambios, sin romper MVVM.
    val platosDisponibles: Flow<List<PlatoEntity>> = callbackFlow {
        val suscripcion = db.collection("platos")
            .whereEqualTo("estaDisponible", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    // Leemos los datos de Firestore y los convertimos a nuestra clase PlatoEntity.
                    // Lo hacemos a mano para evitar que la app se caiga si algún dato viene nulo desde la web.
                    val platos = snapshot.documents.mapNotNull { doc ->
                        PlatoEntity(
                            id = doc.getLong("id") ?: 0L,
                            nombre = doc.getString("nombre") ?: "",
                            descripcion = doc.getString("descripcion") ?: "",
                            precio = doc.getLong("precio")?.toInt() ?: 0,
                            imagen = doc.getString("imagen"),
                            tipo = try {
                                TipoProducto.valueOf(doc.getString("tipo") ?: "FIJO")
                            } catch (e: Exception) {
                                TipoProducto.FIJO
                            },
                            etiqueta = doc.getString("etiqueta"),
                            esDelDia = doc.getBoolean("esDelDia") ?: false,
                            estaDisponible = doc.getBoolean("estaDisponible") ?: true
                        )
                    }
                    trySend(platos)
                }
            }
        // Cuando la vista ya no escuche el Flow, desconectamos Firestore para ahorrar recursos.
        awaitClose { suscripcion.remove() }
    }

    // Los agregados de hoy entre los que el cliente elige 1.
    val agregadosDisponibles: Flow<List<AgregadoEntity>> = callbackFlow {
        val suscripcion = db.collection("agregados")
            .whereEqualTo("estaDisponible", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val agregados = snapshot.documents.mapNotNull { doc ->
                        AgregadoEntity(
                            id = doc.getLong("id") ?: 0L,
                            nombre = doc.getString("nombre") ?: "",
                            estaDisponible = doc.getBoolean("estaDisponible") ?: true
                        )
                    }
                    trySend(agregados)
                }
            }
        awaitClose { suscripcion.remove() }
    }

    // Operaciones del Administrador
    val todosLosPlatos: Flow<List<PlatoEntity>> = callbackFlow {
        val suscripcion = db.collection("platos")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val platos = snapshot.documents.mapNotNull { doc ->
                        PlatoEntity(
                            id = doc.getLong("id") ?: 0L,
                            nombre = doc.getString("nombre") ?: "",
                            descripcion = doc.getString("descripcion") ?: "",
                            precio = doc.getLong("precio")?.toInt() ?: 0,
                            imagen = doc.getString("imagen"),
                            tipo = try {
                                TipoProducto.valueOf(doc.getString("tipo") ?: "FIJO")
                            } catch (e: Exception) {
                                TipoProducto.FIJO
                            },
                            etiqueta = doc.getString("etiqueta"),
                            esDelDia = doc.getBoolean("esDelDia") ?: false,
                            estaDisponible = doc.getBoolean("estaDisponible") ?: true
                        )
                    }
                    trySend(platos)
                }
            }
        awaitClose { suscripcion.remove() }
    }

    val pedidosActuales: Flow<List<PedidoEntity>> = callbackFlow {
        val suscripcion = db.collection("pedidos")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val pedidos = snapshot.documents.mapNotNull { doc ->
                        PedidoEntity(
                            id = doc.getLong("id") ?: 0L,
                            nombreCliente = doc.getString("nombreCliente") ?: "",
                            descripcionItems = doc.getString("descripcionItems") ?: "",
                            total = doc.getLong("total")?.toInt() ?: 0,
                            horaRetiro = doc.getString("horaRetiro") ?: "",
                            estado = doc.getString("estado") ?: "Pendiente",
                            tiposProducto = doc.getString("tiposProducto") ?: ""
                        )
                    }
                    // Ordenamos para que los últimos pedidos salgan en el panel
                    trySend(pedidos.sortedByDescending { it.id })
                }
            }
        awaitClose { suscripcion.remove() }
    }

    // El cliente confirma su carrito, el pedido se guarda y viaja a la nube
    suspend fun insertarPedido(pedido: PedidoEntity) {
        // Si el pedido es nuevo (id = 0), generamos un ID usando la hora en milisegundos.
        // Esto permite mantener el tipo "Long" en el código aunque Firestore guarde como String.
        val idReal = if (pedido.id == 0L) System.currentTimeMillis() else pedido.id
        
        val pedidoMap = hashMapOf(
            "id" to idReal,
            "nombreCliente" to pedido.nombreCliente,
            "descripcionItems" to pedido.descripcionItems,
            "total" to pedido.total,
            "horaRetiro" to pedido.horaRetiro,
            "estado" to pedido.estado,
            "tiposProducto" to pedido.tiposProducto
        )
        // Se sube a Firebase con el ID convertido a String como llave del documento
        db.collection("pedidos").document(idReal.toString()).set(pedidoMap)
    }

    suspend fun cambiarEstadoPedido(pedido: PedidoEntity, nuevoEstado: String) {
        // Actualizamos solo el campo "estado" en la nube en el documento especifico
        db.collection("pedidos").document(pedido.id.toString()).update("estado", nuevoEstado)
    }

    suspend fun eliminarPlato(plato: PlatoEntity) {
        db.collection("platos").document(plato.id.toString()).delete()
    }

    suspend fun insertarPlato(plato: PlatoEntity) {
        val idReal = if (plato.id == 0L) System.currentTimeMillis() else plato.id
        val platoMap = hashMapOf(
            "id" to idReal,
            "nombre" to plato.nombre,
            "descripcion" to plato.descripcion,
            "precio" to plato.precio,
            "imagen" to plato.imagen,
            "tipo" to plato.tipo.name,
            "etiqueta" to plato.etiqueta,
            "esDelDia" to plato.esDelDia,
            "estaDisponible" to plato.estaDisponible
        )
        db.collection("platos").document(idReal.toString()).set(platoMap)
    }

    suspend fun actualizarPlato(plato: PlatoEntity) {
        // Para actualizar usamos la misma lógica que insertar, ya que el .set sobreescribe
        // todo el documento manteniendo los datos exactos que vienen del ViewModel
        insertarPlato(plato) 
    }
}
