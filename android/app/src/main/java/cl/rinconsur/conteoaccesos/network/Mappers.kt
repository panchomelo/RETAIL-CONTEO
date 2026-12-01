package cl.rinconsur.conteoaccesos.network

import cl.rinconsur.conteoaccesos.network.dto.AccesoDto
import cl.rinconsur.conteoaccesos.network.dto.LoginResponseDto
import cl.rinconsur.conteoaccesos.network.dto.RegistroDto
import cl.rinconsur.conteoaccesos.network.dto.RolDto
import cl.rinconsur.conteoaccesos.network.dto.UserDto
import cl.rinconsur.conteoaccesos.repository.models.Acceso
import cl.rinconsur.conteoaccesos.repository.models.Registro
import cl.rinconsur.conteoaccesos.repository.models.Rol
import cl.rinconsur.conteoaccesos.repository.models.User

fun Registro.toDto(id: Int? = this.id): RegistroDto = RegistroDto(
    id = id,
    accesoId = accesoId,
    fechaHora = fechaHora,
    tipo = tipo,
    sexo = sexo,
    rangoEtario = rangoEtario,
    usuarioId = usuarioId,
    creadoPor = creadoPor,
    grupoId = grupoId,
    esPrincipal = esPrincipal
)

fun RegistroDto.toRegistro(): Registro = Registro(
    id = id ?: 0,
    accesoId = accesoId,
    fechaHora = fechaHora,
    tipo = tipo,
    sexo = sexo,
    rangoEtario = rangoEtario,
    usuarioId = usuarioId,
    creadoPor = creadoPor,
    grupoId = grupoId,
    esPrincipal = esPrincipal
)

fun User.toDto(id: Int? = this.id, password: String? = null): UserDto = UserDto(
    id = id,
    name = name,
    email = email,
    password = password,
    profileImageUri = profileImageUri,
    rolId = rolId,
    activo = activo
)

fun UserDto.toUser(): User = User(
    id = id ?: 0,
    name = name,
    email = email,
    password = password ?: "",
    profileImageUri = profileImageUri,
    rolId = rolId,
    activo = activo
)

fun LoginResponseDto.toUser(): User = User(
    id = id,
    name = name,
    email = email,
    password = "",
    profileImageUri = profileImageUri,
    rolId = rolId,
    activo = activo
)

fun RolDto.toRol(): Rol = Rol(id = id, rol = rol)

fun AccesoDto.toAcceso(): Acceso = Acceso(id = id, nombre = nombre)
