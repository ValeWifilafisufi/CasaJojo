package cl.ProyectoMovil.CasaJojo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.ProyectoMovil.CasaJojo.utils.estaAbierto

@Composable
fun Encabezado(
    fecha: String,
    cantidadCarrito: Int,
    onAbrirCarrito: () -> Unit,
    onAbrirPerfil: () -> Unit = {}
) {
    val abierto = estaAbierto()

    Row(
        modifier = Modifier
            .statusBarsPadding()
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp), // Relleno vertical mínimo
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // LADO IZQUIERDO: Nombre del local y Dirección (compacto)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Casa JoJo",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "El Álamo 408, Viña del Mar",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // LADO DERECHO: Estado y Botones en la misma fila horizontal
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Chip de Abierto / Cerrado
            Surface(
                color = if (abierto) Color(0xFF2E7D32) else Color(0xFFC62828),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = if (abierto) "Abierto" else "Cerrado",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Botón Perfil
            IconButton(onClick = onAbrirPerfil) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Perfil",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }

            // Botón Carrito con Badge
            IconButton(onClick = onAbrirCarrito) {
                BadgedBox(
                    badge = {
                        if (cantidadCarrito > 0) {
                            Badge { Text("$cantidadCarrito") }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = "Abrir carrito",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}