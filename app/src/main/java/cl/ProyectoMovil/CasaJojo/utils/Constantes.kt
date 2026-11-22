package cl.ProyectoMovil.CasaJojo.utils

import java.util.Calendar

// Todo plato de "Arma tu menú" incluye 1 agregado a elección y una ensalada.
// Por ahora la ensalada es siempre la misma => mix de ensaladas por eso no se elige (quizás más adelante sí)
const val ENSALADA_INCLUIDA = "Mix de ensaladas"

// Retiro de pedidos: de 12:00 a 16:00 horas, en tramos de 15 minutos.
// Los valores están en minutos desde la medianoche (12:00 = 12 * 60 = 720).
const val RETIRO_DESDE_MIN = 12 * 60
const val RETIRO_HASTA_MIN = 16 * 60
const val RETIRO_INTERVALO_MIN = 15

// Tiempo aproximado que demora la cocina desde que se confirma el pedido.
const val MINUTOS_PREPARACION = 20

const val HORA_APERTURA = 9
const val HORA_CIERRE = 16

// Hora (0-23) hasta la cual se pide hacer el pedido para tenerlo listo a la hora de retiro.
// El aviso del banner se muestra antes de esta hora.
const val HORA_LIMITE_PEDIDO = 12

// Recordatorio del sistema (notificación): a qué hora y en qué días se envía.
// Debe ser ANTES de HORA_LIMITE_PEDIDO para que tenga sentido.
const val HORA_RECORDATORIO = 11
const val MINUTO_RECORDATORIO = 0
val DIAS_RECORDATORIO = listOf(
    Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY
)

const val LINK_UBICACION_LOCAL = "https://maps.app.goo.gl/uLXVesBkGk3CqfmVA"
