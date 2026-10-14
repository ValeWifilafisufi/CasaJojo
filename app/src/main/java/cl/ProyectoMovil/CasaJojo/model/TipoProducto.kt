package cl.ProyectoMovil.CasaJojo.model

// Los tres tipos de plato de "Arma tu menú":
// FIJO        -> siempre está en la carta (Cerdo mongoliano, Filete de pollo, Pollo asado...)
// DEL_DIA     -> el plato que cambia cada día (Guatitas, Lentejas, Merluza...). Hay varios
//                registrados, pero el admin deja disponible solo UNO por día.
// VEGETARIANO -> la opción vegetariana del día. Hay 2 registradas y el admin deja
//                disponible solo uno.
// Room guarda el enum como texto ("FIJO", "DEL_DIA" y "VEGETARIANO")
enum class TipoProducto { FIJO, DEL_DIA, VEGETARIANO }