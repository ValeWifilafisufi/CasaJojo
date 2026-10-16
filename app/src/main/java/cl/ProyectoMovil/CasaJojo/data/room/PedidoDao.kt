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

    @Update
    suspend fun actualizar(pedido: PedidoEntity)
}