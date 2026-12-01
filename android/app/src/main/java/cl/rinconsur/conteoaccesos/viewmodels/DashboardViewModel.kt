package cl.rinconsur.conteoaccesos.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.rinconsur.conteoaccesos.network.ApiResult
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

enum class Periodo(val etiqueta: String, val descripcion: String) {
    HOY("Hoy", "hoy"),
    SEMANA("Semana", "en la semana"),
    MES("Mes", "en el mes")
}

data class ResumenAcceso(
    val acceso: Acceso,
    val total: Int,
    val transito: Int,
    val compra: Int
)

data class DashboardUiState(
    val periodo: Periodo = Periodo.HOY,
    val cargando: Boolean = true,
    val total: Int = 0,
    val transito: Int = 0,
    val compra: Int = 0,
    val accesos: List<ResumenAcceso> = emptyList(),
    val error: String? = null
)

/**
 * Resumen del dashboard. Al abrirse vacía la cola de ingresos pendientes y
 * luego consulta los registros y accesos al backend.
 */
class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BackendRepository(
        AppDatabase.getDatabase(application).registroDao()
    )

    private val _registros = MutableStateFlow<List<Registro>>(emptyList())
    private val _accesos = MutableStateFlow<List<Acceso>>(emptyList())
    private val _periodo = MutableStateFlow(Periodo.HOY)
    private val _cargando = MutableStateFlow(true)
    private val _error = MutableStateFlow<String?>(null)

    val periodo: StateFlow<Periodo> = _periodo.asStateFlow()

    val uiState: StateFlow<DashboardUiState> =
        combine(_registros, _accesos, _periodo, _cargando, _error) { registros, accesos, periodo, cargando, error ->
            val (desde, hasta) = rango(periodo)
            val delPeriodo = registros.filter { it.fechaHora in desde..hasta }
            DashboardUiState(
                periodo = periodo,
                cargando = cargando,
                total = delPeriodo.size,
                transito = delPeriodo.count { it.tipo == Registro.TIPO_TRANSITO },
                compra = delPeriodo.count { it.tipo == Registro.TIPO_COMPRA },
                accesos = accesos.map { acceso ->
                    val propios = delPeriodo.filter { it.accesoId == acceso.id }
                    ResumenAcceso(
                        acceso = acceso,
                        total = propios.size,
                        transito = propios.count { it.tipo == Registro.TIPO_TRANSITO },
                        compra = propios.count { it.tipo == Registro.TIPO_COMPRA }
                    )
                },
                error = error
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DashboardUiState()
        )

    /** Sincroniza pendientes y recarga el resumen desde MySQL. */
    fun cargar() {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null

            repository.sincronizarRegistros()

            when (val resultado = repository.getAccesos()) {
                is ApiResult.Ok -> _accesos.value = resultado.data
                is ApiResult.HttpError -> _error.value = resultado.mensajeLista()
                is ApiResult.NetworkError -> _error.value = resultado.mensajeLista()
            }

            when (val resultado = repository.getRegistros()) {
                is ApiResult.Ok -> _registros.value = resultado.data
                is ApiResult.HttpError -> if (_error.value == null) _error.value = resultado.mensajeLista()
                is ApiResult.NetworkError -> if (_error.value == null) _error.value = resultado.mensajeLista()
            }

            _cargando.value = false
        }
    }

    fun setPeriodo(periodo: Periodo) {
        _periodo.value = periodo
    }

    companion object {
        fun rango(periodo: Periodo): Pair<Long, Long> {
            val hoy = System.currentTimeMillis()
            return when (periodo) {
                Periodo.HOY -> Formatos.inicioDelDia(hoy) to Formatos.finDelDia(hoy)
                Periodo.SEMANA -> Formatos.inicioSemanaActual() to Formatos.finSemanaActual()
                Periodo.MES -> Formatos.inicioMesActual() to Formatos.finMesActual()
            }
        }
    }
}
