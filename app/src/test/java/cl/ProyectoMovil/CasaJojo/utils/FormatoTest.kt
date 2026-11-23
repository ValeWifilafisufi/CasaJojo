package cl.ProyectoMovil.CasaJojo.utils

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.util.Calendar
import java.util.GregorianCalendar

// OJO: los tests de estaAbierto y fechaDeHoy usan los parámetros nuevos
// (ver el diff de Formato.kt): estaAbierto(ahora) y fechaDeHoy(hoy).
class FormatoTest : StringSpec({

    // ---------- formatearPrecio ----------

    "formatearPrecio usa punto como separador de miles" {
        formatearPrecio(4600) shouldBe "$4.600"
        formatearPrecio(1250000) shouldBe "$1.250.000"
    }

    "formatearPrecio no agrega separador bajo 1000" {
        formatearPrecio(999) shouldBe "$999"
        formatearPrecio(50) shouldBe "$50"
    }

    "formatearPrecio en el límite de los miles" {
        formatearPrecio(1000) shouldBe "$1.000"
    }

    "formatearPrecio con cero" {
        formatearPrecio(0) shouldBe "$0"
    }

    // ---------- horasDeRetiro ----------

    "horasDeRetiro va de 12:00 a 16:00 en tramos de 15 minutos" {
        val horas = horasDeRetiro()

        horas.size shouldBe 17
        horas.first() shouldBe "12:00"
        horas.last() shouldBe "16:00"
    }

    "horasDeRetiro incluye los tramos intermedios en orden" {
        horasDeRetiro().take(5) shouldBe listOf("12:00", "12:15", "12:30", "12:45", "13:00")
    }

    "horasDeRetiro no tiene repetidas ni horas fuera del rango" {
        val horas = horasDeRetiro()

        horas.toSet().size shouldBe horas.size
        horas.none { it < "12:00" || it > "16:00" } shouldBe true
    }

    // ---------- fechaDeHoy ----------

    "fechaDeHoy escribe día, número y mes en español con la primera letra en mayúscula" {
        val jueves = GregorianCalendar(2026, Calendar.SEPTEMBER, 24).time

        fechaDeHoy(jueves) shouldBe "Jueves 24 de septiembre"
    }

    "fechaDeHoy con un día de un solo dígito no agrega cero" {
        val lunes = GregorianCalendar(2026, Calendar.NOVEMBER, 2).time

        fechaDeHoy(lunes) shouldBe "Lunes 2 de noviembre"
    }

    // ---------- estaAbierto ----------

    fun a(hora: Int, minuto: Int = 0): Calendar =
        GregorianCalendar(2026, Calendar.SEPTEMBER, 24, hora, minuto)

    "estaAbierto está cerrado antes de la apertura" {
        estaAbierto(a(HORA_APERTURA - 1, 59)) shouldBe false
        estaAbierto(a(0)) shouldBe false
    }

    "estaAbierto abre justo a la hora de apertura" {
        estaAbierto(a(HORA_APERTURA)) shouldBe true
    }

    "estaAbierto sigue abierto hasta un minuto antes del cierre" {
        estaAbierto(a(12)) shouldBe true
        estaAbierto(a(HORA_CIERRE - 1, 59)) shouldBe true
    }

    "estaAbierto cierra justo a la hora de cierre y después" {
        estaAbierto(a(HORA_CIERRE)) shouldBe false
        estaAbierto(a(23)) shouldBe false
    }
})
