package cl.ProyectoMovil.CasaJojo.data.repository

import cl.ProyectoMovil.CasaJojo.data.room.AgregadoDao
import cl.ProyectoMovil.CasaJojo.data.room.AgregadoEntity
import cl.ProyectoMovil.CasaJojo.data.room.PlatoDao
import cl.ProyectoMovil.CasaJojo.data.room.PlatoEntity
import kotlinx.coroutines.flow.Flow

// El repositorio es el único que habla con los DAO. Los ViewModel le piden
// datos a él y estos no saben si vienen de Room, de un archivo o de X lugar
class MenuRepository(
    platoDao: PlatoDao,
    agregadoDao: AgregadoDao
) {
    // Los platos que hoy se ofrecen (el del día, el vegetariano y los fijos).
    val platosDisponibles: Flow<List<PlatoEntity>> = platoDao.verDisponibles()

    // Los agregados de hoy entre los que el cliente elige 1.
    val agregadosDisponibles: Flow<List<AgregadoEntity>> = agregadoDao.verDisponibles()
}