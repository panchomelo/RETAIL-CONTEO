package cl.rinconsur.conteoaccesos.repository.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import cl.rinconsur.conteoaccesos.repository.models.Acceso
import cl.rinconsur.conteoaccesos.repository.models.Registro
import cl.rinconsur.conteoaccesos.repository.models.Rol
import cl.rinconsur.conteoaccesos.repository.models.User

@Database(
    entities = [Rol::class, User::class, Acceso::class, Registro::class],
    version = 2,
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
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
