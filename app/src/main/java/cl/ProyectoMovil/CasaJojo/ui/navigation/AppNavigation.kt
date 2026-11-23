package cl.ProyectoMovil.CasaJojo.ui.navigation

import androidx.compose.foundation.layout.Column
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
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import cl.ProyectoMovil.CasaJojo.ui.components.AvisoPedido
import cl.ProyectoMovil.CasaJojo.ui.components.Encabezado
import cl.ProyectoMovil.CasaJojo.ui.views.AdminScreen
import cl.ProyectoMovil.CasaJojo.ui.views.CarritoScreen
import cl.ProyectoMovil.CasaJojo.ui.views.LoginScreen
import cl.ProyectoMovil.CasaJojo.ui.views.MenuScreen
import cl.ProyectoMovil.CasaJojo.ui.views.RegistroScreen
import cl.ProyectoMovil.CasaJojo.utils.fechaDeHoy
import cl.ProyectoMovil.CasaJojo.viewmodel.AdminViewModel
import cl.ProyectoMovil.CasaJojo.viewmodel.AuthViewModel
import cl.ProyectoMovil.CasaJojo.viewmodel.CarritoViewModel
import cl.ProyectoMovil.CasaJojo.viewmodel.LoginViewModel
import cl.ProyectoMovil.CasaJojo.viewmodel.MenuViewModel
import cl.ProyectoMovil.CasaJojo.viewmodel.RegistroViewModel

private const val RUTA_MENU = "menu"
private const val RUTA_CARRITO = "carrito"
private const val RUTA_ADMIN = "admin"
private const val RUTA_REGISTRO = "registro"
private const val RUTA_LOGIN = "login"

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val menuViewModel: MenuViewModel = viewModel()
    val carritoViewModel: CarritoViewModel = viewModel()
    val authViewModel: AuthViewModel = viewModel()

    val menuEstado by menuViewModel.estado.collectAsStateWithLifecycle()
    val carritoEstado by carritoViewModel.estado.collectAsStateWithLifecycle()
    val sesionEstado by authViewModel.sesion.collectAsStateWithLifecycle()
    val rutaActual = navController.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        topBar = {
            Column {
                Encabezado(
                    fecha = fechaDeHoy(),
                    cantidadCarrito = carritoEstado.cantidadTotal,
                    nombreUsuario = sesionEstado.nombreUsuario,
                    esAdmin = sesionEstado.esAdmin,
                    mostrarCarrito = (rutaActual != RUTA_ADMIN),
                    tiendaAbierta = menuEstado.estaAbierto,
                    onAbrirCarrito = { navController.navigate(RUTA_CARRITO) },
                    onAbrirPerfil = { navController.navigate(RUTA_LOGIN) },
                    onCerrarSesion = {
                        authViewModel.cerrarSesion()
                        navController.navigate(RUTA_MENU) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onIrAMenu = { navController.navigate(RUTA_MENU) },
                    onIrAAdmin = { navController.navigate(RUTA_ADMIN) }
                )
                if (rutaActual != RUTA_ADMIN && rutaActual != RUTA_LOGIN && rutaActual != RUTA_REGISTRO) {
                    AvisoPedido()
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = RUTA_MENU,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(RUTA_MENU) {
                MenuScreen(carritoViewModel = carritoViewModel, viewModel = menuViewModel)
            }

            composable(RUTA_CARRITO) {
                CarritoScreen(
                    carritoViewModel = carritoViewModel,
                    nombreCliente = sesionEstado.nombreUsuario ?: "Cliente",
                    onVolver = { navController.popBackStack() }
                )
            }

            composable(RUTA_ADMIN) {
                val context = LocalContext.current
                val adminViewModel: AdminViewModel = viewModel(factory = AdminViewModel.Factory(context))
                AdminScreen(viewModel = adminViewModel)
            }

            composable(RUTA_LOGIN) {
                val loginViewModel: LoginViewModel = viewModel()
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginExitoso = { esAdmin, nombre ->
                        authViewModel.iniciarSesion(nombre, esAdmin)
                        if (esAdmin) {
                            navController.navigate(RUTA_ADMIN) {
                                popUpTo(RUTA_LOGIN) { inclusive = true }
                            }
                        } else {
                            navController.navigate(RUTA_MENU) {
                                popUpTo(RUTA_LOGIN) { inclusive = true }
                            }
                        }
                    },
                    onIrARegistro = { navController.navigate(RUTA_REGISTRO) },
                    onVolverAlMenu = { navController.popBackStack() }
                )
            }

            composable(RUTA_REGISTRO) {
                val registroViewModel: RegistroViewModel = viewModel()
                RegistroScreen(
                    viewModel = registroViewModel,
                    onRegistroExitoso = { navController.popBackStack() },
                    onVolver = { navController.popBackStack() }
                )
            }
        }
    }
}