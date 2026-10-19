package cl.ProyectoMovil.CasaJojo.utils

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// El selector de fotos del sistema entrega una URI temporal: deja de servir cuando se
// reinicia el teléfono. Por eso la foto elegida se COPIA a la carpeta privada de la app
// y se guarda la URI de esa copia ("file://..."), que no caduca. Devuelve null si falla.
suspend fun guardarFotoDePlato(context: Context, origen: Uri): String? =
    withContext(Dispatchers.IO) {
        try {
            val carpeta = File(context.filesDir, "platos").apply { mkdirs() }
            val destino = File(carpeta, "foto_${System.currentTimeMillis()}.jpg")
            val entrada = context.contentResolver.openInputStream(origen)
                ?: return@withContext null
            entrada.use { lectura ->
                destino.outputStream().use { escritura -> lectura.copyTo(escritura) }
            }
            Uri.fromFile(destino).toString()
        } catch (e: Exception) {
            null
        }
    }
