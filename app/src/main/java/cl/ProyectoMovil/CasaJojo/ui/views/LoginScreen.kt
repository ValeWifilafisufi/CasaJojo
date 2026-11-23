package cl.ProyectoMovil.CasaJojo.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.ProyectoMovil.CasaJojo.R
import cl.ProyectoMovil.CasaJojo.ui.components.CampoPassword
import cl.ProyectoMovil.CasaJojo.utils.esEmailValido
import cl.ProyectoMovil.CasaJojo.viewmodel.LoginViewModel
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource

@Composable
fun AnimacionLogin() {
    val transition = rememberInfiniteTransition(label = "latido_logo")
    val escala by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "escala_animacion"
    )

    Image(
        painter = painterResource(id = R.drawable.casajojologo),
        contentDescription = "Logo Animado de Casa JoJo",
        modifier = Modifier
            .size(200.dp)
            .padding(bottom = 16.dp)
            .scale(escala)
    )
}

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginExitoso: (esAdmin: Boolean, nombre: String) -> Unit,
    onIrARegistro: () -> Unit,
    onVolverAlMenu: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(estado.exito) {
        if (estado.exito) {
            onLoginExitoso(estado.esAdmin, estado.nombreUsuario)
        }
    }

    val correoInvalido = estado.correo.isNotEmpty() && !esEmailValido(estado.correo)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        IconButton(
            onClick = onVolverAlMenu,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Volver al menú"
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            AnimacionLogin()

            Text(
                text = "Iniciar Sesión",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            OutlinedTextField(
                value = estado.correo,
                onValueChange = viewModel::cambioCorreo,
                label = { Text("Correo electrónico") },
                singleLine = true,
                isError = correoInvalido,
                supportingText = {
                    if (correoInvalido) Text("Formato de correo no válido")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            CampoPassword(
                value = estado.contraseña,
                onValueChange = viewModel::cambioContraseña,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )

            estado.error?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            Button(
                onClick = viewModel::iniciarSesion,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
            ) {
                Text("Ingresar")
            }

            TextButton(
                onClick = onIrARegistro,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("¿No tienes cuenta? Regístrate aquí")
            }
        }
    }
}