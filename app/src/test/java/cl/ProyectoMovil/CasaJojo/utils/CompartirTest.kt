package cl.ProyectoMovil.CasaJojo.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.string.shouldStartWith
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify

class CompartirTest : StringSpec({

    afterTest { unmockkAll() }

    // ---------- mensajePedidoListo ----------

    "el mensaje incluye el nombre, la hora de retiro y el link del local" {
        mensajePedidoListo("Ana", "13:00") shouldBe
            "Hola, Ana. Tu pedido en Casa JoJo está listo para retiro. Hora de retiro: 13:00 hrs.\n" +
            "Te esperamos en el local: $LINK_UBICACION_LOCAL"
    }

    "sin hora de retiro el mensaje no menciona la hora" {
        val mensaje = mensajePedidoListo("Ana", "")

        mensaje shouldNotContain "Hora de retiro"
        mensaje shouldBe
            "Hola, Ana. Tu pedido en Casa JoJo está listo para retiro.\n" +
            "Te esperamos en el local: $LINK_UBICACION_LOCAL"
    }

    "sin nombre el saludo es solo Hola" {
        mensajePedidoListo("", "13:00") shouldStartWith "Hola. Tu pedido"
    }

    "un nombre en blanco se trata como si no hubiera nombre" {
        mensajePedidoListo("   ", "13:00") shouldStartWith "Hola. Tu pedido"
    }

    "el nombre se recorta de espacios sobrantes" {
        mensajePedidoListo("  Ana  ", "13:00") shouldStartWith "Hola, Ana. Tu pedido"
    }

    "una hora en blanco se trata como si no hubiera hora" {
        mensajePedidoListo("Ana", "  ") shouldNotContain "Hora de retiro"
    }

    "el mensaje siempre termina con el link de ubicación" {
        mensajePedidoListo("Ana", "13:00") shouldContain LINK_UBICACION_LOCAL
    }

    // ---------- compartirTexto ----------

    "compartirTexto abre el selector de aplicaciones del sistema" {
        mockkStatic(Intent::class)
        val selector = mockk<Intent>()
        every { Intent.createChooser(any(), any()) } returns selector
        val contexto = mockk<Context>(relaxed = true)

        compartirTexto(contexto, "Hola", asunto = "Pedido", titulo = "Compartir pedido")

        verify(exactly = 1) { contexto.startActivity(selector) }
    }

    // ---------- copiarAlPortapapeles ----------

    "copiarAlPortapapeles guarda el texto en el portapapeles" {
        mockkStatic(ClipData::class)
        mockkStatic(Toast::class)
        val clip = mockk<ClipData>()
        every { ClipData.newPlainText(any(), any()) } returns clip
        every { Toast.makeText(any(), any<CharSequence>(), any()) } returns mockk<Toast>(relaxed = true)
        val portapapeles = mockk<ClipboardManager>(relaxed = true)
        val contexto = mockk<Context>(relaxed = true)
        every { contexto.getSystemService(ClipboardManager::class.java) } returns portapapeles

        copiarAlPortapapeles(contexto, "Hola")

        verify(exactly = 1) { ClipData.newPlainText("Aviso de pedido", "Hola") }
        verify(exactly = 1) { portapapeles.setPrimaryClip(clip) }
    }
})
