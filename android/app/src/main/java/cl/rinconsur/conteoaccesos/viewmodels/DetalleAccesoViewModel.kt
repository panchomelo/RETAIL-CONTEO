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

data class DiaResumen(
    val etiqueta: String,
    val transito: Int,
    val compra: Int
)

data class RangoResumen(
    val rango: String,
    val cantidad: Int,
    val porcentaje: Int
)

data class DetalleAccesoUiState(
    val accesoId: Int = 0,
    val nombreAcceso: String = "",
    val periodo: Periodo = Periodo.SEMANA,
    val cargando: Boolean = true,
    val total: Int = 0,
    val transito: Int = 0,
    val compra: Int = 0,
    val porDia: List<DiaResumen> = emptyList(),
    val mujer: Int = 0,
    val hombre: Int = 0,
    val porRango: List<RangoResumen> = emptyList(),
    val error: String? = null
)

/**
 * Detalle de un acceso. Consulta registros y accesos al backend y calcula
 * los agregados en memoria; no usa Room como caché.
 */
class DetalleAccesoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BackendRepository(
        AppDatabase.getDatabase(application).registroDao()
    )

    private val _registros = MutableStateFlow<List<Registro>>(emptyList())
    private val _accesos = MutableStateFlow<List<Acceso>>(emptyList())
    private val _accesoId = MutableStateFlow(0)
    private val _periodo = MutableStateFlow(Periodo.SEMANA)
    private val _cargando = MutableStateFlow(true)
    private val _error = MutableStateFlow<String?>(null)

    val periodo: StateFlow<Periodo> = _periodo.asStateFlow()

    private val baseState = combine(_registros, _accesos, _accesoId, _periodo, _cargando) {
            registros, accesos, accesoId, periodo, cargando ->
        val (desde, hasta) = DashboardViewModel.rango(periodo)
        val delAcceso = registros.filter {
            it.accesoId == accesoId && it.fechaHora in desde..hasta
        }
        val transito = delAcceso.filter { it.tipo == Registro.TIPO_TRANSITO }

        // El gráfico siempre muestra la semana actual (L a D), como el mockup.
        val porDia = Formatos.diasSemanaActual().map { dia ->
            val inicio = Formatos.inicioDeDia(dia)
            val fin = Formatos.finDeDia(dia)
            val delDia = delAcceso.filter { it.fechaHora in inicio..fin }
            DiaResumen(
                etiqueta = Formatos.nombreDiaCorto(dia),
                transito = delDia.count { it.tipo == Registro.TIPO_TRANSITO },
                compra = delDia.count { it.tipo == Registro.TIPO_COMPRA }
            )
        }

        val porRango = Registro.RANGOS_ETARIOS.map { rango ->
            val cantidad = transito.count { it.rangoEtario == rango }
            RangoResumen(rango, cantidad, Formatos.porcentaje(cantidad, transito.size))
        }

        DetalleAccesoUiState(
            accesoId = accesoId,
            nombreAcceso = accesos.firstOrNull { it.id == accesoId }?.nombre ?: "Acceso $accesoId",
            periodo = periodo,
            cargando = cargando,
            total = delAcceso.size,
            transito = transito.size,
            compra = delAcceso.count { it.tipo == Registro.TIPO_COMPRA },
            porDia = porDia,
            mujer = transito.count { it.sexo == Registro.SEXO_MUJER },
            hombre = transito.count { it.sexo == Registro.SEXO_HOMBRE },
            porRango = porRango
        )
    }

    val uiState: StateFlow<DetalleAccesoUiState> =
        combine(baseState, _error) { estado, error -> estado.copy(error = error) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                DetalleAccesoUiState()
            )

    /** Sincroniza pendientes y recarga accesos + registros desde MySQL. */
    fun cargar(accesoId: Int) {
        _accesoId.value = accesoId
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
}
