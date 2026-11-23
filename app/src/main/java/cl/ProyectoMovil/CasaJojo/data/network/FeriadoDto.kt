package cl.ProyectoMovil.CasaJojo.data.network

import com.google.gson.annotations.SerializedName

// Data Transfer Object (DTO) para mapear la respuesta JSON de la API.

data class FeriadosResponse(
    @SerializedName("data") val data: List<FeriadoDto>
)

data class FeriadoDto(
    @SerializedName("date") val fecha: String, // Formato "YYYY-MM-DD"
    @SerializedName("title") val titulo: String,
    @SerializedName("type") val tipo: String,
    @SerializedName("inalienable") val irrenunciable: Boolean
)
