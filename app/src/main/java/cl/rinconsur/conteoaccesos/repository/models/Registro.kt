package cl.rinconsur.conteoaccesos.repository.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Un ingreso corresponde a UNA persona.
 * Cuando se registra un principal con acompañantes, todas las filas comparten
 * el mismo grupoId y solo la primera lleva esPrincipal = true.
 */
@Entity(
    tableName = "registros",
    foreignKeys = [
        ForeignKey(
            entity = Acceso::class,
            parentColumns = ["id"],
            childColumns = ["accesoId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["accesoId"]),
        Index(value = ["usuarioId"]),
        Index(value = ["fechaHora"]),
        Index(value = ["grupoId"])
    ]
)
data class Registro(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val accesoId: Int,
    val fechaHora: Long,
    val tipo: String,
    val sexo: String,
    val rangoEtario: String,
    val usuarioId: Int? = null,
    val creadoPor: String,     // Nombre del usuario que creó el registro (se conserva al eliminarlo)
    val grupoId: String,       // UUID compartido por principal y acompañantes
    val esPrincipal: Boolean = false
) {
    companion object {
        const val TIPO_TRANSITO = "Tránsito"
        const val TIPO_COMPRA = "Compra"

        const val SEXO_MUJER = "Mujer"
        const val SEXO_HOMBRE = "Hombre"

        val RANGOS_ETARIOS = listOf("0-12", "13-17", "18-29", "30-44", "45-59", "60+")
    }
}
