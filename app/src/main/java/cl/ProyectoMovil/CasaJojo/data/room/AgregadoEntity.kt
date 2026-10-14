package cl.ProyectoMovil.CasaJojo.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

// Cada fila de la tabla "agregados" (puré, arroz, fideos...). Es una lista común
// para todos los platos: el cliente elige 1 agregado independiente del plato
@Entity(tableName = "agregados")
data class AgregadoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    // "Agregados de hoy": el admin puede desactivar uno si hoy no está disp
    val estaDisponible: Boolean = true
)