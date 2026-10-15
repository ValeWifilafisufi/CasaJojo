package cl.ProyectoMovil.CasaJojo.model

data class ItemCarrito(
    val platoId: Long,
    val nombre: String,
    val imagen: String?,
    val precioUnitario: Int,
    val acompanamiento: String,
    val cantidad: Int = 1
){
    val clave: String get() = "$platoId|$acompanamiento"
    val subtotal: Int get() = precioUnitario * cantidad
}