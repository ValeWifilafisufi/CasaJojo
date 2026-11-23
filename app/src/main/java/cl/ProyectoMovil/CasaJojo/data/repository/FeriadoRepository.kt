package cl.ProyectoMovil.CasaJojo.data.repository

import android.util.Log
import cl.ProyectoMovil.CasaJojo.data.network.FeriadosApi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

class FeriadoRepository {

    // Configuración para entorno de desarrollo: Cliente HTTP configurado para omitir la validación SSL
    // y prevenir bloqueos por certificados en el emulador.
    private val clienteInseguro: OkHttpClient by lazy {
        try {
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            })

            val sslContext = SSLContext.getInstance("SSL")
            sslContext.init(null, trustAllCerts, SecureRandom())
            val sslSocketFactory = sslContext.socketFactory

            OkHttpClient.Builder()
                .sslSocketFactory(sslSocketFactory, trustAllCerts[0] as X509TrustManager)
                .hostnameVerifier { _, _ -> true }
                .build()
        } catch (e: Exception) {
            throw RuntimeException(e)
        }
    }

    // Instancia de Retrofit.
    private val api: FeriadosApi = Retrofit.Builder()
        .baseUrl("https://api.boostr.cl/")
        .client(clienteInseguro)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(FeriadosApi::class.java)

    /**
     * Consulta a la API y verifica si el día actual es feriado.
     * Retorna el nombre del feriado, o null si es un día normal o si falla la red.
     */
    suspend fun obtenerFeriadoDeHoy(): String? {
        return try {
            // Se utiliza Locale.US para asegurar que el formato numérico del mes y día contenga el cero a la izquierda
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val fechaHoy = sdf.format(Date())

            val respuesta = api.obtenerFeriados()
            val feriadosList = respuesta.data
            
            val feriadoHoy = feriadosList.find { it.fecha == fechaHoy }
            
            feriadoHoy?.titulo
        } catch (e: Exception) {
            Log.e("FERIADOS_API", "Error de red al consultar feriados: ${e.message}", e)
            null
        }
    }
}
