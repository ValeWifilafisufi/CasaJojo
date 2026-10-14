package cl.ProyectoMovil.CasaJojo.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AgregadoDao {

    // Solo los agregados que hoy se ofrecen, como es un Flow, si el admin desactiva uno,
    // desaparece de la pantalla sin hacer nada más.
    @Query("SELECT * FROM agregados WHERE estaDisponible = 1 ORDER BY id")
    fun verDisponibles(): Flow<List<AgregadoEntity>>

    @Insert
    suspend fun insertarTodos(agregados: List<AgregadoEntity>)
}