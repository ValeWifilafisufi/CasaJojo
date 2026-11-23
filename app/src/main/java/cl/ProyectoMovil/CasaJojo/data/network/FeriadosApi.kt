package cl.ProyectoMovil.CasaJojo.data.network

import retrofit2.http.GET

// Interfaz para definir los EndPoints de la API externa.
interface FeriadosApi {
    
    // Obtiene todos los feriados del año actual.
    @GET("holidays.json")
    suspend fun obtenerFeriados(): FeriadosResponse
}
