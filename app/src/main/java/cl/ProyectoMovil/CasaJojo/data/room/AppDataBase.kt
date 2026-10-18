package cl.ProyectoMovil.CasaJojo.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// @Database le dice a Room qué entidades (tablas) existen y en qué versión
// de esquema estamos. Cada vez que agregues o cambies una columna/tabla,
// sube "version" en 1.
@Database(
    entities = [PlatoEntity::class, AgregadoEntity::class, PedidoEntity::class, UsuarioEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun platoDao(): PlatoDao
    abstract fun agregadoDao(): AgregadoDao
    abstract fun pedidoDao(): PedidoDao
    abstract fun usuarioDao(): UsuarioDao

    companion object {
        // Volatile + synchronized: una ÚNICA instancia de la base en toda la app.
        // Se revisa INSTANCE otra vez dentro de synchronized para que dos hilos
        // que llegan a la vez no creen dos bases.
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "casajojo_db" // nombre del archivo .db en el dispositivo
                )
                    // Solo para desarrollo: si cambias el esquema y subes la versión,
                    // Room borra y recrea la base en vez de cerrarse con un error.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(object : Callback() {
                        // Se ejecuta cuando el archivo de la base se crea por primera vez.
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            cargarDatosIniciales(context.applicationContext)
                        }

                        // Al subir "version", la base se borra y se recrea SIN pasar por
                        // onCreate: por eso volvemos a cargar los datos aquí también.
                        override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
                            super.onDestructiveMigration(db)
                            cargarDatosIniciales(context.applicationContext)
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
        }

        private fun cargarDatosIniciales(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                // Obtenemos la instancia de manera segura una vez creada
                val database = getInstance(context)
                database.platoDao().insertarTodos(productosIniciales)
                database.agregadoDao().insertarTodos(agregadosIniciales)

                // Datos de prueba para el panel de administrador
                val pedidosPrueba = listOf(
                    PedidoEntity(nombreCliente = "Camila Rojas", descripcionItems = "2× Guatitas a la Jardinera\n1× Cerdo mongoliano · Arroz normal", total = 13800, horaRetiro = "14:30", estado = "Pendiente"),
                    PedidoEntity(nombreCliente = "Matías González", descripcionItems = "1× Menú casero\n1× Pollo al jugo · Puré de papas", total = 9200, horaRetiro = "14:00", estado = "En preparación")
                )
                database.pedidoDao().insertarTodos(pedidosPrueba)
            }
        }
    }
}