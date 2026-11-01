package cl.rinconsur.conteoaccesos.repository.models

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Acceso físico de la tienda (Acceso 1 a Acceso 4).
 * Catálogo fijo, sin pantalla de administración.
 */
@Entity(tableName = "accesos")
data class Acceso(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String
)
