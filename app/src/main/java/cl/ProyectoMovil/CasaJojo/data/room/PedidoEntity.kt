package cl.ProyectoMovil.CasaJojo.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import cl.ProyectoMovil.CasaJojo.model.TipoProducto

@Entity(tableName = "pedidos")
data class PedidoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombreCliente: String,
    val descripcionItems: String,
    val total: Int,
    val horaRetiro: String,
    val estado: String,
    // Tipos de plato que trae el pedido, separados por coma: "DEL_DIA,FIJO".
    // El panel del admin los usa para mostrar si es menú del día o menú fijo.
    val tiposProducto: String = ""
) {
    // Lista desde "tiposProducto".
    val tipos: List<TipoProducto>
        get() = tiposProducto.split(",").mapNotNull { nombre ->
            TipoProducto.entries.firstOrNull { it.name == nombre.trim() }
        }
}