package cl.rinconsur.conteoaccesos.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.rinconsur.conteoaccesos.network.ApiResult
import cl.rinconsur.conteoaccesos.network.mensajeError
import cl.rinconsur.conteoaccesos.network.mensajeLista
import cl.rinconsur.conteoaccesos.repository.BackendRepository
import cl.rinconsur.conteoaccesos.repository.data.AppDatabase
import cl.rinconsur.conteoaccesos.repository.models.Rol
import cl.rinconsur.conteoaccesos.repository.models.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Personal de la tienda. Todo se lee y escribe directamente en el backend:
 * Room ya no guarda usuarios ni roles.
 */
class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BackendRepository(
        AppDatabase.getDatabase(application).registroDao()
    )

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _roles = MutableStateFlow<List<Rol>>(emptyList())
    val roles: StateFlow<List<Rol>> = _roles.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Mensajes de error para formularios (ej: email duplicado)
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    // Selfie temporal compartida entre el registro y la pantalla de cámara
    private val _selfieTemporal = MutableStateFlow<String?>(null)
    val selfieTemporal: StateFlow<String?> = _selfieTemporal.asStateFlow()

    fun clearMessage() { _message.value = null }

    fun setSelfie(uri: String?) { _selfieTemporal.value = uri }

    fun limpiarSelfie() { _selfieTemporal.value = null }

    /** Carga el listado de personal desde el backend. */
    fun cargar() {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            if (_roles.value.isEmpty()) cargarRolesInterno()
            when (val resultado = repository.getUsers()) {
                is ApiResult.Ok -> _users.value = resultado.data
                is ApiResult.HttpError -> _error.value = resultado.mensajeLista()
                is ApiResult.NetworkError -> _error.value = resultado.mensajeLista()
            }
            _cargando.value = false
        }
    }

    /** Carga el catálogo de roles una sola vez. */
    fun cargarRoles() {
        if (_roles.value.isNotEmpty()) return
        viewModelScope.launch { cargarRolesInterno() }
    }

    private suspend fun cargarRolesInterno() {
        when (val resultado = repository.getRoles()) {
            is ApiResult.Ok -> _roles.value = resultado.data
            is ApiResult.HttpError -> _message.value = resultado.mensajeError()
            is ApiResult.NetworkError -> _message.value = resultado.mensajeError()
        }
    }

    /** Consulta un usuario puntual directamente al backend. */
    suspend fun getUser(id: Int): User? =
        when (val resultado = repository.getUser(id)) {
            is ApiResult.Ok -> resultado.data
            else -> {
                _message.value = resultado.mensajeError()
                null
            }
        }

    /**
     * CREATE (id = 0) o UPDATE (id > 0).
     * En creación la selfie y la contraseña son obligatorias; en edición la
     * contraseña es opcional (null conserva la actual).
     */
    fun saveUser(
        id: Int,
        name: String,
        email: String,
        password: String?,
        imageUri: String?,
        rolId: Int,
        activo: Boolean,
        onSuccess: (User) -> Unit
    ) {
        val nombre = name.trim()
        val correo = email.trim()
        val esNuevo = id == 0

        if (!Validaciones.esSoloLetras(nombre)) {
            _message.value = "El nombre solo puede contener letras y un espacio entre palabras (sin números ni símbolos)"
            return
        }
        if (!Validaciones.emailValido(correo)) {
            _message.value = "Ingresa un correo válido"
            return
        }
        if (esNuevo) {
            if (password.isNullOrBlank() || !Validaciones.passwordValida(password)) {
                _message.value = "La contraseña debe tener mínimo 8 caracteres, con mayúscula y número"
                return
            }
            if (imageUri == null) {
                _message.value = "La selfie es obligatoria para crear la cuenta"
                return
            }
        } else if (!password.isNullOrBlank() && !Validaciones.passwordValida(password)) {
            _message.value = "La contraseña debe tener mínimo 8 caracteres, con mayúscula y número"
            return
        }

        viewModelScope.launch {
            _message.value = null
            val user = User(
                id = id,
                name = nombre,
                email = correo,
                password = password.orEmpty(),
                profileImageUri = imageUri,
                rolId = rolId,
                activo = activo
            )
            val resultado = if (esNuevo) {
                repository.crearUsuario(user)
            } else {
                repository.actualizarUsuario(
                    user = user,
                    password = password?.takeIf { it.isNotBlank() }
                )
            }
            when (resultado) {
                is ApiResult.Ok -> {
                    val guardado = resultado.data
                    _users.value = if (esNuevo) {
                        (_users.value + guardado).sortedBy { it.name.lowercase() }
                    } else {
                        _users.value.map { if (it.id == guardado.id) guardado else it }
                    }
                    onSuccess(guardado)
                }
                is ApiResult.HttpError -> _message.value = resultado.mensajeError()
                is ApiResult.NetworkError -> _message.value = resultado.mensajeError()
            }
        }
    }

    /** Activar / desactivar cuenta contra el backend. */
    fun setActivo(user: User, activo: Boolean) {
        viewModelScope.launch {
            when (val resultado = repository.setActivo(user.id, activo)) {
                is ApiResult.Ok -> {
                    val actualizado = resultado.data
                    _users.value = _users.value.map {
                        if (it.id == actualizado.id) actualizado else it
                    }
                }
                is ApiResult.HttpError -> _message.value = resultado.mensajeError()
                is ApiResult.NetworkError -> _message.value = resultado.mensajeError()
            }
        }
    }

    /** DELETE en el backend. Los registros históricos conservan el nombre. */
    fun deleteUser(user: User, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            when (val resultado = repository.eliminarUsuario(user.id)) {
                is ApiResult.Ok -> {
                    _users.value = _users.value.filterNot { it.id == user.id }
                    onSuccess()
                }
                is ApiResult.HttpError -> _message.value = resultado.mensajeError()
                is ApiResult.NetworkError -> _message.value = resultado.mensajeError()
            }
        }
    }
}
