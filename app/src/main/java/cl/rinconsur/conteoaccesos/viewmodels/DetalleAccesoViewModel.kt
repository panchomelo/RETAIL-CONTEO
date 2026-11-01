package cl.rinconsur.conteoaccesos.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.rinconsur.conteoaccesos.repository.data.AppDatabase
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
    val porRango: List<RangoResumen> = emptyList()
)

class DetalleAccesoViewModel(application: Application) : AndroidViewModel(application) {

    private val registroDao = AppDatabase.getDatabase(application).registroDao()
    private val accesoDao = AppDatabase.getDatabase(application).accesoDao()

    private val _accesoId = MutableStateFlow(0)
    private val _periodo = MutableStateFlow(Periodo.SEMANA)
    private val _nombreAcceso = MutableStateFlow("")
    val periodo: StateFlow<Periodo> = _periodo.asStateFlow()

    val uiState: StateFlow<DetalleAccesoUiState> =
        combine(registroDao.getAll(), _accesoId, _periodo, _nombreAcceso) { registros, accesoId, periodo, nombre ->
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
                nombreAcceso = nombre,
                periodo = periodo,
                cargando = false,
                total = delAcceso.size,
                transito = transito.size,
                compra = delAcceso.count { it.tipo == Registro.TIPO_COMPRA },
                porDia = porDia,
                mujer = transito.count { it.sexo == Registro.SEXO_MUJER },
                hombre = transito.count { it.sexo == Registro.SEXO_HOMBRE },
                porRango = porRango
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DetalleAccesoUiState()
        )

    fun cargar(accesoId: Int) {
        _accesoId.value = accesoId
        viewModelScope.launch {
            _nombreAcceso.value = withContext(Dispatchers.IO) {
                accesoDao.getById(accesoId)?.nombre ?: "Acceso $accesoId"
            }
        }
    }

    fun setPeriodo(periodo: Periodo) {
        _periodo.value = periodo
    }
}
