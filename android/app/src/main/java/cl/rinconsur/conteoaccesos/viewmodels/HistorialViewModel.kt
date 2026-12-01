package cl.rinconsur.conteoaccesos.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.rinconsur.conteoaccesos.network.ApiResult
import cl.rinconsur.conteoaccesos.network.mensajeError
import cl.rinconsur.conteoaccesos.network.mensajeLista
import cl.rinconsur.conteoaccesos.repository.BackendRepository
import cl.rinconsur.conteoaccesos.repository.data.AppDatabase
import cl.rinconsur.conteoaccesos.repository.models.Acceso
import cl.rinconsur.conteoaccesos.repository.models.Registro
import cl.rinconsur.conteoaccesos.view.utils.Formatos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class FiltrosHistorial(
    val accesoId: Int? = null,
    val tipo: String? = null,
    val desde: Long? = null,
    val hasta: Long? = null
)

data class HistorialUiState(
    val filtros: FiltrosHistorial = FiltrosHistorial(),
    val registros: List<Registro> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
    val mensaje: String? = null
)

/**
 * Historial de ingresos. Primero vacía la cola de Room (outbox) y luego
 * consulta el listado completo al backend. Nunca usa Room como respaldo.
 */
class HistorialViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BackendRepository(
        AppDatabase.getDatabase(application).registroDao()
    )

    private val _accesos = MutableStateFlow<List<Acceso>>(emptyList())
    val accesos: StateFlow<List<Acceso>> = _accesos.asStateFlow()

    private val _registros = MutableStateFlow<List<Registro>>(emptyList())
    private val _filtros = MutableStateFlow(filtrosIniciales())
    private val _cargando = MutableStateFlow(true)
    private val _error = MutableStateFlow<String?>(null)
    private val _mensaje = MutableStateFlow<String?>(null)

    val filtros: StateFlow<FiltrosHistorial> = _filtros.asStateFlow()

    val uiState: StateFlow<HistorialUiState> =
        combine(_registros, _filtros, _cargando, _error, _mensaje) { registros, filtros, cargando, error, mensaje ->
            HistorialUiState(
                filtros = filtros,
                registros = registros.filter { coincide(it, filtros) },
                cargando = cargando,
                error = error,
                mensaje = mensaje
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            HistorialUiState(filtros = filtrosIniciales(), cargando = true)
        )

    /** Sincroniza pendientes y recarga el historial desde MySQL. */
    fun cargar() {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            _mensaje.value = null

            // Reintenta los ingresos que quedaron pendientes en Room.
            repository.sincronizarRegistros()

            if (_accesos.value.isEmpty()) {
                when (val resultado = repository.getAccesos()) {
                    is ApiResult.Ok -> _accesos.value = resultado.data
                    else -> Unit // el listado puede mostrarse igual con "Acceso N"
                }
            }

            when (val resultado = repository.getRegistros()) {
                is ApiResult.Ok -> _registros.value = resultado.data
                is ApiResult.HttpError -> _error.value = resultado.mensajeLista()
                is ApiResult.NetworkError -> _error.value = resultado.mensajeLista()
            }

            _cargando.value = false
        }
    }

    fun aplicarFiltros(accesoId: Int?, tipo: String?, desde: Long?, hasta: Long?) {
        _filtros.value = FiltrosHistorial(accesoId, tipo, desde, hasta)
    }

    fun setAcceso(accesoId: Int?) {
        _filtros.value = _filtros.value.copy(accesoId = accesoId)
    }

    fun setTipo(tipo: String?) {
        _filtros.value = _filtros.value.copy(tipo = tipo)
    }

    /** Usado por la acción "Ver" del snackbar: muestra todo el historial de ese acceso. */
    fun filtrarPorAcceso(accesoId: Int) {
        _filtros.value = FiltrosHistorial(accesoId = accesoId)
    }

    fun limpiarFiltros() {
        _filtros.value = FiltrosHistorial()
    }

    /** Elimina en el backend; la lista local solo se actualiza con 2xx. */
    fun eliminar(registro: Registro) {
        viewModelScope.launch {
            _mensaje.value = null
            when (val resultado = repository.eliminarRegistro(registro.id)) {
                is ApiResult.Ok -> {
                    _registros.value = _registros.value.filterNot { it.id == registro.id }
                }
                is ApiResult.HttpError -> _mensaje.value = resultado.mensajeError()
                is ApiResult.NetworkError -> _mensaje.value = resultado.mensajeError()
            }
        }
    }

    private fun coincide(registro: Registro, filtros: FiltrosHistorial): Boolean {
        if (filtros.accesoId != null && registro.accesoId != filtros.accesoId) return false
        if (filtros.tipo != null && registro.tipo != filtros.tipo) return false
        if (filtros.desde != null && registro.fechaHora < filtros.desde) return false
        if (filtros.hasta != null && registro.fechaHora > filtros.hasta) return false
        return true
    }

    companion object {
        /** Por defecto, los últimos 7 días (incluye hoy). */
        fun filtrosIniciales(): FiltrosHistorial {
            val hoy = LocalDate.now()
            return FiltrosHistorial(
                desde = Formatos.inicioDeDia(hoy.minusDays(6)),
                hasta = Formatos.finDeDia(hoy)
            )
        }
    }
}
