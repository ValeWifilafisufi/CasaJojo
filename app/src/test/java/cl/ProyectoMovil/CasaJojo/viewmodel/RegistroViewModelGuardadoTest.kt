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
class RegistroViewModelGuardadoTest : StringSpec({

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

    fun crearViewModel() = RegistroViewModel(mockk<Application>(relaxed = true))

    fun llenar(
        vm: RegistroViewModel,
        nombre: String = "Camila Rojas",
        correo: String = "cliente@gmail.com",
        telefono: String = "912345678",
        clave: String = "clave1234",
        confirmacion: String = clave
    ) {
        vm.cambioNombre(nombre)
        vm.cambioCorreo(correo)
        vm.cambioTelefono(telefono)
        vm.cambioContraseña(clave)
        vm.cambioConfirmacion(confirmacion)
    }

    "registrar con datos válidos guarda al usuario y marca exito" {
        coEvery { anyConstructed<UsuarioRepository>().registrar(any()) } returns
            AuthResult.Success(UsuarioEntity("cliente@gmail.com", "Camila Rojas", "912345678", ""))
        val vm = crearViewModel()
        llenar(vm, nombre = "  Camila Rojas  ", correo = "  cliente@gmail.com  ")

        vm.registrar()

        vm.estado.value.exito shouldBe true
        vm.estado.value.error shouldBe null
        coVerify(exactly = 1) {
            anyConstructed<UsuarioRepository>().registrar(
                UsuarioEntity("cliente@gmail.com", "Camila Rojas", "912345678", "clave1234")
            )
        }
    }

    "registrar muestra el error del repositorio cuando el correo ya existe" {
        coEvery { anyConstructed<UsuarioRepository>().registrar(any()) } returns
            AuthResult.Error("El correo ya está registrado.")
        val vm = crearViewModel()
        llenar(vm)

        vm.registrar()

        vm.estado.value.error shouldBe "El correo ya está registrado."
        vm.estado.value.exito shouldBe false
    }

    "registrar con el nombre vacío no llama al repositorio" {
        val vm = crearViewModel()
        llenar(vm, nombre = "   ")

        vm.registrar()

        vm.estado.value.exito shouldBe false
        coVerify(exactly = 0) { anyConstructed<UsuarioRepository>().registrar(any()) }
    }

    "registrar con contraseñas distintas no llama al repositorio" {
        val vm = crearViewModel()
        llenar(vm, clave = "clave1234", confirmacion = "clave9999")

        vm.registrar()

        vm.estado.value.error shouldBe "Las contraseñas no coinciden."
        coVerify(exactly = 0) { anyConstructed<UsuarioRepository>().registrar(any()) }
    }
})
