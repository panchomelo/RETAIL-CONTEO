package cl.rinconsur.conteoaccesos.repository.data

import androidx.room.Dao
import androidx.room.Query
import cl.rinconsur.conteoaccesos.repository.models.Acceso
import kotlinx.coroutines.flow.Flow

@Dao
interface AccesoDao {
    // Catálogo fijo: solo lectura.
    @Query("SELECT * FROM accesos ORDER BY id ASC")
    fun getAll(): Flow<List<Acceso>>

    @Query("SELECT * FROM accesos WHERE id = :id")
    suspend fun getById(id: Int): Acceso?
}
