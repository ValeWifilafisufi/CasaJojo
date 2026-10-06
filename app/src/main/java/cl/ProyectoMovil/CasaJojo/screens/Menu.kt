package cl.ProyectoMovil.CasaJojo.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.ProyectoMovil.CasaJojo.component.FoodCard
import cl.ProyectoMovil.CasaJojo.model.Plato
import cl.ProyectoMovil.CasaJojo.R

@Composable
fun MenuScreen() {
    val scrollState = rememberScrollState()

    val listaPlatos = listOf(
        Plato(
            id = "1",
            nombre = "Cerdo Mongoliano",
            descripcion = "Cerdo salteado al wok con cebollín, sésamo y salsa de la casa.",
            precio = 4600,
            imagenResId = R.drawable.ic_launcher_background,
            acompanamientos = listOf("Arroz normal", "Fideos blancos", "Verduras salteadas"),
            estaDisponible = true
        ),
        Plato(
            id = "2",
            nombre = "Guatitas a la jardinera",
            descripcion = "Receta casera, cocinada lento con verduras frescas y ese sabor de siempre.",
            precio = 4800,
            imagenResId = R.drawable.ic_launcher_background,
            acompanamientos = listOf("Puré de papas", "Arroz normal"),
            estaDisponible = true
        ),
        Plato(
            id = "3",
            nombre = "Guiso de Lentejas",
            descripcion = "Lentejas caseras con verduras de la estación.",
            precio = 4500,
            imagenResId = R.drawable.ic_launcher_background,
            acompanamientos = listOf("Arroz integral", "Ensalada surtida"),
            estaDisponible = true,
            etiqueta = "Vegetariana"
        )
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Black
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Text(
                text = "Almuerzos",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 12.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                items(listaPlatos.filter { it.estaDisponible }) { plato ->
                    FoodCard(
                        plato = plato,
                        onAgregarConAcompanamiento = { acompanamientoElegido ->
                            // Aquí procesaremos la adición al carrito más adelante
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}