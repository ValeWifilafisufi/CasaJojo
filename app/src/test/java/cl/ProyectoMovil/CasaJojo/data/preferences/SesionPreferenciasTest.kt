package cl.ProyectoMovil.CasaJojo.data.preferences

import cl.ProyectoMovil.CasaJojo.crearAplicacionFalsa
import cl.ProyectoMovil.CasaJojo.crearPreferenciasEnMemoria
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class SesionPreferenciasTest : StringSpec({

    fun crear() = SesionPreferencias(crearAplicacionFalsa())

    "sin sesión guardada no hay nombre y no es administrador" {
        val sesion = crear()

        sesion.nombreUsuario() shouldBe null
        sesion.esAdmin() shouldBe false
    }

    "guardar deja el nombre y el rol disponibles" {
        val sesion = crear()

        sesion.guardar("Ana", esAdmin = false)

        sesion.nombreUsuario() shouldBe "Ana"
        sesion.esAdmin() shouldBe false
    }

    "guardar como administrador queda marcado como administrador" {
        val sesion = crear()

        sesion.guardar("Jefa", esAdmin = true)

        sesion.nombreUsuario() shouldBe "Jefa"
        sesion.esAdmin() shouldBe true
    }

    "guardar de nuevo reemplaza la sesión anterior" {
        val sesion = crear()
        sesion.guardar("Ana", esAdmin = true)

        sesion.guardar("Luis", esAdmin = false)

        sesion.nombreUsuario() shouldBe "Luis"
        sesion.esAdmin() shouldBe false
    }

    "borrar elimina el nombre y el rol" {
        val sesion = crear()
        sesion.guardar("Ana", esAdmin = true)

        sesion.borrar()

        sesion.nombreUsuario() shouldBe null
        sesion.esAdmin() shouldBe false
    }

    "la sesión sobrevive al reabrir (otra instancia sobre el mismo archivo)" {
        val preferencias = crearPreferenciasEnMemoria()
        SesionPreferencias(crearAplicacionFalsa(preferencias)).guardar("Ana", esAdmin = true)

        val reabierta = SesionPreferencias(crearAplicacionFalsa(preferencias))

        reabierta.nombreUsuario() shouldBe "Ana"
        reabierta.esAdmin() shouldBe true
    }
})
