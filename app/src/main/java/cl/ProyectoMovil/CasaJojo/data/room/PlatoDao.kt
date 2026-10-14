package cl.ProyectoMovil.CasaJojo.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// El DAO declara QUÉ consultas existen; Room genera el código que las ejecuta.
@Dao
interface PlatoDao {

    // Devuelve un Flow: Room vuelve a emitir la lista cada vez que la tabla
    // cambia, así la pantalla se actualiza sola (por ejemplo, cuando el admin
    // cambie el plato del día).
    // Orden: primero el plato del día, luego el vegetariano, luego los fijos
    // (de más barato a más caro).
    @Query(
        "SELECT * FROM platos WHERE estaDisponible = 1 " +
                "ORDER BY CASE tipo WHEN 'DEL_DIA' THEN 0 WHEN 'VEGETARIANO' THEN 1 ELSE 2 END, " +
                "precio, id"
    )
    fun verDisponibles(): Flow<List<PlatoEntity>>

    @Insert
    suspend fun insertarTodos(platos: List<PlatoEntity>)
}