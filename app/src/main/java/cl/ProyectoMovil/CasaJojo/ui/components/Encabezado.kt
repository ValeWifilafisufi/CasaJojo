package cl.ProyectoMovil.CasaJojo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.ProyectoMovil.CasaJojo.utils.estaAbierto
import cl.ProyectoMovil.CasaJojo.utils.fechaDeHoy

@Composable
fun Encabezado(
    fecha: String = fechaDeHoy(),
    cantidadCarrito: Int,
    nombreUsuario: String? = null,
    esAdmin: Boolean = false,
    mostrarCarrito: Boolean = true,
    onAbrirCarrito: () -> Unit,
    onAbrirPerfil: () -> Unit = {},
    onCerrarSesion: () -> Unit = {},
    onIrAMenu: () -> Unit = {},
    onIrAAdmin: () -> Unit = {}
) {
    val abierto = estaAbierto()
    var menuExpandido by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .statusBarsPadding()
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // LADO IZQUIERDO: Nombre del local y Dirección (compacto)
        Column(modifier = Modifier.weight(1f)) {
            if (!nombreUsuario.isNullOrBlank()) {
                Text(
                    text = "¡Hola, $nombreUsuario!",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(
                    text = "Casa JoJo",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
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

            if (!nombreUsuario.isNullOrBlank()) {
                Box {
                    IconButton(onClick = { menuExpandido = true }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menú usuario",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpandido,
                        onDismissRequest = { menuExpandido = false }
                    ) {
                        if (esAdmin) {
                            DropdownMenuItem(
                                text = { Text("Ver menú") },
                                onClick = {
                                    menuExpandido = false
                                    onIrAMenu()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Panel Admin") },
                                onClick = {
                                    menuExpandido = false
                                    onIrAAdmin()
                                }
                            )
                        }

                        DropdownMenuItem(
                            text = { Text("Cerrar sesión") },
                            onClick = {
                                menuExpandido = false
                                onCerrarSesion()
                            }
                        )
                    }
                }
            } else {
                IconButton(onClick = onAbrirPerfil) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Perfil",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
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