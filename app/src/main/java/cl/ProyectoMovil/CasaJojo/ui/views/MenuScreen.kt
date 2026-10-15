package cl.ProyectoMovil.CasaJojo.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.ProyectoMovil.CasaJojo.ui.components.FoodCard
import cl.ProyectoMovil.CasaJojo.utils.ENSALADA_INCLUIDA
import cl.ProyectoMovil.CasaJojo.viewmodel.CarritoViewModel
import cl.ProyectoMovil.CasaJojo.viewmodel.MenuViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    carritoViewModel: CarritoViewModel,
    onAbrirCarrito: () -> Unit,
    viewModel: MenuViewModel = viewModel()
) {
    // collectAsStateWithLifecycle: la pantalla se redibuja cuando cambia el estado
    // y deja de escuchar la base de datos cuando la app pasa a segundo plano.
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val carrito by carritoViewModel.estado.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        // Bolsa del carrito fija en la esquina superior derecha, con la cantidad de raciones.
        topBar = {
            TopAppBar(
                title = {},
                actions = {
                    IconButton(onClick = onAbrirCarrito) {
                        BadgedBox(badge = {
                            if (carrito.cantidadTotal > 0) {
                                Badge { Text("${carrito.cantidadTotal}") }
                            }
                        }) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = "Abrir carrito")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Encabezado(fecha = estado.fecha) }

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

            if (estado.platos.isEmpty() && estado.busqueda.isNotBlank()) {
                item {
                    Text(
                        text = "No encontramos platos con ese nombre.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            items(estado.platos, key = { it.id }) { plato ->
                FoodCard(
                    plato = plato,
                    agregados = estado.agregados,
                    onAgregarConAcompanamiento = { acompanamiento ->
                        carritoViewModel.agregar(plato, acompanamiento)
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar("${plato.nombre} agregado al carrito")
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

@Composable
private fun Encabezado(fecha: String) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = "Arma tu menú",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = fecha,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Cada plato incluye 1 agregado a elección y ${ENSALADA_INCLUIDA.lowercase()}.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}