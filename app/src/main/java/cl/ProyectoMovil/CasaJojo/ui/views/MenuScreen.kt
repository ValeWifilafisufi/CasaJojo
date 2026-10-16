package cl.ProyectoMovil.CasaJojo.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.ProyectoMovil.CasaJojo.ui.components.FoodCard
import cl.ProyectoMovil.CasaJojo.utils.ENSALADA_INCLUIDA
import cl.ProyectoMovil.CasaJojo.utils.estaAbierto
import cl.ProyectoMovil.CasaJojo.viewmodel.CarritoViewModel
import cl.ProyectoMovil.CasaJojo.viewmodel.MenuViewModel
import kotlinx.coroutines.launch

@Composable
fun MenuScreen(
    carritoViewModel: CarritoViewModel,
    onAbrirCarrito: () -> Unit,
    viewModel: MenuViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val platosDelDia = estado.platos.filter { it.esDelDia && it.estaDisponible }
    val almuerzosFijos = estado.platos.filter { !it.esDelDia && it.estaDisponible }
    val carrito by carritoViewModel.estado.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ENCABEZADO CON CARRITO INTEGRADO
            item {
                Encabezado(
                    fecha = estado.fecha,
                    cantidadCarrito = carrito.cantidadTotal,
                    onAbrirCarrito = onAbrirCarrito
                )
            }

            // BUSCADOR
            item {
                OutlinedTextField(
                    value = estado.busqueda,
                    onValueChange = viewModel::onBusquedaChange,
                    placeholder = { Text("Buscar un plato...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                    singleLine = true,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                )
            }

            if (platosDelDia.isEmpty() && almuerzosFijos.isEmpty() && estado.busqueda.isNotBlank()) {
                item {
                    Text(
                        text = "No encontramos platos con ese nombre.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // MENÚ DEL DÍA
            if (platosDelDia.isNotEmpty()) {
                item {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Menú del día",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Incluye ensalada",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(platosDelDia, key = { "horizontal_${it.id}" }) { plato ->
                                FoodCard(
                                    plato = plato,
                                    agregados = estado.agregados,
                                    onAgregarConAcompanamiento = { acompanamiento ->
                                        carritoViewModel.agregar(plato, acompanamiento)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Agregado: ${plato.nombre}")
                                        }
                                    },
                                    modifier = Modifier.fillParentMaxWidth(0.78f)
                                )
                            }
                        }
                    }
                }
            }

            // ALMUERZOS FIJOS
            if (almuerzosFijos.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = "Arma tu menú",
                            color = MaterialTheme.colorScheme.onBackground,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Cada plato incluye 1 agregado a elección y ${ENSALADA_INCLUIDA.lowercase()}.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                items(almuerzosFijos, key = { "vertical_${it.id}" }) { plato ->
                    FoodCard(
                        plato = plato,
                        agregados = estado.agregados,
                        onAgregarConAcompanamiento = { acompanamiento ->
                            carritoViewModel.agregar(plato, acompanamiento)
                            scope.launch {
                                snackbarHostState.showSnackbar("Agregado: ${plato.nombre}")
                            }
                        },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun Encabezado(
    fecha: String,
    cantidadCarrito: Int,
    onAbrirCarrito: () -> Unit
) {
    val abierto = estaAbierto()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LADO IZQUIERDO: Nombre y Dirección
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Casa JoJo",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "El Álamo 408, Viña del Mar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            // LADO DERECHO: Estado de Atención y Botones (Perfil / Carrito)
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Surface(
                    color = if (abierto) Color(0xFF2E7D32) else Color(0xFFC62828),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (abierto) "Abierto • 09:00 a 16:00" else "Cerrado",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Botón Perfil / Login
                    IconButton(onClick = { /* TODO: Ir a Inicio de sesión / Perfil */ }) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Perfil",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    // Botón Carrito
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
    }
}