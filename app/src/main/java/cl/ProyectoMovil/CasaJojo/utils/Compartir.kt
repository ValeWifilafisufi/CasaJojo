package cl.ProyectoMovil.CasaJojo.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast

fun mensajePedidoListo(nombreCliente: String, horaRetiro: String): String {
    val saludo = if (nombreCliente.isBlank()) "Hola" else "Hola, ${nombreCliente.trim()}"
    val retiro = if (horaRetiro.isBlank()) "" else " Hora de retiro: $horaRetiro hrs."
    return "$saludo. Tu pedido en Casa JoJo está listo para retiro.$retiro\n" +
            "Te esperamos en el local: $LINK_UBICACION_LOCAL"
}

fun compartirTexto(context: Context, texto: String, asunto: String = "", titulo: String = "Compartir") {
    val envio = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        if (asunto.isNotBlank()) putExtra(Intent.EXTRA_SUBJECT, asunto)
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    context.startActivity(Intent.createChooser(envio, titulo))
}

fun copiarAlPortapapeles(context: Context, texto: String) {
    val portapapeles = context.getSystemService(ClipboardManager::class.java)
    portapapeles.setPrimaryClip(ClipData.newPlainText("Aviso de pedido", texto))
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        Toast.makeText(context, "Mensaje copiado", Toast.LENGTH_SHORT).show()
    }
}
