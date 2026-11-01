package cl.rinconsur.conteoaccesos.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.rinconsur.conteoaccesos.repository.data.AppDatabase
import cl.rinconsur.conteoaccesos.repository.models.Acceso
import cl.rinconsur.conteoaccesos.repository.models.Registro
import cl.rinconsur.conteoaccesos.view.utils.Formatos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
    val cargando: Boolean = true
)

class HistorialViewModel(application: Application) : AndroidViewModel(application) {

    private val registroDao = AppDatabase.getDatabase(application).registroDao()
    private val accesoDao = AppDatabase.getDatabase(application).accesoDao()

    val accesos: StateFlow<List<Acceso>> = accesoDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _filtros = MutableStateFlow(filtrosIniciales())
    val filtros: StateFlow<FiltrosHistorial> = _filtros.asStateFlow()

    val uiState: StateFlow<HistorialUiState> =
        combine(registroDao.getAll(), _filtros) { registros, filtros ->
            HistorialUiState(
                filtros = filtros,
                registros = registros.filter { coincide(it, filtros) },
                cargando = false
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            HistorialUiState(filtros = filtrosIniciales(), cargando = true)
        )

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

    fun eliminar(registro: Registro) {
        viewModelScope.launch(Dispatchers.IO) {
            registroDao.delete(registro)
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
