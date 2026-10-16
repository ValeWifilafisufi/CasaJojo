package cl.ProyectoMovil.CasaJojo.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import cl.ProyectoMovil.CasaJojo.model.TipoProducto

// Cada fila de la tabla "platos". Reemplaza a la antigua clase Plato:
// la usamos directamente en la pantalla, sin una segunda clase "modelo".
@Entity(tableName = "platos")
data class PlatoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val descripcion: String,
    // Pesos chilenos: no tienen decimales, por eso Int.
    val precio: Int,
    // Foto del plato: el nombre de una imagen incluida en la app (ej "guatitas")
    // o la URI de una foto elegida por el admin (ej. "content://..."). Puede ser null.
    // revisar en ImagenProducto.kt.
    val imagen: String? = null,
    val tipo: TipoProducto = TipoProducto.FIJO,
    val etiqueta: String? = null,
    val esDelDia: Boolean = false,
    // true  = se ofrece HOY a los clientes.
    // false = está registrado pero hoy no se ofrece (el admin lo debe  activa).
    val estaDisponible: Boolean = true
)