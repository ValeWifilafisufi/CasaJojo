package cl.ProyectoMovil.CasaJojo.data.repository

import cl.ProyectoMovil.CasaJojo.data.room.AgregadoEntity
import cl.ProyectoMovil.CasaJojo.data.room.PedidoEntity
import cl.ProyectoMovil.CasaJojo.data.room.PlatoEntity
import cl.ProyectoMovil.CasaJojo.model.TipoProducto
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.EventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

// ---------- Firestore falso ----------

// Prepara un Firestore falso para probar UN flujo de lectura: captura el "oyente"
// que el repositorio registra, así el test puede simular que Firestore envía datos.
private class EscenarioFlujo(coleccion: String, conFiltro: Boolean) {
    val db = mockk<FirebaseFirestore>()
    val registro = mockk<ListenerRegistration>(relaxed = true)
    val listener = slot<EventListener<QuerySnapshot>>()

    init {
        mockkStatic(FirebaseFirestore::class)
        every { FirebaseFirestore.getInstance() } returns db
        val referencia = mockk<CollectionReference>()
        every { db.collection(coleccion) } returns referencia
        val consulta: Query = if (conFiltro) {
            val filtrada = mockk<Query>()
            every { referencia.whereEqualTo("estaDisponible", true) } returns filtrada
            filtrada
        } else {
            referencia
        }
        every { consulta.addSnapshotListener(capture(listener)) } returns registro
    }

    val repositorio = MenuRepository()
}

// Prepara un Firestore falso para probar las escrituras (set / update / delete).
private class EscenarioEscritura(coleccion: String) {
    val db = mockk<FirebaseFirestore>()
    val documento = mockk<DocumentReference>(relaxed = true)
    val idDocumento = slot<String>()

    init {
        mockkStatic(FirebaseFirestore::class)
        every { FirebaseFirestore.getInstance() } returns db
        val referencia = mockk<CollectionReference>()
        every { db.collection(coleccion) } returns referencia
        every { referencia.document(capture(idDocumento)) } returns documento
    }

    val repositorio = MenuRepository()

    @Suppress("UNCHECKED_CAST")
    fun datosGuardados(): Map<String, Any?> {
        val datos = slot<Any>()
        verify { documento.set(capture(datos)) }
        return datos.captured as Map<String, Any?>
    }
}

private fun docPlato(
    id: Long? = 1L,
    nombre: String? = "Lentejas",
    descripcion: String? = "Con arroz",
    precio: Long? = 3500L,
    imagen: String? = null,
    tipo: String? = "FIJO",
    etiqueta: String? = null,
    esDelDia: Boolean? = false,
    disponible: Boolean? = true
): DocumentSnapshot = mockk<DocumentSnapshot> {
    every { getLong("id") } returns id
    every { getString("nombre") } returns nombre
    every { getString("descripcion") } returns descripcion
    every { getLong("precio") } returns precio
    every { getString("imagen") } returns imagen
    every { getString("tipo") } returns tipo
    every { getString("etiqueta") } returns etiqueta
    every { getBoolean("esDelDia") } returns esDelDia
    every { getBoolean("estaDisponible") } returns disponible
}

private fun docAgregado(
    id: Long? = 1L,
    nombre: String? = "Puré",
    disponible: Boolean? = true
): DocumentSnapshot = mockk<DocumentSnapshot> {
    every { getLong("id") } returns id
    every { getString("nombre") } returns nombre
    every { getBoolean("estaDisponible") } returns disponible
}

private fun docPedido(
    id: Long? = 1L,
    nombreCliente: String? = "Ana",
    descripcionItems: String? = "1× Pollo asado",
    total: Long? = 5000L,
    horaRetiro: String? = "13:00",
    estado: String? = "Pendiente",
    tiposProducto: String? = "FIJO"
): DocumentSnapshot = mockk<DocumentSnapshot> {
    every { getLong("id") } returns id
    every { getString("nombreCliente") } returns nombreCliente
    every { getString("descripcionItems") } returns descripcionItems
    every { getLong("total") } returns total
    every { getString("horaRetiro") } returns horaRetiro
    every { getString("estado") } returns estado
    every { getString("tiposProducto") } returns tiposProducto
}

private fun snapshotCon(vararg docs: DocumentSnapshot): QuerySnapshot =
    mockk<QuerySnapshot> { every { documents } returns docs.toList() }

