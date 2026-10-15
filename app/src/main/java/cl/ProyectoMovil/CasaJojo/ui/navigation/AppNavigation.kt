package cl.ProyectoMovil.CasaJojo.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.ProyectoMovil.CasaJojo.ui.views.CarritoScreen
import cl.ProyectoMovil.CasaJojo.ui.views.MenuScreen
import cl.ProyectoMovil.CasaJojo.viewmodel.CarritoViewModel

private const val RUTA_MENU = "menu"
private const val RUTA_CARRITO = "carrito"

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    // Se crea aquí (nivel de la Activity) para que menú y carrito compartan el mismo carrito.
    val carritoViewModel: CarritoViewModel = viewModel()

    NavHost(navController = navController, startDestination = RUTA_MENU) {
        composable(RUTA_MENU) {
            MenuScreen(
                carritoViewModel = carritoViewModel,
                onAbrirCarrito = { navController.navigate(RUTA_CARRITO) }
            )
        }
        composable(RUTA_CARRITO) {
            CarritoScreen(
                carritoViewModel = carritoViewModel,
                onVolver = { navController.popBackStack() }
            )
        }
    }
}