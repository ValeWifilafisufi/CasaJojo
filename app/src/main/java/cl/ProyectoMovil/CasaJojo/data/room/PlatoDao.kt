package cl.ProyectoMovil.CasaJojo.data.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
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

    // Consultas exclusivas para el panel de administración
    @Query("SELECT * FROM platos ORDER BY id DESC")
    fun verTodos(): Flow<List<PlatoEntity>>

    @Insert
    suspend fun insertar(plato: PlatoEntity)

    @Update
    suspend fun actualizar(plato: PlatoEntity)

    @Delete
    suspend fun eliminar(plato: PlatoEntity)
}