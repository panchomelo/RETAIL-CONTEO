package cl.rinconsur.conteoaccesos.network.dto

/** Espejo del JSON de /api/registros. */
data class RegistroDto(
    val id: Int? = null,
    val accesoId: Int,
    val fechaHora: Long,
    val tipo: String,
    val sexo: String,
    val rangoEtario: String,
    val usuarioId: Int? = null,
    val creadoPor: String,
    val grupoId: String,
    val esPrincipal: Boolean = false
)

/** Espejo del JSON de /api/users. */
data class UserDto(
    val id: Int? = null,
    val name: String,
    val email: String,
    val password: String? = null,
    val profileImageUri: String? = null,
    val rolId: Int,
    val activo: Boolean = true
)

data class LoginRequestDto(
    val email: String,
    val password: String
)

/** Respuesta de /api/users/login. */
data class LoginResponseDto(
    val id: Int,
    val name: String,
    val email: String,
    val profileImageUri: String? = null,
    val rolId: Int,
    val activo: Boolean = true,
    val rolNombre: String
)

data class RolDto(
    val id: Int,
    val rol: String
)

data class AccesoDto(
    val id: Int,
    val nombre: String
)

data class ActivoRequestDto(
    val activo: Boolean
)
