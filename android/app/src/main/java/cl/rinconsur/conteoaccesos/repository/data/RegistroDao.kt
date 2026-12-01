package cl.rinconsur.conteoaccesos.repository.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cl.rinconsur.conteoaccesos.repository.models.Registro
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroDao {
    // READ (reactivo con Flow)
    @Query("SELECT * FROM registros ORDER BY fechaHora DESC, id ASC")
    fun getAll(): Flow<List<Registro>>

    @Query("SELECT * FROM registros WHERE id = :id")
    suspend fun getById(id: Int): Registro?

    /** Lectura puntual de la cola de pendientes para sincronizar con el backend. */
    @Query("SELECT * FROM registros ORDER BY id ASC")
    suspend fun getAllOnce(): List<Registro>

    // CREATE
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(registro: Registro): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(registros: List<Registro>): List<Long>

    // UPDATE
    @Update
    suspend fun update(registro: Registro)

    // DELETE
    @Delete
    suspend fun delete(registro: Registro)
}