private class Flujo(
    val nombre: String,
    val coleccion: String,
    val filtrada: Boolean,
    val obtener: (MenuRepository) -> Flow<List<Any>>
)

private val flujos = listOf(
    Flujo("platosDisponibles", "platos", true) { it.platosDisponibles },
    Flujo("agregadosDisponibles", "agregados", true) { it.agregadosDisponibles },
    Flujo("todosLosPlatos", "platos", false) { it.todosLosPlatos },
    Flujo("pedidosActuales", "pedidos", false) { it.pedidosActuales }
)

@OptIn(ExperimentalCoroutinesApi::class)
class MenuRepositoryTest : StringSpec({

    afterTest { unmockkAll() }

    // =============== Flujos de lectura: comportamiento común ===============

    flujos.forEach { f ->

        "${f.nombre}: si Firestore informa un error, el flujo termina con esa excepción" {
            runTest {
                val e = EscenarioFlujo(f.coleccion, f.filtrada)
                var fallo: Throwable? = null
                val job = launch {
                    try {
                        f.obtener(e.repositorio).collect { }
                    } catch (t: Throwable) {
                        fallo = t
                    }
                }
                runCurrent()

                e.listener.captured.onEvent(
                    null,
                    FirebaseFirestoreException("sin conexión", FirebaseFirestoreException.Code.UNAVAILABLE)
                )
                runCurrent()

                fallo.shouldBeInstanceOf<FirebaseFirestoreException>()
                job.cancelAndJoin()
            }
        }

        "${f.nombre}: un snapshot nulo sin error no emite nada" {
            runTest {
                val e = EscenarioFlujo(f.coleccion, f.filtrada)
                val recibidos = mutableListOf<List<Any>>()
                val job = launch { f.obtener(e.repositorio).collect { recibidos.add(it) } }
                runCurrent()

                e.listener.captured.onEvent(null, null)
                runCurrent()

                recibidos.shouldBeEmpty()
                job.cancelAndJoin()
            }
        }

        "${f.nombre}: al dejar de escuchar se desconecta de Firestore" {
            runTest {
                val e = EscenarioFlujo(f.coleccion, f.filtrada)
                val job = launch { f.obtener(e.repositorio).collect { } }
                runCurrent()

                job.cancelAndJoin()

                verify(exactly = 1) { e.registro.remove() }
            }
        }
    }

    // =============== Platos (platosDisponibles y todosLosPlatos) ===============

    flujos.filter { it.coleccion == "platos" }.forEach { f ->

        "${f.nombre}: convierte cada documento en un PlatoEntity completo" {
            runTest {
                val e = EscenarioFlujo(f.coleccion, f.filtrada)
                val recibidos = mutableListOf<List<Any>>()
                val job = launch { f.obtener(e.repositorio).collect { recibidos.add(it) } }
                runCurrent()

                val doc = docPlato(
                    id = 7, nombre = "Guatitas", descripcion = "Con papas", precio = 4600,
                    imagen = "guatitas", tipo = "DEL_DIA", etiqueta = "Del día",
                    esDelDia = true, disponible = true
                )
                e.listener.captured.onEvent(snapshotCon(doc), null)
                runCurrent()

                recibidos.single() shouldBe listOf(
                    PlatoEntity(
                        id = 7, nombre = "Guatitas", descripcion = "Con papas", precio = 4600,
                        imagen = "guatitas", tipo = TipoProducto.DEL_DIA, etiqueta = "Del día",
                        esDelDia = true, estaDisponible = true
                    )
                )
                job.cancelAndJoin()
            }
        }

        "${f.nombre}: respeta VEGETARIANO y usa FIJO si el tipo es desconocido o viene nulo" {
            runTest {
                val e = EscenarioFlujo(f.coleccion, f.filtrada)
                val recibidos = mutableListOf<List<Any>>()
                val job = launch { f.obtener(e.repositorio).collect { recibidos.add(it) } }
                runCurrent()

                e.listener.captured.onEvent(
                    snapshotCon(
                        docPlato(id = 1, tipo = "VEGETARIANO"),
                        docPlato(id = 2, tipo = "DEL_DIA"),
                        docPlato(id = 3, tipo = "MARCIANO"),
                        docPlato(id = 4, tipo = null)
                    ),
                    null
                )
                runCurrent()

                val tipos = recibidos.single().map { (it as PlatoEntity).tipo }
                tipos shouldBe listOf(
                    TipoProducto.VEGETARIANO, TipoProducto.DEL_DIA, TipoProducto.FIJO, TipoProducto.FIJO
                )
                job.cancelAndJoin()
            }
        }

        "${f.nombre}: los campos nulos toman valores por defecto" {
            runTest {
                val e = EscenarioFlujo(f.coleccion, f.filtrada)
                val recibidos = mutableListOf<List<Any>>()
                val job = launch { f.obtener(e.repositorio).collect { recibidos.add(it) } }
                runCurrent()

                val vacio = docPlato(
                    id = null, nombre = null, descripcion = null, precio = null, imagen = null,
                    tipo = null, etiqueta = null, esDelDia = null, disponible = null
                )
                e.listener.captured.onEvent(snapshotCon(vacio), null)
                runCurrent()

                recibidos.single() shouldBe listOf(
                    PlatoEntity(
                        id = 0, nombre = "", descripcion = "", precio = 0, imagen = null,
                        tipo = TipoProducto.FIJO, etiqueta = null, esDelDia = false, estaDisponible = true
                    )
                )
                job.cancelAndJoin()
            }
        }
    }

    // =============== Agregados ===============

    "agregadosDisponibles convierte los documentos y completa los datos faltantes" {
        runTest {
            val e = EscenarioFlujo("agregados", true)
            val recibidos = mutableListOf<List<AgregadoEntity>>()
            val job = launch { e.repositorio.agregadosDisponibles.collect { recibidos.add(it) } }
            runCurrent()

            e.listener.captured.onEvent(
                snapshotCon(
                    docAgregado(id = 2, nombre = "Arroz", disponible = true),
                    docAgregado(id = null, nombre = null, disponible = null)
                ),
                null
            )
            runCurrent()

            recibidos.single() shouldBe listOf(
                AgregadoEntity(id = 2, nombre = "Arroz", estaDisponible = true),
                AgregadoEntity(id = 0, nombre = "", estaDisponible = true)
            )
            job.cancelAndJoin()
        }
    }

    // =============== Pedidos ===============

    "pedidosActuales entrega los pedidos del más nuevo al más antiguo" {
        runTest {
            val e = EscenarioFlujo("pedidos", false)
            val recibidos = mutableListOf<List<PedidoEntity>>()
            val job = launch { e.repositorio.pedidosActuales.collect { recibidos.add(it) } }
            runCurrent()

            e.listener.captured.onEvent(
                snapshotCon(docPedido(id = 1), docPedido(id = 3), docPedido(id = 2)),
                null
            )
            runCurrent()

            recibidos.single().map { it.id } shouldBe listOf(3L, 2L, 1L)
            job.cancelAndJoin()
        }
    }

    "pedidosActuales convierte todos los campos del documento" {
        runTest {
            val e = EscenarioFlujo("pedidos", false)
            val recibidos = mutableListOf<List<PedidoEntity>>()
            val job = launch { e.repositorio.pedidosActuales.collect { recibidos.add(it) } }
            runCurrent()

            val doc = docPedido(
                id = 9, nombreCliente = "Luis", descripcionItems = "2× Lentejas", total = 7000,
                horaRetiro = "14:30", estado = "Listo para retiro", tiposProducto = "DEL_DIA,FIJO"
            )
            e.listener.captured.onEvent(snapshotCon(doc), null)
            runCurrent()

            recibidos.single() shouldBe listOf(
                PedidoEntity(
                    id = 9, nombreCliente = "Luis", descripcionItems = "2× Lentejas", total = 7000,
                    horaRetiro = "14:30", estado = "Listo para retiro", tiposProducto = "DEL_DIA,FIJO"
                )
            )
            job.cancelAndJoin()
        }
    }

    "pedidosActuales usa valores por defecto cuando faltan datos (estado Pendiente)" {
        runTest {
            val e = EscenarioFlujo("pedidos", false)
            val recibidos = mutableListOf<List<PedidoEntity>>()
            val job = launch { e.repositorio.pedidosActuales.collect { recibidos.add(it) } }
            runCurrent()

            val vacio = docPedido(
                id = null, nombreCliente = null, descripcionItems = null, total = null,
                horaRetiro = null, estado = null, tiposProducto = null
            )
            e.listener.captured.onEvent(snapshotCon(vacio), null)
            runCurrent()

            recibidos.single() shouldBe listOf(
                PedidoEntity(
                    id = 0, nombreCliente = "", descripcionItems = "", total = 0,
                    horaRetiro = "", estado = "Pendiente", tiposProducto = ""
                )
            )
            job.cancelAndJoin()
        }
    }

    // =============== Escrituras ===============

    val pedido = PedidoEntity(
        id = 77, nombreCliente = "Ana", descripcionItems = "1× Pollo asado", total = 5000,
        horaRetiro = "13:00", estado = "Pendiente", tiposProducto = "FIJO"
    )
    val plato = PlatoEntity(
        id = 9, nombre = "Merluza", descripcion = "Con puré", precio = 4200,
        imagen = "merluza", tipo = TipoProducto.DEL_DIA, etiqueta = "Del día",
        esDelDia = true, estaDisponible = true
    )

    "insertarPedido con id existente lo conserva como id del documento" {
        runTest {
            val e = EscenarioEscritura("pedidos")

            e.repositorio.insertarPedido(pedido)

            e.idDocumento.captured shouldBe "77"
            val datos = e.datosGuardados()
            datos["id"] shouldBe 77L
            datos["nombreCliente"] shouldBe "Ana"
            datos["descripcionItems"] shouldBe "1× Pollo asado"
            datos["total"] shouldBe 5000
            datos["horaRetiro"] shouldBe "13:00"
            datos["estado"] shouldBe "Pendiente"
            datos["tiposProducto"] shouldBe "FIJO"
        }
    }

    "insertarPedido con id 0 genera un id nuevo a partir de la hora" {
        runTest {
            val e = EscenarioEscritura("pedidos")

            e.repositorio.insertarPedido(pedido.copy(id = 0))

            val idGenerado = e.idDocumento.captured.toLong()
            (idGenerado > 0) shouldBe true
            e.datosGuardados()["id"] shouldBe idGenerado
        }
    }

    "cambiarEstadoPedido actualiza solo el campo estado del documento del pedido" {
        runTest {
            val e = EscenarioEscritura("pedidos")

            e.repositorio.cambiarEstadoPedido(pedido, "Listo para retiro")

            e.idDocumento.captured shouldBe "77"
            verify(exactly = 1) { e.documento.update("estado", "Listo para retiro") }
        }
    }

    "eliminarPlato borra el documento del plato" {
        runTest {
            val e = EscenarioEscritura("platos")

            e.repositorio.eliminarPlato(plato)

            e.idDocumento.captured shouldBe "9"
            verify(exactly = 1) { e.documento.delete() }
        }
    }

    "insertarPlato guarda todos los campos y el tipo como texto" {
        runTest {
            val e = EscenarioEscritura("platos")

            e.repositorio.insertarPlato(plato)

            e.idDocumento.captured shouldBe "9"
            val datos = e.datosGuardados()
            datos["id"] shouldBe 9L
            datos["nombre"] shouldBe "Merluza"
            datos["descripcion"] shouldBe "Con puré"
            datos["precio"] shouldBe 4200
            datos["imagen"] shouldBe "merluza"
            datos["tipo"] shouldBe "DEL_DIA"
            datos["etiqueta"] shouldBe "Del día"
            datos["esDelDia"] shouldBe true
            datos["estaDisponible"] shouldBe true
        }
    }

    "insertarPlato con id 0 genera un id nuevo a partir de la hora" {
        runTest {
            val e = EscenarioEscritura("platos")

            e.repositorio.insertarPlato(plato.copy(id = 0))

            val idGenerado = e.idDocumento.captured.toLong()
            (idGenerado > 0) shouldBe true
            e.datosGuardados()["id"] shouldBe idGenerado
        }
    }

    "actualizarPlato sobrescribe el documento del mismo plato" {
        runTest {
            val e = EscenarioEscritura("platos")

            e.repositorio.actualizarPlato(plato.copy(precio = 4800, estaDisponible = false))

            e.idDocumento.captured shouldBe "9"
            val datos = e.datosGuardados()
            datos["precio"] shouldBe 4800
            datos["estaDisponible"] shouldBe false
        }
    }
})
