package cl.ProyectoMovil.CasaJojo.model

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class ItemCarritoTest : StringSpec({

    fun item(cantidad: Int = 1, acompanamiento: String = "Arroz") = ItemCarrito(
        platoId = 12, nombre = "Pollo asado", imagen = null, precioUnitario = 4600,
        acompanamiento = acompanamiento, cantidad = cantidad
    )

    "la cantidad por defecto es 1 y el tipo por defecto es FIJO" {
        val sinCantidad = ItemCarrito(1, "Lentejas", null, 3500, "Puré")

        sinCantidad.cantidad shouldBe 1
        sinCantidad.tipo shouldBe TipoProducto.FIJO
    }

    "el subtotal es precio unitario por cantidad" {
        item(cantidad = 3).subtotal shouldBe 13800
    }

    "la clave une el id del plato con el acompañamiento" {
        item().clave shouldBe "12|Arroz"
    }

    "el mismo plato con otro acompañamiento tiene otra clave" {
        (item(acompanamiento = "Puré").clave == item(acompanamiento = "Arroz").clave) shouldBe false
    }
})
