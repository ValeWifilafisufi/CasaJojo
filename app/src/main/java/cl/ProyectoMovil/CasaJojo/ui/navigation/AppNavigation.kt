package cl.ProyectoMovil.CasaJojo.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.ProyectoMovil.CasaJojo.ui.components.Encabezado
import cl.ProyectoMovil.CasaJojo.ui.views.AdminScreen
import cl.ProyectoMovil.CasaJojo.ui.views.CarritoScreen
import cl.ProyectoMovil.CasaJojo.ui.views.MenuScreen
import cl.ProyectoMovil.CasaJojo.utils.fechaDeHoy
import cl.ProyectoMovil.CasaJojo.viewmodel.AdminViewModel
import cl.ProyectoMovil.CasaJojo.viewmodel.CarritoViewModel
import androidx.compose.foundation.layout.Column
import androidx.navigation.compose.currentBackStackEntryAsState
import cl.ProyectoMovil.CasaJojo.ui.components.AvisoPedido

private const val RUTA_MENU = "menu"
private const val RUTA_CARRITO = "carrito"
private const val RUTA_ADMIN = "admin"

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val carritoViewModel: CarritoViewModel = viewModel()
    val carritoEstado by carritoViewModel.estado.collectAsStateWithLifecycle()
    val rutaActual = navController.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        topBar = {
            Column {
                Encabezado(
                    fecha = fechaDeHoy(),
                    cantidadCarrito = carritoEstado.cantidadTotal,
                    onAbrirCarrito = { navController.navigate(RUTA_CARRITO) },
                    onAbrirPerfil = { navController.navigate(RUTA_ADMIN) }
                )
                if (rutaActual != RUTA_ADMIN) AvisoPedido()
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = RUTA_MENU,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(RUTA_MENU) {
                MenuScreen(
                    carritoViewModel = carritoViewModel
                )
            }
            composable(RUTA_CARRITO) {
                CarritoScreen(
                    carritoViewModel = carritoViewModel,
                    onVolver = { navController.popBackStack() }
                )
            }
            composable(RUTA_ADMIN) {
                val context = LocalContext.current
                val adminViewModel: AdminViewModel = viewModel(factory = AdminViewModel.Factory(context))
                AdminScreen(viewModel = adminViewModel)
            }
        }
    }
}