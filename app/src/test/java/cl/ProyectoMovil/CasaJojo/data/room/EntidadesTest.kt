package cl.ProyectoMovil.CasaJojo.data.room

import cl.ProyectoMovil.CasaJojo.model.TipoProducto
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

class EntidadesTest : StringSpec({

    // ---------- PlatoEntity ----------

    "PlatoEntity usa valores por defecto razonables" {
        val plato = PlatoEntity(nombre = "Lentejas", descripcion = "Con arroz", precio = 3500)

        plato.id shouldBe 0L
        plato.imagen shouldBe null
        plato.tipo shouldBe TipoProducto.FIJO
        plato.etiqueta shouldBe null
        plato.esDelDia shouldBe false
        plato.estaDisponible shouldBe true
    }

    "PlatoEntity.copy cambia solo lo indicado" {
        val plato = PlatoEntity(id = 4, nombre = "Lentejas", descripcion = "Con arroz", precio = 3500)

        val sinStock = plato.copy(estaDisponible = false)

        sinStock.estaDisponible shouldBe false
        sinStock.copy(estaDisponible = true) shouldBe plato
    }

    // ---------- AgregadoEntity ----------

    "AgregadoEntity parte disponible y con id 0" {
        val agregado = AgregadoEntity(nombre = "Puré")

        agregado.id shouldBe 0L
        agregado.estaDisponible shouldBe true
    }

    // ---------- UsuarioEntity ----------

    "UsuarioEntity compara por contenido y permite limpiar la contraseña con copy" {
        val usuario = UsuarioEntity("ana@correo.cl", "Ana", "912345678", "clave123")

        usuario shouldBe UsuarioEntity("ana@correo.cl", "Ana", "912345678", "clave123")
        usuario.copy(contraseña = "").contraseña shouldBe ""
    }

    // ---------- PedidoEntity ----------

    fun pedidoCon(tipos: String) = PedidoEntity(
        id = 1, nombreCliente = "Ana", descripcionItems = "1× Pollo", total = 5000,
        horaRetiro = "13:00", estado = "Pendiente", tiposProducto = tipos
    )

    "PedidoEntity sin tiposProducto tiene lista de tipos vacía" {
        val pedido = PedidoEntity(
            nombreCliente = "Ana", descripcionItems = "1× Pollo", total = 5000,
            horaRetiro = "13:00", estado = "Pendiente"
        )

        pedido.id shouldBe 0L
        pedido.tiposProducto shouldBe ""
        pedido.tipos.shouldBeEmpty()
    }

    "PedidoEntity.tipos separa los tipos por coma" {
        pedidoCon("DEL_DIA,FIJO").tipos shouldBe listOf(TipoProducto.DEL_DIA, TipoProducto.FIJO)
    }

    "PedidoEntity.tipos ignora los espacios alrededor de cada tipo" {
        pedidoCon("DEL_DIA , VEGETARIANO").tipos shouldBe
            listOf(TipoProducto.DEL_DIA, TipoProducto.VEGETARIANO)
    }

    "PedidoEntity.tipos descarta los nombres que no son un tipo válido" {
        pedidoCon("MARCIANO,FIJO,").tipos shouldBe listOf(TipoProducto.FIJO)
    }

    "PedidoEntity.tipos conserva los repetidos tal como vienen" {
        pedidoCon("FIJO,FIJO").tipos shouldBe listOf(TipoProducto.FIJO, TipoProducto.FIJO)
    }
})
