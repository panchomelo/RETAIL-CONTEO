package cl.rinconsur.conteoaccesos.repository.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import cl.rinconsur.conteoaccesos.repository.models.Acceso
import cl.rinconsur.conteoaccesos.repository.models.Registro
import cl.rinconsur.conteoaccesos.repository.models.Rol
import cl.rinconsur.conteoaccesos.repository.models.User

@Database(
    entities = [Rol::class, User::class, Acceso::class, Registro::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rolDao(): RolDao
    abstract fun userDao(): UserDao
    abstract fun accesoDao(): AccesoDao
    abstract fun registroDao(): RegistroDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    // Proyecto académico: al cambiar la versión se recrea la BD
                    .fallbackToDestructiveMigration()
                    .addCallback(seedCallback)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        // Datos iniciales. Se ejecuta en cada apertura con INSERT OR IGNORE,
        // así también se cargan después de una migración destructiva.
        private val seedCallback = object : Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                db.execSQL(
                    "INSERT OR IGNORE INTO roles (id, rol) VALUES " +
                        "(1, 'Operador'), (2, 'Supervisor')"
                )
                db.execSQL(
                    "INSERT OR IGNORE INTO accesos (id, nombre) VALUES " +
                        "(1, 'Acceso 1'), (2, 'Acceso 2'), (3, 'Acceso 3'), (4, 'Acceso 4')"
                )
                db.execSQL(
                    "INSERT OR IGNORE INTO users (name, email, password, profileImageUri, rolId, activo) " +
                        "VALUES ('Ana Rojas Pérez', 'ana.rojas@rinconsur.cl', 'Admin1234', NULL, 2, 1)"
                )
            }
        }
    }
}
