package cl.ProyectoMovil.CasaJojo.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pedidos")
data class PedidoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombreCliente: String,
    val descripcionItems: String,
    val total: Int,
    val horaRetiro: String,
    val estado: String
)