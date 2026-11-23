package cl.ProyectoMovil.CasaJojo.viewmodel

import android.app.Application
import cl.ProyectoMovil.CasaJojo.data.repository.MenuRepository
import cl.ProyectoMovil.CasaJojo.data.room.AgregadoEntity
import cl.ProyectoMovil.CasaJojo.data.room.PlatoEntity
import cl.ProyectoMovil.CasaJojo.model.TipoProducto
import com.google.firebase.firestore.FirebaseFirestore
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeBlank
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class MenuViewModelTest : StringSpec({

    val platosRepositorio = MutableStateFlow<List<PlatoEntity>>(emptyList())
    val agregadosRepositorio = MutableStateFlow<List<AgregadoEntity>>(emptyList())

    val pollo = PlatoEntity(id = 1, nombre = "Pollo asado", descripcion = "Con papas", precio = 5000)
    val guatitas = PlatoEntity(
        id = 2,
        nombre = "Guatitas",
        descripcion = "Plato del día",
        precio = 4600,
        tipo = TipoProducto.DEL_DIA,
        esDelDia = true
    )
    val merluza = PlatoEntity(id = 3, nombre = "Merluza frita", descripcion = "Con ensalada", precio = 5200)

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        platosRepositorio.value = emptyList()
        agregadosRepositorio.value = emptyList()
        mockkStatic(FirebaseFirestore::class)
        every { FirebaseFirestore.getInstance() } returns mockk(relaxed = true)
        mockkConstructor(MenuRepository::class)
        every { anyConstructed<MenuRepository>().platosDisponibles } returns platosRepositorio
        every { anyConstructed<MenuRepository>().agregadosDisponibles } returns agregadosRepositorio
    }

    afterTest {
        unmockkAll()
        Dispatchers.resetMain()
    }

    fun crearViewModel() = MenuViewModel(mockk<Application>(relaxed = true))

    "el estado inicial trae la fecha de hoy y las listas vacías" {
        val vm = crearViewModel()

        vm.estado.value.fecha.shouldNotBeBlank()
        vm.estado.value.platos.shouldBeEmpty()
        vm.estado.value.agregados.shouldBeEmpty()
        vm.estado.value.busqueda shouldBe ""
    }

    "el estado combina los platos y los agregados disponibles" {
        runTest {
            platosRepositorio.value = listOf(pollo, guatitas)
            agregadosRepositorio.value = listOf(AgregadoEntity(1, "Arroz"), AgregadoEntity(2, "Puré"))
            val vm = crearViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.estado.collect {} }

            vm.estado.value.platos shouldContainExactly listOf(pollo, guatitas)
            vm.estado.value.agregados shouldContainExactly listOf("Arroz", "Puré")
        }
    }

    "onBusquedaChange filtra los platos por nombre sin importar mayúsculas" {
        runTest {
            platosRepositorio.value = listOf(pollo, guatitas, merluza)
            val vm = crearViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.estado.collect {} }

            vm.onBusquedaChange("GUA")

            vm.estado.value.platos shouldContainExactly listOf(guatitas)
            vm.estado.value.busqueda shouldBe "GUA"
        }
    }

    "la búsqueda ignora los espacios al inicio y al final" {
        runTest {
            platosRepositorio.value = listOf(pollo, guatitas)
            val vm = crearViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.estado.collect {} }

            vm.onBusquedaChange("  pollo ")

            vm.estado.value.platos shouldContainExactly listOf(pollo)
        }
    }

    "una búsqueda sin coincidencias deja la lista vacía" {
        runTest {
            platosRepositorio.value = listOf(pollo, guatitas)
            val vm = crearViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.estado.collect {} }

            vm.onBusquedaChange("sushi")

            vm.estado.value.platos.shouldBeEmpty()
        }
    }

    "borrar la búsqueda vuelve a mostrar todos los platos" {
        runTest {
            platosRepositorio.value = listOf(pollo, guatitas)
            val vm = crearViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.estado.collect {} }
            vm.onBusquedaChange("pollo")

            vm.onBusquedaChange("")

            vm.estado.value.platos shouldContainExactly listOf(pollo, guatitas)
        }
    }

    "el estado se actualiza cuando el repositorio publica platos nuevos" {
        runTest {
            val vm = crearViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.estado.collect {} }
            vm.estado.value.platos.shouldBeEmpty()

            platosRepositorio.value = listOf(merluza)

            vm.estado.value.platos shouldContainExactly listOf(merluza)
        }
    }
})
