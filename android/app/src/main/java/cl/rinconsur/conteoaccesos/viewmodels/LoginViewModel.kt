package cl.rinconsur.conteoaccesos.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.rinconsur.conteoaccesos.network.ApiResult
import cl.rinconsur.conteoaccesos.network.toUser
import cl.rinconsur.conteoaccesos.repository.BackendRepository
import cl.rinconsur.conteoaccesos.repository.data.AppDatabase
import cl.rinconsur.conteoaccesos.repository.models.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val loggedUser: User? = null,
    val rolNombre: String? = null
)

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BackendRepository(
        AppDatabase.getDatabase(application).registroDao()
    )

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    fun login() {
        val state = _uiState.value
        when {
            state.email.isBlank() || state.password.isBlank() -> {
                _uiState.update { it.copy(error = "Ingrese email y contraseña") }
                return
            }
            !Validaciones.emailValido(state.email) -> {
                _uiState.update { it.copy(error = "Ingresa un correo válido") }
                return
            }
            !Validaciones.passwordValida(state.password) -> {
                _uiState.update { it.copy(error = "Mínimo 8 caracteres, con mayúscula y número") }
                return
            }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            delay(600) // pequeña pausa para mostrar el indicador de carga
            when (val resultado = repository.login(state.email.trim(), state.password)) {
                is ApiResult.Ok -> {
                    val data = resultado.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loggedUser = data.toUser(),
                            rolNombre = data.rolNombre,
                            password = ""
                        )
                    }
                }
                is ApiResult.HttpError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = if (resultado.code == 401) "Credenciales inválidas"
                            else resultado.message
                        )
                    }
                }
                is ApiResult.NetworkError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Sin conexión, no se pudo iniciar sesión"
                        )
                    }
                }
            }
        }
    }

    /** Mantiene la sesión sincronizada si el usuario edita su propio nombre/correo/rol. */
    fun actualizarSesion(user: User, rolNombre: String) {
        _uiState.update { it.copy(loggedUser = user, rolNombre = rolNombre) }
    }

    fun logout() {
        _uiState.value = LoginUiState()
    }
}
