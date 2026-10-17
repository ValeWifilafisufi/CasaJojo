package cl.ProyectoMovil.CasaJojo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.ProyectoMovil.CasaJojo.ui.theme.Naranja
import cl.ProyectoMovil.CasaJojo.utils.HORA_APERTURA
import cl.ProyectoMovil.CasaJojo.utils.HORA_CIERRE
import cl.ProyectoMovil.CasaJojo.utils.HORA_LIMITE_PEDIDO
import java.util.Calendar
import kotlinx.coroutines.delay

enum class AvisoHorario { PEDIR_ANTES_DEL_LIMITE, COCINA_CERRADA }

fun avisoSegunHora(hora: Int): AvisoHorario? = when {
    hora < HORA_APERTURA || hora >= HORA_CIERRE -> AvisoHorario.COCINA_CERRADA
    hora < HORA_LIMITE_PEDIDO -> AvisoHorario.PEDIR_ANTES_DEL_LIMITE
    else -> null
}

private fun horaActual(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

private fun hhmm(hora: Int): String = String.format(java.util.Locale.ROOT, "%02d:00", hora)

@Composable
fun AvisoPedido(modifier: Modifier = Modifier) {
    var hora by remember { mutableIntStateOf(horaActual()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            hora = horaActual()
        }
    }

    var descartado by rememberSaveable { mutableStateOf<String?>(null) }

    val aviso = avisoSegunHora(hora)
    if (aviso != null && aviso.name != descartado) {
        val texto = when (aviso) {
            AvisoHorario.PEDIR_ANTES_DEL_LIMITE ->
                "Pide tu almuerzo antes de las ${hhmm(HORA_LIMITE_PEDIDO)} para que esté listo a la hora que elijas."
            AvisoHorario.COCINA_CERRADA ->
                "Cocina cerrada. Atendemos desde las ${hhmm(HORA_APERTURA)}."
        }

        Surface(
            color = Naranja.copy(alpha = 0.15f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Naranja),
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = Naranja,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = texto,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                )
                IconButton(onClick = { descartado = aviso.name }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar aviso",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}