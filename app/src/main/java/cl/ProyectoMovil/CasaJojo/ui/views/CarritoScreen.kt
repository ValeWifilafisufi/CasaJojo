package cl.ProyectoMovil.CasaJojo.ui.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.ProyectoMovil.CasaJojo.R
import cl.ProyectoMovil.CasaJojo.model.ItemCarrito
import cl.ProyectoMovil.CasaJojo.ui.components.ImagenProducto
import cl.ProyectoMovil.CasaJojo.utils.MINUTOS_PREPARACION
import cl.ProyectoMovil.CasaJojo.utils.formatearPrecio
import cl.ProyectoMovil.CasaJojo.utils.horasDeRetiro
import cl.ProyectoMovil.CasaJojo.viewmodel.CarritoViewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

private val Naranja = Color(0xFFFFA726)
private val FondoTarjeta = Color(0xFF1C1C1E)
private val FondoChip = Color(0xFF2C2C2E)

@Composable
fun AnimacionCarritoVacio() {
    val composicion by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.animacion_carrito_vacio))
    val progreso by animateLottieCompositionAsState(
        composition = composicion,
        iterations = LottieConstants.IterateForever
    )

    LottieAnimation(
        composition = composicion,
        progress = { progreso },
        modifier = Modifier
            .size(200.dp)
            .padding(bottom = 8.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarritoScreen(
    carritoViewModel: CarritoViewModel,
    nombreCliente: String = "Cliente",
    onVolver: () -> Unit
) {
    val estado by carritoViewModel.estado.collectAsStateWithLifecycle()
    var mostrarSelectorHora by rememberSaveable { mutableStateOf(false) }

    if (mostrarSelectorHora) {
        SelectorHoraDialog(
            onDismiss = { mostrarSelectorHora = false },
            onConfirmar = { hora ->
                mostrarSelectorHora = false
                carritoViewModel.confirmarPedido(
                    hora = hora,
                    nombreCliente = nombreCliente
                )
            }
        )
    }

    estado.confirmacion?.let { pedido ->
        AlertDialog(
            onDismissRequest = {},
            containerColor = FondoTarjeta,
            title = { Text("¡Pedido confirmado!", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Tu pedido (${pedido.raciones} " +
                            (if (pedido.raciones == 1) "ración" else "raciones") +
                            ", ${formatearPrecio(pedido.total)}) estará listo para retirar a las " +
                            "${pedido.hora} horas. Pagas en el local al retirarlo.",
                    color = Color.LightGray
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    carritoViewModel.cerrarConfirmacion()
                    onVolver()
                }) { Text("Entendido", color = Naranja, fontWeight = FontWeight.Bold) }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Mi pedido", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            if (estado.items.isNotEmpty()) {
                BarraTotal(
                    total = estado.total,
                    onConfirmar = { mostrarSelectorHora = true }
                )
            }
        }
    ) { innerPadding ->
        if (estado.items.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    // Aquí se carga la animación del carrito vacío
                    AnimacionCarritoVacio()

                    Text(
                        text = "Tu carrito está vacío",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onVolver,
                        colors = ButtonDefaults.buttonColors(containerColor = Naranja, contentColor = Color.Black),
                        shape = RoundedCornerShape(50.dp)
                    ) { Text("Ver el menú", fontWeight = FontWeight.Bold) }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(estado.items, key = { it.clave }) { item ->
                    ItemCarritoCard(
                        item = item,
                        onAumentar = { carritoViewModel.aumentar(item.clave) },
                        onDisminuir = { carritoViewModel.disminuir(item.clave) },
                        onEliminar = { carritoViewModel.eliminar(item.clave) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ItemCarritoCard(
    item: ItemCarrito,
    onAumentar: () -> Unit,
    onDisminuir: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = FondoTarjeta),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ImagenProducto(
                imagen = item.imagen,
                contentDescription = "Imagen de ${item.nombre}",
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = item.nombre,
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "con ${item.acompanamiento}",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = formatearPrecio(item.subtotal),
                    color = Naranja,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BotonCantidad(Icons.Default.Remove, "Quitar una ración", item.cantidad > 1, onDisminuir)
                    Text(
                        text = "${item.cantidad}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                    BotonCantidad(Icons.Default.Add, "Agregar una ración", true, onAumentar)
                }
            }

            IconButton(onClick = onEliminar) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar ${item.nombre} del carrito",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun BotonCantidad(
    icono: ImageVector,
    descripcion: String,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = habilitado,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = FondoChip,
            contentColor = Color.White,
            disabledContainerColor = FondoChip,
            disabledContentColor = Color.DarkGray
        ),
        modifier = Modifier.size(32.dp)
    ) {
        Icon(icono, contentDescription = descripcion, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun BarraTotal(total: Int, onConfirmar: () -> Unit) {
    Surface(color = FondoTarjeta, shadowElevation = 12.dp) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = formatearPrecio(total),
                    color = Naranja,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onConfirmar,
                colors = ButtonDefaults.buttonColors(containerColor = Naranja, contentColor = Color.Black),
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Confirmar pedido", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectorHoraDialog(
    onDismiss: () -> Unit,
    onConfirmar: (String) -> Unit
) {
    var horaElegida by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FondoTarjeta,
        title = { Text("Hora de retiro", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    text = "Retiros de 12:00 a 16:00 horas. Recuerda que la comida demora " +
                            "alrededor de $MINUTOS_PREPARACION minutos desde que confirmas el pedido.",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(16.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    horasDeRetiro().forEach { hora ->
                        val seleccionada = hora == horaElegida
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = FondoChip,
                            border = if (seleccionada) BorderStroke(1.5.dp, Naranja) else null,
                            modifier = Modifier.clickable { horaElegida = hora }
                        ) {
                            Text(
                                text = hora,
                                color = if (seleccionada) Naranja else Color.LightGray,
                                fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { horaElegida?.let(onConfirmar) },
                enabled = horaElegida != null
            ) { Text("Confirmar hora", color = if (horaElegida != null) Naranja else Color.DarkGray, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = Color.LightGray) }
        }
    )
}