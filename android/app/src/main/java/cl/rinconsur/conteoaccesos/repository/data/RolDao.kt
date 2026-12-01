package cl.rinconsur.conteoaccesos.repository.data

import androidx.room.Dao
import androidx.room.Query
import cl.rinconsur.conteoaccesos.repository.models.Rol
import kotlinx.coroutines.flow.Flow

@Dao
interface RolDao {
    // Catálogo fijo: solo lectura. No hay CRUD de roles en la app.
    @Query("SELECT * FROM roles ORDER BY id ASC")
    fun getAll(): Flow<List<Rol>>

    @Query("SELECT * FROM roles WHERE id = :id")
    suspend fun getById(id: Int): Rol?
}
