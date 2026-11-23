package cl.ProyectoMovil.CasaJojo.viewmodel

import android.app.Application
import cl.ProyectoMovil.CasaJojo.data.repository.MenuRepository
import cl.ProyectoMovil.CasaJojo.data.room.PedidoEntity
import cl.ProyectoMovil.CasaJojo.data.room.PlatoEntity
import cl.ProyectoMovil.CasaJojo.model.TipoProducto
import com.google.firebase.firestore.FirebaseFirestore
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class CarritoViewModelTest : StringSpec({

    val pedidoGuardado = slot<PedidoEntity>()

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkStatic(FirebaseFirestore::class)
        every { FirebaseFirestore.getInstance() } returns mockk(relaxed = true)
        mockkConstructor(MenuRepository::class)
        coEvery { anyConstructed<MenuRepository>().insertarPedido(capture(pedidoGuardado)) } just Runs
    }

    afterTest {
        unmockkAll()
        Dispatchers.resetMain()
        pedidoGuardado.clear()
    }

    fun crearViewModel() = CarritoViewModel(mockk<Application>(relaxed = true))

    val pollo = PlatoEntity(
        id = 1,
        nombre = "Pollo asado",
        descripcion = "Con papas",
        precio = 5000,
        tipo = TipoProducto.FIJO
    )
    val guatitas = PlatoEntity(
        id = 2,
        nombre = "Guatitas",
        descripcion = "Plato del día",
        precio = 4600,
        tipo = TipoProducto.DEL_DIA,
        esDelDia = true
    )

    "el carrito parte vacío y sin confirmación" {
        val vm = crearViewModel()
        vm.estado.value.items.shouldBeEmpty()
        vm.estado.value.confirmacion shouldBe null
        vm.estado.value.total shouldBe 0
        vm.estado.value.cantidadTotal shouldBe 0
    }

    "agregar un plato nuevo crea una línea con cantidad 1" {
        val vm = crearViewModel()

        vm.agregar(pollo, "Arroz")

        val items = vm.estado.value.items
        items shouldHaveSize 1
        items[0].platoId shouldBe 1L
        items[0].nombre shouldBe "Pollo asado"
        items[0].precioUnitario shouldBe 5000
        items[0].acompanamiento shouldBe "Arroz"
        items[0].cantidad shouldBe 1
        items[0].tipo shouldBe TipoProducto.FIJO
    }

    "agregar el mismo plato con el mismo acompañamiento suma la cantidad" {
        val vm = crearViewModel()

        vm.agregar(pollo, "Arroz")
        vm.agregar(pollo, "Arroz")

        vm.estado.value.items shouldHaveSize 1
        vm.estado.value.items[0].cantidad shouldBe 2
    }

    "agregar el mismo plato con otro acompañamiento crea otra línea" {
        val vm = crearViewModel()

        vm.agregar(pollo, "Arroz")
        vm.agregar(pollo, "Puré")

        vm.estado.value.items shouldHaveSize 2
    }

    "el total y la cantidad total suman todas las líneas" {
        val vm = crearViewModel()

        vm.agregar(pollo, "Arroz")
        vm.agregar(pollo, "Arroz")
        vm.agregar(guatitas, "Puré")

        vm.estado.value.total shouldBe 14600
        vm.estado.value.cantidadTotal shouldBe 3
    }

    "aumentar sube la cantidad de la línea indicada" {
        val vm = crearViewModel()
        vm.agregar(pollo, "Arroz")
        vm.agregar(guatitas, "Puré")

        vm.aumentar(vm.estado.value.items[0].clave)

        vm.estado.value.items[0].cantidad shouldBe 2
        vm.estado.value.items[1].cantidad shouldBe 1
    }

    "disminuir baja la cantidad pero nunca bajo 1" {
        val vm = crearViewModel()
        vm.agregar(pollo, "Arroz")
        val clave = vm.estado.value.items[0].clave
        vm.aumentar(clave)

        vm.disminuir(clave)
        vm.estado.value.items[0].cantidad shouldBe 1

        vm.disminuir(clave)
        vm.estado.value.items[0].cantidad shouldBe 1
    }

    "eliminar quita solo la línea indicada" {
        val vm = crearViewModel()
        vm.agregar(pollo, "Arroz")
        vm.agregar(guatitas, "Puré")

        vm.eliminar(vm.estado.value.items[0].clave)

        vm.estado.value.items shouldHaveSize 1
        vm.estado.value.items[0].nombre shouldBe "Guatitas"
    }

    "confirmarPedido con el carrito vacío no guarda nada" {
        val vm = crearViewModel()

        vm.confirmarPedido("13:00", "Camila")

        coVerify(exactly = 0) { anyConstructed<MenuRepository>().insertarPedido(any()) }
        vm.estado.value.confirmacion shouldBe null
    }

    "confirmarPedido guarda el pedido con el resumen, el total y los tipos" {
        val vm = crearViewModel()
        vm.agregar(pollo, "Arroz")
        vm.agregar(pollo, "Arroz")
        vm.agregar(guatitas, "")

        vm.confirmarPedido("13:15", "Camila Rojas")

        val pedido = pedidoGuardado.captured
        pedido.nombreCliente shouldBe "Camila Rojas"
        pedido.descripcionItems shouldBe "2× Pollo asado · Arroz\n1× Guatitas"
        pedido.total shouldBe 14600
        pedido.horaRetiro shouldBe "13:15"
        pedido.estado shouldBe "Pendiente"
        pedido.tiposProducto shouldBe "FIJO,DEL_DIA"
    }

    "confirmarPedido no repite los tipos de producto" {
        val vm = crearViewModel()
        vm.agregar(pollo, "Arroz")
        vm.agregar(pollo, "Puré")

        vm.confirmarPedido("12:30")

        pedidoGuardado.captured.tiposProducto shouldBe "FIJO"
    }

    "confirmarPedido usa Cliente cuando el nombre viene vacío" {
        val vm = crearViewModel()
        vm.agregar(pollo, "Arroz")

        vm.confirmarPedido("12:30", "   ")

        pedidoGuardado.captured.nombreCliente shouldBe "Cliente"
    }

    "confirmarPedido vacía el carrito y deja los datos de la confirmación" {
        val vm = crearViewModel()
        vm.agregar(pollo, "Arroz")
        vm.agregar(guatitas, "Puré")
        vm.agregar(guatitas, "Puré")

        vm.confirmarPedido("14:00", "Camila")

        vm.estado.value.items.shouldBeEmpty()
        vm.estado.value.confirmacion shouldBe PedidoConfirmado(hora = "14:00", total = 14200, raciones = 3)
    }

    "cerrarConfirmacion quita el aviso del pedido confirmado" {
        val vm = crearViewModel()
        vm.agregar(pollo, "Arroz")
        vm.confirmarPedido("14:00", "Camila")

        vm.cerrarConfirmacion()

        vm.estado.value.confirmacion shouldBe null
    }
})
