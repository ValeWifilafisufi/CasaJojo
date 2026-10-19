package cl.ProyectoMovil.CasaJojo.data.repository

import cl.ProyectoMovil.CasaJojo.data.room.UsuarioDao
import cl.ProyectoMovil.CasaJojo.data.room.UsuarioEntity

// Igual que MenuRepository: los ViewModel de login y registro le piden los usuarios a él
// y no saben que por debajo hay un DAO de Room.
class UsuarioRepository(private val usuarioDao: UsuarioDao) {

    suspend fun buscarPorCorreo(correo: String): UsuarioEntity? =
        usuarioDao.obtenerPorCorreo(correo.trim())

    suspend fun registrar(usuario: UsuarioEntity) {
        usuarioDao.insertar(usuario)
    }
}
