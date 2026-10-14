package cl.ProyectoMovil.CasaJojo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// La app tiene un solo tema oscuro, así que no usamos color dinámico de
// Android 12+ ya que queremos que se vea con los colores de la marca/local
private val EsquemaOscuro = darkColorScheme(
    primary = Naranja,
    onPrimary = Color.Black,
    secondary = Naranja,
    onSecondary = Color.Black,
    background = Fondo,
    onBackground = Color.White,
    surface = Superficie,
    onSurface = Color.White,
    surfaceVariant = SuperficieVariante,
    onSurfaceVariant = TextoSecundario,
    error = RojoError,
    onError = Color.Black
)

@Composable
fun CasaJojoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaOscuro,
        typography = Typography,
        content = content
    )
}