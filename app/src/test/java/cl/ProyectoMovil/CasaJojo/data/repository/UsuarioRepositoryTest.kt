package cl.ProyectoMovil.CasaJojo.data.repository

import cl.ProyectoMovil.CasaJojo.data.room.UsuarioEntity
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.test.runTest
import com.google.firebase.auth.AuthResult as FirebaseAuthResult

private const val CORREO = "ana@correo.cl"
private const val CLAVE = "clave123"

// Firebase Auth + Firestore falsos. Task.await() (kotlinx-coroutines-play-services)
// se reemplaza para no depender de Google Play Services en un test local.
private class EscenarioUsuarios {
    val auth = mockk<FirebaseAuth>()
    val db = mockk<FirebaseFirestore>()
    val documento = mockk<DocumentReference>()

    init {
        mockkStatic(FirebaseAuth::class)
        mockkStatic(FirebaseFirestore::class)
        mockkStatic("kotlinx.coroutines.tasks.TasksKt")
        every { FirebaseAuth.getInstance() } returns auth
        every { FirebaseFirestore.getInstance() } returns db
        val coleccion = mockk<CollectionReference>()
        every { db.collection("usuarios") } returns coleccion
        every { coleccion.document(any()) } returns documento
    }

    val repositorio = UsuarioRepository()

    fun <T> tarea(valor: T): Task<T> {
        val t = mockk<Task<T>>()
        coEvery { t.await() } returns valor
        return t
    }

    fun <T> tareaFallida(error: Throwable): Task<T> {
        val t = mockk<Task<T>>()
        coEvery { t.await() } throws error
        return t
    }

    // Inicio de sesión correcto en Firebase Auth (con el correo que devuelve Auth).
    fun authAcepta(correoDevuelto: String? = CORREO) {
        val usuario = mockk<FirebaseUser>()
        every { usuario.email } returns correoDevuelto
        val resultado = mockk<FirebaseAuthResult>()
        every { resultado.user } returns usuario
        val t = tarea(resultado)
        every { auth.signInWithEmailAndPassword(CORREO, CLAVE) } returns t
    }

    fun authFalla(error: Throwable) {
        val t = tareaFallida<FirebaseAuthResult>(error)
        every { auth.signInWithEmailAndPassword(CORREO, CLAVE) } returns t
    }

    // Documento del usuario en Firestore (existe o no).
    fun firestoreTiene(existe: Boolean, nombre: String? = null, telefono: String? = null) {
        val snapshot = mockk<DocumentSnapshot> {
            every { exists() } returns existe
            every { getString("nombre") } returns nombre
            every { getString("telefono") } returns telefono
        }
        val t = tarea(snapshot)
        every { documento.get() } returns t
    }

    fun registroEnAuthAcepta() {
        val t = tarea(mockk<FirebaseAuthResult>())
        every { auth.createUserWithEmailAndPassword(CORREO, CLAVE) } returns t
    }

    fun registroEnAuthFalla(error: Throwable) {
        val t = tareaFallida<FirebaseAuthResult>(error)
        every { auth.createUserWithEmailAndPassword(CORREO, CLAVE) } returns t
    }

    fun guardadoEnFirestoreAcepta(datos: io.mockk.CapturingSlot<Any>? = null) {
        val t = tarea<Void?>(null)
        if (datos != null) every { documento.set(capture(datos)) } returns t
        else every { documento.set(any()) } returns t
    }

    fun guardadoEnFirestoreFalla(error: Throwable) {
        val t = tareaFallida<Void?>(error)
        every { documento.set(any()) } returns t
    }
}

