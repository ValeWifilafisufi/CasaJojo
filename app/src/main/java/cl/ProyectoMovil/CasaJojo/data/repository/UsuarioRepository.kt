package cl.ProyectoMovil.CasaJojo.data.repository

import cl.ProyectoMovil.CasaJojo.data.room.UsuarioEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// Clase para avisarle al ViewModel si la operación funcionó o si hubo un error
sealed class AuthResult {
    data class Success(val usuario: UsuarioEntity) : AuthResult()
    data class Error(val mensaje: String) : AuthResult()
}

class UsuarioRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // En Firebase Auth, el inicio de sesión verifica directamente el correo y la contraseña.
    suspend fun iniciarSesion(correo: String, contrasenia: String): AuthResult {
        return try {
            // 1. Iniciamos sesión con el servicio de Firebase Auth
            val authResult = auth.signInWithEmailAndPassword(correo, contrasenia).await()
            val userEmail = authResult.user?.email ?: return AuthResult.Error("Error al obtener email")

            // 2. Buscamos en Firestore los datos adicionales (nombre, teléfono)
            val docSnapshot = db.collection("usuarios").document(userEmail).get().await()
            
            if (docSnapshot.exists()) {
                val usuario = UsuarioEntity(
                    correo = userEmail,
                    nombre = docSnapshot.getString("nombre") ?: "Usuario",
                    telefono = docSnapshot.getString("telefono") ?: "",
                    contraseña = "" // La contraseña ya no se maneja localmente por seguridad
                )
                AuthResult.Success(usuario)
            } else {
                // Si el usuario existe en Auth pero falló al guardar en Firestore previamente
                AuthResult.Success(UsuarioEntity(userEmail, "Usuario", "", ""))
            }

        } catch (e: FirebaseAuthInvalidUserException) {
            AuthResult.Error("Correo no registrado.")
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            AuthResult.Error("Contraseña incorrecta.")
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Error desconocido al iniciar sesión")
        }
    }

    suspend fun registrar(usuario: UsuarioEntity): AuthResult {
        return try {
            // 1. Creamos el usuario en Firebase Auth (Google se encarga de proteger la contraseña)
            auth.createUserWithEmailAndPassword(usuario.correo, usuario.contraseña).await()

            // 2. Guardamos el nombre y teléfono en la base de datos de Firestore
            val usuarioMap = hashMapOf(
                "nombre" to usuario.nombre,
                "telefono" to usuario.telefono
            )
            db.collection("usuarios").document(usuario.correo).set(usuarioMap).await()

            AuthResult.Success(usuario.copy(contraseña = "")) // Borramos la contraseña del objeto por seguridad
        } catch (e: FirebaseAuthUserCollisionException) {
            AuthResult.Error("El correo ya está registrado.")
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Error desconocido al registrar")
        }
    }
}
