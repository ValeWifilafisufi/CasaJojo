package cl.ProyectoMovil.CasaJojo.viewmodel

import android.content.Context
import cl.ProyectoMovil.CasaJojo.data.repository.MenuRepository
import cl.ProyectoMovil.CasaJojo.data.room.PedidoEntity
import cl.ProyectoMovil.CasaJojo.data.room.PlatoEntity
import com.google.firebase.firestore.FirebaseFirestore
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }

    afterTest {
        unmockkAll()
        Dispatchers.resetMain()
    }

    val pedido = PedidoEntity(
        id = 5,
        nombreCliente = "Ana",
        descripcionItems = "1× Pollo asado",
        total = 5000,
        horaRetiro = "13:00",
        estado = "Pendiente"
    )
    val plato = PlatoEntity(id = 3, nombre = "Lentejas", descripcion = "Con arroz", precio = 3500)

    fun repositorioFalso(): MenuRepository {
        val repositorio = mockk<MenuRepository>()
        every { repositorio.pedidosActuales } returns flowOf(listOf(pedido))
        every { repositorio.todosLosPlatos } returns flowOf(listOf(plato))
        coEvery { repositorio.cambiarEstadoPedido(any(), any()) } just Runs
        coEvery { repositorio.eliminarPlato(any()) } just Runs
        coEvery { repositorio.insertarPlato(any()) } just Runs
        coEvery { repositorio.actualizarPlato(any()) } just Runs
        return repositorio
    }

    "pedidos expone los pedidos que entrega el repositorio" {
        runTest {
            val vm = AdminViewModel(repositorioFalso())
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.pedidos.collect {} }

            vm.pedidos.value shouldContainExactly listOf(pedido)
        }
    }

    "platosCatalogo expone todos los platos del repositorio" {
        runTest {
            val vm = AdminViewModel(repositorioFalso())
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.platosCatalogo.collect {} }

            vm.platosCatalogo.value shouldContainExactly listOf(plato)
        }
    }

    "cambiarEstado le pide al repositorio actualizar el pedido" {
        val repositorio = repositorioFalso()
        val vm = AdminViewModel(repositorio)

        vm.cambiarEstado(pedido, "En preparación")

        coVerify(exactly = 1) { repositorio.cambiarEstadoPedido(pedido, "En preparación") }
    }

    "eliminarPlato le pide al repositorio borrar el plato" {
        val repositorio = repositorioFalso()
        val vm = AdminViewModel(repositorio)

        vm.eliminarPlato(plato)

        coVerify(exactly = 1) { repositorio.eliminarPlato(plato) }
    }

    "guardarPlato como nuevo inserta el plato" {
        val repositorio = repositorioFalso()
        val vm = AdminViewModel(repositorio)

        vm.guardarPlato(plato, esNuevo = true)

        coVerify(exactly = 1) { repositorio.insertarPlato(plato) }
        coVerify(exactly = 0) { repositorio.actualizarPlato(any()) }
    }

    "guardarPlato de un plato existente lo actualiza" {
        val repositorio = repositorioFalso()
        val vm = AdminViewModel(repositorio)

        vm.guardarPlato(plato, esNuevo = false)

        coVerify(exactly = 1) { repositorio.actualizarPlato(plato) }
        coVerify(exactly = 0) { repositorio.insertarPlato(any()) }
    }

    "la fábrica crea un AdminViewModel con su repositorio" {
        mockkStatic(FirebaseFirestore::class)
        every { FirebaseFirestore.getInstance() } returns mockk(relaxed = true)

        val vm = AdminViewModel.Factory(mockk<Context>(relaxed = true)).create(AdminViewModel::class.java)

        vm.shouldBeInstanceOf<AdminViewModel>()
    }
})