class UsuarioRepositoryTest : StringSpec({

    afterTest { unmockkAll() }

    val nuevo = UsuarioEntity(correo = CORREO, nombre = "Ana", telefono = "912345678", contraseña = CLAVE)

    // =============== iniciarSesion ===============

    "iniciarSesion con datos en Firestore devuelve el usuario sin contraseña" {
        runTest {
            val e = EscenarioUsuarios()
            e.authAcepta()
            e.firestoreTiene(existe = true, nombre = "Ana", telefono = "912345678")

            val resultado = e.repositorio.iniciarSesion(CORREO, CLAVE)

            resultado shouldBe AuthResult.Success(
                UsuarioEntity(correo = CORREO, nombre = "Ana", telefono = "912345678", contraseña = "")
            )
        }
    }

    "iniciarSesion completa nombre y teléfono si el documento no trae esos campos" {
        runTest {
            val e = EscenarioUsuarios()
            e.authAcepta()
            e.firestoreTiene(existe = true, nombre = null, telefono = null)

            val resultado = e.repositorio.iniciarSesion(CORREO, CLAVE)

            resultado shouldBe AuthResult.Success(UsuarioEntity(CORREO, "Usuario", "", ""))
        }
    }

    "iniciarSesion funciona aunque el usuario no tenga documento en Firestore" {
        runTest {
            val e = EscenarioUsuarios()
            e.authAcepta()
            e.firestoreTiene(existe = false)

            val resultado = e.repositorio.iniciarSesion(CORREO, CLAVE)

            resultado shouldBe AuthResult.Success(UsuarioEntity(CORREO, "Usuario", "", ""))
        }
    }

    "iniciarSesion falla si Auth no entrega el correo del usuario" {
        runTest {
            val e = EscenarioUsuarios()
            e.authAcepta(correoDevuelto = null)

            val resultado = e.repositorio.iniciarSesion(CORREO, CLAVE)

            resultado shouldBe AuthResult.Error("Error al obtener email")
        }
    }

    "iniciarSesion con un correo no registrado avisa Correo no registrado" {
        runTest {
            val e = EscenarioUsuarios()
            e.authFalla(FirebaseAuthInvalidUserException("ERROR_USER_NOT_FOUND", "no existe"))

            val resultado = e.repositorio.iniciarSesion(CORREO, CLAVE)

            resultado shouldBe AuthResult.Error("Correo no registrado.")
        }
    }

    "iniciarSesion con contraseña incorrecta avisa Contraseña incorrecta" {
        runTest {
            val e = EscenarioUsuarios()
            e.authFalla(FirebaseAuthInvalidCredentialsException("ERROR_WRONG_PASSWORD", "mala"))

            val resultado = e.repositorio.iniciarSesion(CORREO, CLAVE)

            resultado shouldBe AuthResult.Error("Contraseña incorrecta.")
        }
    }

    "iniciarSesion muestra el mensaje de cualquier otro error" {
        runTest {
            val e = EscenarioUsuarios()
            e.authFalla(RuntimeException("Sin conexión a internet"))

            val resultado = e.repositorio.iniciarSesion(CORREO, CLAVE)

            resultado shouldBe AuthResult.Error("Sin conexión a internet")
        }
    }

    "iniciarSesion usa un mensaje genérico si el error no trae mensaje" {
        runTest {
            val e = EscenarioUsuarios()
            e.authFalla(RuntimeException())

            val resultado = e.repositorio.iniciarSesion(CORREO, CLAVE)

            resultado shouldBe AuthResult.Error("Error desconocido al iniciar sesión")
        }
    }

    // =============== registrar ===============

    "registrar crea el usuario en Auth, guarda nombre y teléfono y borra la contraseña" {
        runTest {
            val e = EscenarioUsuarios()
            e.registroEnAuthAcepta()
            val datos = slot<Any>()
            e.guardadoEnFirestoreAcepta(datos)

            val resultado = e.repositorio.registrar(nuevo)

            resultado shouldBe AuthResult.Success(nuevo.copy(contraseña = ""))
            @Suppress("UNCHECKED_CAST")
            val guardado = datos.captured as Map<String, Any?>
            guardado shouldBe mapOf("nombre" to "Ana", "telefono" to "912345678")
        }
    }

    "registrar con un correo ya registrado avisa y no escribe en Firestore" {
        runTest {
            val e = EscenarioUsuarios()
            e.registroEnAuthFalla(FirebaseAuthUserCollisionException("ERROR_EMAIL_ALREADY_IN_USE", "ya existe"))

            val resultado = e.repositorio.registrar(nuevo)

            resultado shouldBe AuthResult.Error("El correo ya está registrado.")
            verify(exactly = 0) { e.documento.set(any()) }
        }
    }

    "registrar muestra el mensaje de cualquier otro error de Auth" {
        runTest {
            val e = EscenarioUsuarios()
            e.registroEnAuthFalla(RuntimeException("Contraseña muy débil"))

            val resultado = e.repositorio.registrar(nuevo)

            resultado shouldBe AuthResult.Error("Contraseña muy débil")
        }
    }

    "registrar usa un mensaje genérico si el error no trae mensaje" {
        runTest {
            val e = EscenarioUsuarios()
            e.registroEnAuthFalla(RuntimeException())

            val resultado = e.repositorio.registrar(nuevo)

            resultado shouldBe AuthResult.Error("Error desconocido al registrar")
        }
    }

    "registrar informa el error si falla el guardado en Firestore" {
        runTest {
            val e = EscenarioUsuarios()
            e.registroEnAuthAcepta()
            e.guardadoEnFirestoreFalla(RuntimeException("Permiso denegado"))

            val resultado = e.repositorio.registrar(nuevo)

            resultado shouldBe AuthResult.Error("Permiso denegado")
        }
    }
})
