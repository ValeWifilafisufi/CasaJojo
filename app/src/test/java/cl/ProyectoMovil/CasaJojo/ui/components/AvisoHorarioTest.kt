package cl.ProyectoMovil.CasaJojo.ui.components

import cl.ProyectoMovil.CasaJojo.utils.HORA_APERTURA
import cl.ProyectoMovil.CasaJojo.utils.HORA_CIERRE
import cl.ProyectoMovil.CasaJojo.utils.HORA_LIMITE_PEDIDO
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class AvisoHorarioTest : StringSpec({

    "de madrugada y antes de abrir la cocina está cerrada" {
        avisoSegunHora(0) shouldBe AvisoHorario.COCINA_CERRADA
        avisoSegunHora(HORA_APERTURA - 1) shouldBe AvisoHorario.COCINA_CERRADA
    }

    "desde la apertura y antes del límite se pide hacer el pedido a tiempo" {
        avisoSegunHora(HORA_APERTURA) shouldBe AvisoHorario.PEDIR_ANTES_DEL_LIMITE
        avisoSegunHora(HORA_LIMITE_PEDIDO - 1) shouldBe AvisoHorario.PEDIR_ANTES_DEL_LIMITE
    }

    "desde la hora límite hasta el cierre no se muestra aviso" {
        avisoSegunHora(HORA_LIMITE_PEDIDO) shouldBe null
        avisoSegunHora(HORA_CIERRE - 1) shouldBe null
    }

    "desde la hora de cierre la cocina está cerrada" {
        avisoSegunHora(HORA_CIERRE) shouldBe AvisoHorario.COCINA_CERRADA
        avisoSegunHora(23) shouldBe AvisoHorario.COCINA_CERRADA
    }
})
