package cl.rinconsur.conteoaccesos.repository.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Usuario del personal de la tienda.
 * - rolId: FK a roles (Operador / Supervisor).
 * - activo: un usuario inactivo no puede iniciar sesión.
 * - profileImageUri: ruta local de la selfie tomada en el registro.
 */
@Entity(
    tableName = "users",
    foreignKeys = [
        ForeignKey(
            entity = Rol::class,
            parentColumns = ["id"],
            childColumns = ["rolId"],
            onDelete = ForeignKey.RESTRICT,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["rolId"])
    ]
)
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val password: String,                // Solo para fines académicos (sin hash)
    val profileImageUri: String? = null, // Ruta local de la selfie
    val rolId: Int,                      // FK -> roles.id
    val activo: Boolean = true
)
