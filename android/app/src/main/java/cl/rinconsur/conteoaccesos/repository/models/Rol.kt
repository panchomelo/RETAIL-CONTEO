package cl.rinconsur.conteoaccesos.repository.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Rol del personal: Operador o Supervisor.
 * Los roles son fijos: no existe pantalla para agregarlos, renombrarlos ni eliminarlos.
 */
@Entity(
    tableName = "roles",
    indices = [Index(value = ["rol"], unique = true)]
)
data class Rol(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "rol") val rol: String
) {
    companion object {
        const val OPERADOR_ID = 1
        const val SUPERVISOR_ID = 2
    }
}
