package cl.ProyectoMovil.CasaJojo.viewmodel

import android.app.Application
import cl.ProyectoMovil.CasaJojo.data.repository.AuthResult
import cl.ProyectoMovil.CasaJojo.data.repository.UsuarioRepository
import cl.ProyectoMovil.CasaJojo.data.room.UsuarioEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest : StringSpec({

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkStatic(FirebaseAuth::class, FirebaseFirestore::class)
        every { FirebaseAuth.getInstance() } returns mockk(relaxed = true)
        every { FirebaseFirestore.getInstance() } returns mockk(relaxed = true)
        mockkConstructor(UsuarioRepository::class)
    }

    afterTest {
        unmockkAll()
        Dispatchers.resetMain()
    }

    fun crearViewModel() = LoginViewModel(mockk<Application>(relaxed = true))

    val cliente = UsuarioEntity("cliente@gmail.com", "Camila Rojas", "912345678", "")
    val administrador = UsuarioEntity("jefa@AdminCasaJojo.cl", "Doña Jo", "987654321", "")

    "el estado inicial está vacío y sin errores" {
        crearViewModel().estado.value shouldBe LoginUiState()
    }

    "cambioCorreo y cambioContraseña guardan lo que escribe el usuario" {
        val vm = crearViewModel()

        vm.cambioCorreo("cliente@gmail.com")
        vm.cambioContraseña("clave1234")

        vm.estado.value.correo shouldBe "cliente@gmail.com"
        vm.estado.value.contraseña shouldBe "clave1234"
    }

    "iniciarSesion con los campos vacíos pide correo y contraseña" {
        val vm = crearViewModel()

        vm.iniciarSesion()

        vm.estado.value.error shouldBe "Ingresa correo y contraseña"
        vm.estado.value.exito shouldBe false
        coVerify(exactly = 0) { anyConstructed<UsuarioRepository>().iniciarSesion(any(), any()) }
    }

    "iniciarSesion sin contraseña pide correo y contraseña" {
        val vm = crearViewModel()
        vm.cambioCorreo("cliente@gmail.com")

        vm.iniciarSesion()

        vm.estado.value.error shouldBe "Ingresa correo y contraseña"
    }

    "iniciarSesion con un correo mal escrito avisa del formato" {
        val vm = crearViewModel()
        vm.cambioCorreo("correo-malo")
        vm.cambioContraseña("clave1234")

        vm.iniciarSesion()

        vm.estado.value.error shouldBe "Formato de correo inválido."
        coVerify(exactly = 0) { anyConstructed<UsuarioRepository>().iniciarSesion(any(), any()) }
    }

    "iniciarSesion de un cliente deja exito y no marca administrador" {
        coEvery { anyConstructed<UsuarioRepository>().iniciarSesion("cliente@gmail.com", "clave1234") } returns
            AuthResult.Success(cliente)
        val vm = crearViewModel()
        vm.cambioCorreo("cliente@gmail.com")
        vm.cambioContraseña("clave1234")

        vm.iniciarSesion()

        vm.estado.value.exito shouldBe true
        vm.estado.value.esAdmin shouldBe false
        vm.estado.value.nombreUsuario shouldBe "Camila Rojas"
        vm.estado.value.error shouldBe null
    }

    "iniciarSesion con correo de administrador marca el rol de administrador" {
        coEvery { anyConstructed<UsuarioRepository>().iniciarSesion("jefa@AdminCasaJojo.cl", "clave1234") } returns
            AuthResult.Success(administrador)
        val vm = crearViewModel()
        vm.cambioCorreo("jefa@AdminCasaJojo.cl")
        vm.cambioContraseña("clave1234")

        vm.iniciarSesion()

        vm.estado.value.exito shouldBe true
        vm.estado.value.esAdmin shouldBe true
        vm.estado.value.nombreUsuario shouldBe "Doña Jo"
    }

    "iniciarSesion envía el correo sin espacios al repositorio" {
        coEvery { anyConstructed<UsuarioRepository>().iniciarSesion(any(), any()) } returns
            AuthResult.Success(cliente)
        val vm = crearViewModel()
        vm.cambioCorreo("  cliente@gmail.com  ")
        vm.cambioContraseña("clave1234")

        vm.iniciarSesion()

        coVerify(exactly = 1) { anyConstructed<UsuarioRepository>().iniciarSesion("cliente@gmail.com", "clave1234") }
    }

    "iniciarSesion muestra el mensaje de error del repositorio" {
        coEvery { anyConstructed<UsuarioRepository>().iniciarSesion(any(), any()) } returns
            AuthResult.Error("Contraseña incorrecta.")
        val vm = crearViewModel()
        vm.cambioCorreo("cliente@gmail.com")
        vm.cambioContraseña("clave1234")

        vm.iniciarSesion()

        vm.estado.value.error shouldBe "Contraseña incorrecta."
        vm.estado.value.exito shouldBe false
    }

    "escribir en un campo borra el error anterior" {
        val vm = crearViewModel()
        vm.iniciarSesion()
        vm.estado.value.error shouldBe "Ingresa correo y contraseña"

        vm.cambioCorreo("c")
        vm.estado.value.error shouldBe null

        vm.iniciarSesion()
        vm.cambioContraseña("x")
        vm.estado.value.error shouldBe null
    }

    "resetearEstado vuelve al estado inicial" {
        coEvery { anyConstructed<UsuarioRepository>().iniciarSesion(any(), any()) } returns
            AuthResult.Success(cliente)
        val vm = crearViewModel()
        vm.cambioCorreo("cliente@gmail.com")
        vm.cambioContraseña("clave1234")
        vm.iniciarSesion()

        vm.resetearEstado()

        vm.estado.value shouldBe LoginUiState()
    }
})
