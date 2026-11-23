package cl.ProyectoMovil.CasaJojo.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.ProyectoMovil.CasaJojo.R
import cl.ProyectoMovil.CasaJojo.ui.components.FoodCard
import cl.ProyectoMovil.CasaJojo.utils.ENSALADA_INCLUIDA
import cl.ProyectoMovil.CasaJojo.viewmodel.CarritoViewModel
import cl.ProyectoMovil.CasaJojo.viewmodel.MenuViewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import kotlinx.coroutines.launch

@Composable
fun AnimacionNoEncontrado() {
    val composicion by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.animacion_no_encontrado))
    val progreso by animateLottieCompositionAsState(
        composition = composicion,
        iterations = LottieConstants.IterateForever
    )

    LottieAnimation(
        composition = composicion,
        progress = { progreso },
        modifier = Modifier
            .size(180.dp)
            .padding(bottom = 8.dp)
    )
}

@Composable
fun MenuScreen(
    carritoViewModel: CarritoViewModel,
    viewModel: MenuViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val platosDelDia = estado.platos.filter { it.esDelDia && it.estaDisponible }
    val almuerzosFijos = estado.platos.filter { !it.esDelDia && it.estaDisponible }
    val feriado by viewModel.feriadoDeHoy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Usamos Box en lugar de Scaffold para no duplicar paddings
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // BANNER DE FERIADO
            feriado?.let { nombreFeriado ->
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "¡Atención! Hoy es Feriado",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Motivo: $nombreFeriado. Nuestro local podría tener horarios especiales hoy.",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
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

            // ESTADO DE BÚSQUEDA SIN RESULTADOS
            if (platosDelDia.isEmpty() && almuerzosFijos.isEmpty() && estado.busqueda.isNotBlank()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AnimacionNoEncontrado()
                        Text(
                            text = "No encontramos platos con ese nombre.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // MENÚ DEL DÍA
            if (platosDelDia.isNotEmpty()) {
                item {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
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

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}