package cl.ProyectoMovil.CasaJojo.model

data class Plato(
    val id: String,
    val nombre: String,
    val descripcion: String,
    val precio: Int,
    val imagenResId: Int,
    val acompanamientos: List<String> = emptyList(),
    val estaDisponible: Boolean = true,
    val etiqueta: String? = null
)