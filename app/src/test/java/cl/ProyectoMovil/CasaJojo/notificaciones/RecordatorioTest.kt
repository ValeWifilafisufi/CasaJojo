package cl.ProyectoMovil.CasaJojo.notificaciones

import cl.ProyectoMovil.CasaJojo.utils.DIAS_RECORDATORIO
import cl.ProyectoMovil.CasaJojo.utils.HORA_RECORDATORIO
import cl.ProyectoMovil.CasaJojo.utils.MINUTO_RECORDATORIO
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class RecordatorioTest {

    /**
     * Crea un Calendar posicionado en un día de la semana específico,
     * exactamente a la hora configurada para el recordatorio.
     */
    private fun calendarEnDiaYHoraRecordatorio(diaSemana: Int): Calendar {
        return Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, diaSemana)
            set(Calendar.HOUR_OF_DAY, HORA_RECORDATORIO)
            set(Calendar.MINUTE, MINUTO_RECORDATORIO)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    @Test
    fun agendaParaElMismoDia() {
        val diaHabil = DIAS_RECORDATORIO.first()
        // Simulamos 10 minutos antes de la hora del recordatorio
        val ahora = calendarEnDiaYHoraRecordatorio(diaHabil).apply {
            add(Calendar.MINUTE, -10)
        }

        val resultado = Recordatorio.proximoDisparo(ahora)

        assertEquals(ahora.get(Calendar.YEAR), resultado.get(Calendar.YEAR))
        assertEquals(ahora.get(Calendar.DAY_OF_YEAR), resultado.get(Calendar.DAY_OF_YEAR))
        assertEquals(HORA_RECORDATORIO, resultado.get(Calendar.HOUR_OF_DAY))
        assertEquals(MINUTO_RECORDATORIO, resultado.get(Calendar.MINUTE))
        assertEquals(0, resultado.get(Calendar.SECOND))
        assertEquals(0, resultado.get(Calendar.MILLISECOND))
    }

    @Test
    fun aLaHoraExactaAgendaParaElDiaHabilSiguiente() {
        val ahora = calendarEnDiaYHoraRecordatorio(Calendar.MONDAY)

        val resultado = Recordatorio.proximoDisparo(ahora)

        assertEquals(Calendar.TUESDAY, resultado.get(Calendar.DAY_OF_WEEK))
        assertEquals(HORA_RECORDATORIO, resultado.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun despuesDeLaHoraAgendaParaElDiaSiguiente() {
        val ahora = calendarEnDiaYHoraRecordatorio(Calendar.WEDNESDAY).apply {
            add(Calendar.MINUTE, 10)
        }

        val resultado = Recordatorio.proximoDisparo(ahora)

        assertEquals(Calendar.THURSDAY, resultado.get(Calendar.DAY_OF_WEEK))
    }

    @Test
    fun elViernesDespuesDeLaHoraSaltaAlLunes() {
        val ahora = calendarEnDiaYHoraRecordatorio(Calendar.FRIDAY).apply {
            add(Calendar.MINUTE, 10)
        }

        val resultado = Recordatorio.proximoDisparo(ahora)

        assertEquals(Calendar.MONDAY, resultado.get(Calendar.DAY_OF_WEEK))
    }

    @Test
    fun elFinDeSemanaSaltaAlLunes() {
        for (dia in listOf(Calendar.SATURDAY, Calendar.SUNDAY)) {
            val ahora = calendarEnDiaYHoraRecordatorio(dia).apply {
                add(Calendar.MINUTE, -10)
            }

            val resultado = Recordatorio.proximoDisparo(ahora)

            assertEquals(Calendar.MONDAY, resultado.get(Calendar.DAY_OF_WEEK))
        }
    }
}
