package cl.rinconsur.conteoaccesos.viewmodels

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.rinconsur.conteoaccesos.repository.data.AppDatabase
import cl.rinconsur.conteoaccesos.repository.models.Rol
import cl.rinconsur.conteoaccesos.repository.models.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val userDao = AppDatabase.getDatabase(application).userDao()
    private val rolDao = AppDatabase.getDatabase(application).rolDao()

    // READ
    val users: StateFlow<List<User>> = userDao.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Catálogo fijo de roles para el desplegable
    val roles: StateFlow<List<Rol>> = rolDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Mensajes de error para la vista (ej: email duplicado)
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    // Selfie temporal compartida entre el registro y la pantalla de cámara
    private val _selfieTemporal = MutableStateFlow<String?>(null)
    val selfieTemporal: StateFlow<String?> = _selfieTemporal.asStateFlow()

    fun clearMessage() { _message.value = null }

    fun setSelfie(uri: String?) { _selfieTemporal.value = uri }

    fun limpiarSelfie() { _selfieTemporal.value = null }

    suspend fun getUser(id: Int): User? = withContext(Dispatchers.IO) {
        userDao.getUserById(id)
    }

    /**
     * CREATE (id = 0) o UPDATE (id > 0).
     * La selfie es obligatoria solo al crear la cuenta.
     * onSuccess devuelve el usuario guardado (ya con su id).
     */
    fun saveUser(
        id: Int,
        name: String,
        email: String,
        password: String,
        imageUri: String?,
        rolId: Int,
        activo: Boolean,
        onSuccess: (User) -> Unit
    ) {
        val nombre = name.trim()
        val correo = email.trim()

        if (!Validaciones.esSoloLetras(nombre)) {
            _message.value = "El nombre solo puede contener letras y un espacio entre palabras (sin números ni símbolos)"
            return
        }
        if (!Validaciones.emailValido(correo)) {
            _message.value = "Ingresa un correo válido"
            return
        }
        if (!Validaciones.passwordValida(password)) {
            _message.value = "La contraseña debe tener mínimo 8 caracteres, con mayúscula y número"
            return
        }
        if (id == 0 && imageUri == null) {
            _message.value = "La selfie es obligatoria para crear la cuenta"
            return
        }

        viewModelScope.launch {
            try {
                val user = User(
                    id = id,
                    name = nombre,
                    email = correo,
                    password = password,
                    profileImageUri = imageUri,
                    rolId = rolId,
                    activo = activo
                )
                val guardado = withContext(Dispatchers.IO) {
                    if (id == 0) {
                        val nuevoId = userDao.insertUser(user).toInt()
                        user.copy(id = nuevoId)
                    } else {
                        userDao.updateUser(user)
                        user
                    }
                }
                _message.value = null
                onSuccess(guardado)
            } catch (e: SQLiteConstraintException) {
                _message.value = "Ya existe un usuario con el email $correo"
            }
        }
    }

    // Activar / desactivar cuenta
    fun setActivo(user: User, activo: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            userDao.setActivo(user.id, activo)
        }
    }

    // DELETE (los registros históricos conservan el nombre en creadoPor)
    fun deleteUser(user: User) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { userDao.deleteUser(user) }
            } catch (e: SQLiteConstraintException) {
                _message.value = "No se pudo eliminar a ${user.name}"
            }
        }
    }
}
