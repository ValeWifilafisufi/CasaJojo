package cl.ProyectoMovil.CasaJojo.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey val correo: String,
    val nombre: String,
    val telefono: String,
    val contraseña: String
)