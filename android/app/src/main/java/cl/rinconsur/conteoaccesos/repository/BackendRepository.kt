package cl.rinconsur.conteoaccesos.repository

import cl.rinconsur.conteoaccesos.network.ApiResult
import cl.rinconsur.conteoaccesos.network.ApiService
import cl.rinconsur.conteoaccesos.network.RetrofitClient
import cl.rinconsur.conteoaccesos.network.dto.ActivoRequestDto
import cl.rinconsur.conteoaccesos.network.dto.LoginRequestDto
import cl.rinconsur.conteoaccesos.network.dto.LoginResponseDto
import cl.rinconsur.conteoaccesos.network.safeApiCall
import cl.rinconsur.conteoaccesos.network.safeDeleteCall
import cl.rinconsur.conteoaccesos.network.toAcceso
import cl.rinconsur.conteoaccesos.network.toDto
import cl.rinconsur.conteoaccesos.network.toRegistro
import cl.rinconsur.conteoaccesos.network.toRol
import cl.rinconsur.conteoaccesos.network.toUser
import cl.rinconsur.conteoaccesos.repository.data.RegistroDao
import cl.rinconsur.conteoaccesos.repository.models.Acceso
import cl.rinconsur.conteoaccesos.repository.models.Registro
import cl.rinconsur.conteoaccesos.repository.models.Rol
import cl.rinconsur.conteoaccesos.repository.models.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Punto único de acceso al backend y a la cola de ingresos de Room.
 * Room solo contiene ingresos pendientes; MySQL es la fuente de verdad.
 */
class BackendRepository(
    private val registroDao: RegistroDao,
    private val api: ApiService = RetrofitClient.api
) {

    data class SyncResult(
        val total: Int,
        val enviados: Int,
        val fallidos: Int
    )

    /**
     * Lee la cola de Room, hace POST uno por uno y borra cada fila solo si
     * la respuesta es 2xx. Si falla, la fila se queda para reintentar.
     */
    suspend fun sincronizarRegistros(): SyncResult = syncMutex.withLock {
        withContext(Dispatchers.IO) {
            val pendientes = registroDao.getAllOnce()
            var enviados = 0
            var fallidos = 0

            for (registro in pendientes) {
                val resultado = safeApiCall("SYNC") {
                    api.crearRegistro(registro.toDto(id = null))
                }
                if (resultado is ApiResult.Ok) {
                    registroDao.delete(registro)
                    enviados++
                } else {
                    fallidos++
                }
            }

            SyncResult(pendientes.size, enviados, fallidos)
        }
    }

    // -------------------- Registros --------------------

    suspend fun getRegistros(): ApiResult<List<Registro>> =
        when (val resultado = safeApiCall("REGISTROS") { api.getRegistros() }) {
            is ApiResult.Ok -> ApiResult.Ok(resultado.data.map { it.toRegistro() })
            is ApiResult.HttpError -> resultado
            is ApiResult.NetworkError -> resultado
        }

    suspend fun getRegistro(id: Int): ApiResult<Registro> =
        when (val resultado = safeApiCall("REGISTROS") { api.getRegistro(id) }) {
            is ApiResult.Ok -> ApiResult.Ok(resultado.data.toRegistro())
            is ApiResult.HttpError -> resultado
            is ApiResult.NetworkError -> resultado
        }

    suspend fun actualizarRegistro(registro: Registro): ApiResult<Registro> =
        when (val resultado = safeApiCall("REGISTROS") {
            api.actualizarRegistro(registro.id, registro.toDto())
        }) {
            is ApiResult.Ok -> ApiResult.Ok(resultado.data.toRegistro())
            is ApiResult.HttpError -> resultado
            is ApiResult.NetworkError -> resultado
        }

    suspend fun eliminarRegistro(id: Int): ApiResult<Unit> =
        safeDeleteCall("REGISTROS") { api.eliminarRegistro(id) }

    // -------------------- Usuarios --------------------

    suspend fun getUsers(): ApiResult<List<User>> =
        when (val resultado = safeApiCall("USUARIOS") { api.getUsers() }) {
            is ApiResult.Ok -> ApiResult.Ok(resultado.data.map { it.toUser() })
            is ApiResult.HttpError -> resultado
            is ApiResult.NetworkError -> resultado
        }

    suspend fun getUser(id: Int): ApiResult<User> =
        when (val resultado = safeApiCall("USUARIOS") { api.getUser(id) }) {
            is ApiResult.Ok -> ApiResult.Ok(resultado.data.toUser())
            is ApiResult.HttpError -> resultado
            is ApiResult.NetworkError -> resultado
        }

    suspend fun crearUsuario(user: User): ApiResult<User> =
        when (val resultado = safeApiCall("USUARIOS") {
            api.crearUsuario(user.toDto(id = null, password = user.password))
        }) {
            is ApiResult.Ok -> ApiResult.Ok(resultado.data.toUser())
            is ApiResult.HttpError -> resultado
            is ApiResult.NetworkError -> resultado
        }

    suspend fun actualizarUsuario(user: User, password: String? = null): ApiResult<User> =
        when (val resultado = safeApiCall("USUARIOS") {
            api.actualizarUsuario(user.id, user.toDto(password = password))
        }) {
            is ApiResult.Ok -> ApiResult.Ok(resultado.data.toUser())
            is ApiResult.HttpError -> resultado
            is ApiResult.NetworkError -> resultado
        }

    suspend fun eliminarUsuario(id: Int): ApiResult<Unit> =
        safeDeleteCall("USUARIOS") { api.eliminarUsuario(id) }

    suspend fun setActivo(id: Int, activo: Boolean): ApiResult<User> =
        when (val resultado = safeApiCall("USUARIOS") {
            api.cambiarActivo(id, ActivoRequestDto(activo))
        }) {
            is ApiResult.Ok -> ApiResult.Ok(resultado.data.toUser())
            is ApiResult.HttpError -> resultado
            is ApiResult.NetworkError -> resultado
        }

    suspend fun login(email: String, password: String): ApiResult<LoginResponseDto> =
        safeApiCall("LOGIN") { api.login(LoginRequestDto(email, password)) }

    // -------------------- Catálogos --------------------

    suspend fun getRoles(): ApiResult<List<Rol>> =
        when (val resultado = safeApiCall("ROLES") { api.getRoles() }) {
            is ApiResult.Ok -> ApiResult.Ok(resultado.data.map { it.toRol() })
            is ApiResult.HttpError -> resultado
            is ApiResult.NetworkError -> resultado
        }

    suspend fun getAccesos(): ApiResult<List<Acceso>> =
        when (val resultado = safeApiCall("ACCESOS") { api.getAccesos() }) {
            is ApiResult.Ok -> ApiResult.Ok(resultado.data.map { it.toAcceso() })
            is ApiResult.HttpError -> resultado
            is ApiResult.NetworkError -> resultado
        }

    companion object {
        /** Evita que dos sincronizaciones simultáneas dupliquen POSTs. */
        private val syncMutex = Mutex()
    }
}
