package cl.ProyectoMovil.CasaJojo.data.room

import cl.ProyectoMovil.CasaJojo.model.TipoProducto

// Datos iniciales que se cargan cuando se crea la base de datos
// ("Arma tu menú"):se pueden modificar nombres y precios si se cambia algo
//
// Fotos: copia las imágenes a app/src/main/res/drawable con estos nombres
// (en minúsculas y sin espacios): guatitas, cerdo_mongoliano.
// En "imagen" va solo el nombre, sin extensión. Si el archivo no existe,
// la app muestra un recuadro gris en su lugar. Los platos sin foto llevan null.
private const val INCLUYE = "Incluye 1 agregado a elección y mix de ensaladas."

val productosIniciales = listOf(

    // Plato del día ($4.600)
    // Hay varios registrados, pero solo uno estará disponible (regla de negocio por día: Lunes/Martes/...)
    // El admin cambia cuál es el de hoy
    PlatoEntity(
        nombre = "Guatitas a la jardinera",
        descripcion = "Receta casera, cocinada lento con verduras frescas y ese sabor de siempre.",
        precio = 4600,
        imagen = "guatitas",
        tipo = TipoProducto.DEL_DIA,
        esDelDia = true,
        estaDisponible = true
    ),
    PlatoEntity(
        nombre = "Lentejas",
        descripcion = "Lentejas caseras con verduras de la estación. $INCLUYE",
        precio = 4600,
        imagen = "lentejas",
        tipo = TipoProducto.DEL_DIA,
        esDelDia = true,
        estaDisponible = false
    ),

    PlatoEntity(
        nombre = "Porotos",
        descripcion = INCLUYE,
        precio = 4600,
        imagen = "porotosconriendas",
        tipo = TipoProducto.DEL_DIA,
        esDelDia = true,
        estaDisponible = false
    ),
    PlatoEntity(
        nombre = "Merluza",
        descripcion = INCLUYE,
        precio = 4600,
        imagen = "merluza",
        tipo = TipoProducto.DEL_DIA,
        esDelDia = true,
        estaDisponible = true
    ),
    PlatoEntity(
        nombre = "Charquicán",
        descripcion = INCLUYE,
        precio = 4600,
        imagen = "charquican",
        tipo = TipoProducto.DEL_DIA,
        esDelDia = true,
        estaDisponible = false
    ),
    PlatoEntity(
        nombre = "Lasagna",
        descripcion = INCLUYE,
        precio = 4600,
        imagen = "lasagna",
        tipo = TipoProducto.DEL_DIA,
        esDelDia = true,
        estaDisponible = false
    ),

    // Opción vegetariana del día ($4.600)
    // Hay 2 registradas para elección del admin, solo uno disponible al cliente.
    PlatoEntity(
        nombre = "Tortilla de porotos verdes",
        descripcion = "Opción vegetariana. $INCLUYE",
        precio = 4600,
        imagen = "tortillaporotosverde",
        tipo = TipoProducto.VEGETARIANO,
        etiqueta = "Vegetariana",
        esDelDia = true,
        estaDisponible = true
    ),
    PlatoEntity(
        nombre = "Falafel",
        descripcion = "plato vegetariano muy popular hecho a base de garbanzos y sazonado con especias. $INCLUYE",
        precio = 4600,
        imagen = "falafel",
        tipo = TipoProducto.VEGETARIANO,
        etiqueta = "Vegetariana",
        esDelDia = true,
        estaDisponible = false
    ),

    // Platos fijos ($4.600)
    PlatoEntity(
        nombre = "Cerdo mongoliano",
        descripcion = "Cerdo salteado al wok con cebollín, sésamo y salsa de la casa.",
        precio = 4600,
        imagen = "cerdomongoliano",
        tipo = TipoProducto.FIJO,
        esDelDia = false,
    ),
    PlatoEntity(
        nombre = "Filete de pollo",
        descripcion = INCLUYE,
        precio = 4600,
        imagen = "filetedepollo",
        tipo = TipoProducto.FIJO,
        esDelDia = false,
    ),

    // Platos fijos ($4.800)
    PlatoEntity(
        nombre = "Pollo asado",
        descripcion = INCLUYE,
        precio = 4800,
        imagen = "polloasado",
        tipo = TipoProducto.FIJO,
        esDelDia = false,
    ),
    PlatoEntity(
        nombre = "Carne al jugo",
        descripcion = INCLUYE,
        precio = 4800,
        imagen = "carnealjugo",
        tipo = TipoProducto.FIJO,
        esDelDia = false,
    ),

)

// "Agregados de hoy": el cliente elige 1. El mix de ensaladas va siempre incluido por default
val agregadosIniciales = listOf(
    AgregadoEntity(nombre = "Puré natural"),
    AgregadoEntity(nombre = "Arroz normal"),
    AgregadoEntity(nombre = "Arroz integral"),
    AgregadoEntity(nombre = "Verduras salteadas"),
    AgregadoEntity(nombre = "Fideos blancos"),
    AgregadoEntity(nombre = "Fideos al pesto")
)