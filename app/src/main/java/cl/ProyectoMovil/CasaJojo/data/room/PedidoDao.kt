package cl.ProyectoMovil.CasaJojo.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PedidoDao {
    @Query("SELECT * FROM pedidos ORDER BY id DESC")
    fun verPedidosActuales(): Flow<List<PedidoEntity>>

    @Insert
    suspend fun insertarTodos(pedidos: List<PedidoEntity>)
    // Guarda un pedido nuevo (el que confirma el cliente desde el carrito)
    @Insert
    suspend fun insertar(pedido: PedidoEntity)
    @Update
    suspend fun actualizar(pedido: PedidoEntity)
}