package cl.ProyectoMovil.CasaJojo.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.ProyectoMovil.CasaJojo.ui.components.CampoPassword
import cl.ProyectoMovil.CasaJojo.utils.esEmailValido
import cl.ProyectoMovil.CasaJojo.utils.esNombreValido
import cl.ProyectoMovil.CasaJojo.utils.esTelefonoValido
import cl.ProyectoMovil.CasaJojo.viewmodel.RegistroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    viewModel: RegistroViewModel,
    onRegistroExitoso: () -> Unit,
    onVolver: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(estado.exito) {
        if (estado.exito) {
            onRegistroExitoso()
        }
    }

    // Validaciones en tiempo real
    val correoInvalido = estado.correo.isNotEmpty() && !esEmailValido(estado.correo)
    val nombreInvalido = estado.nombre.isNotEmpty() && !esNombreValido(estado.nombre)
    val telefonoInvalido = estado.telefono.isNotEmpty() && !esTelefonoValido(estado.telefono)
    val confirmacionInvalida = estado.confirmacionContraseña.isNotEmpty() &&
            estado.contraseña != estado.confirmacionContraseña

    // imePadding: cuando se abre el teclado, el contenido se acomoda por encima de él.
    // verticalScroll: con 5 campos, si la pantalla es baja (o hay teclado) se puede deslizar
    // hasta el botón "Registrarse". Si hay espacio, el formulario queda centrado.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Crear Cuenta",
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

        OutlinedTextField(
            value = estado.nombre,
            onValueChange = viewModel::cambioNombre,
            label = { Text("Nombre") },
            singleLine = true,
            isError = nombreInvalido,
            supportingText = {
                if (nombreInvalido) Text("El nombre no puede estar vacío ni tener solo espacios")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        )

        OutlinedTextField(
            value = estado.telefono,
            onValueChange = viewModel::cambioTelefono,
            label = { Text("Teléfono") },
            singleLine = true,
            isError = telefonoInvalido,
            supportingText = {
                if (telefonoInvalido) {
                    Text("Debe empezar con 9 y tener 9 dígitos (${estado.telefono.length}/9)")
                } else {
                    Text(
                        if (estado.telefono.length == 9) "9/9 dígitos ✓"
                        else "${estado.telefono.length}/9 dígitos"
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )

        // Componente con animación rojo -> verde y contador de caracteres
        CampoPassword(
            value = estado.contraseña,
            onValueChange = viewModel::cambioContraseña,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )

        OutlinedTextField(
            value = estado.confirmacionContraseña,
            onValueChange = viewModel::cambioConfirmacion,
            label = { Text("Confirmar contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            isError = confirmacionInvalida,
            supportingText = {
                if (confirmacionInvalida) Text("Las contraseñas no coinciden")
            },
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
            onClick = viewModel::registrar,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp)
        ) {
            Text("Registrarse")
        }

        TextButton(
            onClick = onVolver,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("¿Ya tienes cuenta? Volver")
        }
    }
}