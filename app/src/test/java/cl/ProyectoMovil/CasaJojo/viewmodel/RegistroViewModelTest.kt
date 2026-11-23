package cl.ProyectoMovil.CasaJojo.viewmodel

import android.app.Application
import cl.ProyectoMovil.CasaJojo.utils.MIN_PASSWORD
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class RegistroViewModelTest {

    private lateinit var viewModel: RegistroViewModel

    @Before
    fun setUp() {
        viewModel = RegistroViewModel(Application())
    }

    @Test
    fun estadoInicial() {
        val estado = viewModel.estado.value

        assertEquals("", estado.correo)
        assertEquals("", estado.nombre)
        assertEquals("", estado.telefono)
        assertEquals("", estado.contraseña)
        assertEquals("", estado.confirmacionContraseña)
        assertNull(estado.error)
        assertFalse(estado.exito)
    }

    @Test
    fun cambioTelefono() {
        viewModel.cambioTelefono("912abc345-678999")

        assertEquals("912345678", viewModel.estado.value.telefono)
    }

    @Test
    fun cambioDeCampo() {
        viewModel.registrar()
        assertEquals("El nombre no puede estar vacío.", viewModel.estado.value.error)

        viewModel.cambioNombre("Constanza")
        assertNull(viewModel.estado.value.error)
    }

    @Test
    fun registrarconNombre() {
        viewModel.cambioNombre("     ")
        viewModel.registrar()

        assertEquals("El nombre no puede estar vacío.", viewModel.estado.value.error)
        assertFalse(viewModel.estado.value.exito)
    }

    @Test
    fun registrarconCorreoInvalido() {
        viewModel.cambioNombre("Constanza")
        viewModel.cambioCorreo("correo-invalido.cl")
        viewModel.registrar()

        assertEquals("El formato del correo no es válido.", viewModel.estado.value.error)
        assertFalse(viewModel.estado.value.exito)
    }

    @Test
    fun registrarconTelefonoInvalido() {
        viewModel.cambioNombre("Constanza")
        viewModel.cambioCorreo("constanza@gmail.com")
        viewModel.cambioTelefono("812345678")
        viewModel.registrar()

        assertEquals(
            "El teléfono debe tener 9 dígitos y empezar con 9 (ej: 912345678).",
            viewModel.estado.value.error
        )
        assertFalse(viewModel.estado.value.exito)
    }

    @Test
    fun registrarconContraseñaCorta() {
        viewModel.cambioNombre("Constanza")
        viewModel.cambioCorreo("constanza@gmail.com")
        viewModel.cambioTelefono("912345678")
        viewModel.cambioContraseña("a".repeat(MIN_PASSWORD - 1))
        viewModel.registrar()

        assertEquals(
            "La contraseña debe tener al menos $MIN_PASSWORD caracteres.",
            viewModel.estado.value.error
        )
        assertFalse(viewModel.estado.value.exito)
    }

    @Test
    fun registrarconContraseñasDistintas() {
        val claveValida = "a".repeat(MIN_PASSWORD)
        viewModel.cambioNombre("Constanza")
        viewModel.cambioCorreo("constanza@gmail.com")
        viewModel.cambioTelefono("912345678")
        viewModel.cambioContraseña(claveValida)
        viewModel.cambioConfirmacion(claveValida + "1")
        viewModel.registrar()

        assertEquals("Las contraseñas no coinciden.", viewModel.estado.value.error)
        assertFalse(viewModel.estado.value.exito)
    }
}