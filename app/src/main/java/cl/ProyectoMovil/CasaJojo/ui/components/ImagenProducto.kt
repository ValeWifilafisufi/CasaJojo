package cl.ProyectoMovil.CasaJojo.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import cl.ProyectoMovil.CasaJojo.ui.theme.SuperficieVariante
import coil3.compose.AsyncImage

// Foto de un plato "imagen" puede ser:
//   null-> sin foto
//  "guatitas" -> nombre de una foto incluida en la app (res/drawable/guatitas.webp)
//  "content://..." / "file://..." -> foto elegida por el admin desde la galería
// Si no hay foto, todavía está cargando o el archivo no existe, muestra un
// recuadro gris en vez de caerse (se supone)

@Composable
fun ImagenProducto(
    imagen: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Un nombre de drawable se convierte a su id en tiempo de ejecución, porque
    // el id numérico cambia entre compilaciones y no se puede guardar en la base.
    val modelo: Any? = remember(imagen) {
        when {
            imagen == null -> null
            "://" in imagen -> imagen
            else -> context.resources
                .getIdentifier(imagen, "drawable", context.packageName)
                .takeIf { it != 0 }
        }
    }

    val recuadroGris = ColorPainter(SuperficieVariante)
    AsyncImage(
        model = modelo,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        placeholder = recuadroGris,
        error = recuadroGris,
        fallback = recuadroGris,
        modifier = modifier
    )
}