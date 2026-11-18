package cl.ProyectoMovil.CasaJojo.notificaciones

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

// Desde Android 13 hay que pedirle permiso al usuario para mostrar notificaciones.
// Al conceder el permiso o si ya estaba concedido, se ejecuta el callback opcional onPermisoConcedido.
@Composable
fun PedirPermisoNotificaciones(onPermisoConcedido: (() -> Unit)? = null) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        onPermisoConcedido?.invoke()
        return
    }

    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) {
            onPermisoConcedido?.invoke()
        }
    }

    LaunchedEffect(Unit) {
        val concedido = ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!concedido) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onPermisoConcedido?.invoke()
        }
    }
}
