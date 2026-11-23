package cl.ProyectoMovil.CasaJojo.viewmodel

import cl.ProyectoMovil.CasaJojo.crearAplicacionFalsa
import cl.ProyectoMovil.CasaJojo.data.preferences.SesionPreferencias
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class AuthViewModelTest : StringSpec({

    "sin sesión guardada parte sin usuario y sin rol de administrador" {
        val vm = AuthViewModel(crearAplicacionFalsa())
        vm.sesion.value shouldBe SesionUiState()
    }

    "recupera la sesión que había en el dispositivo" {
        val aplicacion = crearAplicacionFalsa()
        SesionPreferencias(aplicacion).guardar("Camila", true)

        val vm = AuthViewModel(aplicacion)

        vm.sesion.value shouldBe SesionUiState(nombreUsuario = "Camila", esAdmin = true)
    }

    "iniciarSesion actualiza el estado y guarda la sesión" {
        val aplicacion = crearAplicacionFalsa()
        val vm = AuthViewModel(aplicacion)

        vm.iniciarSesion("Matías", false)

        vm.sesion.value shouldBe SesionUiState(nombreUsuario = "Matías", esAdmin = false)
        SesionPreferencias(aplicacion).nombreUsuario() shouldBe "Matías"
    }

    "cerrarSesion deja el estado vacío y borra lo guardado" {
        val aplicacion = crearAplicacionFalsa()
        val vm = AuthViewModel(aplicacion)
        vm.iniciarSesion("Camila", true)

        vm.cerrarSesion()

        vm.sesion.value shouldBe SesionUiState()
        SesionPreferencias(aplicacion).nombreUsuario() shouldBe null
        SesionPreferencias(aplicacion).esAdmin() shouldBe false
    }
})
