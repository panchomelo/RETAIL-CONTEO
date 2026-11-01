package cl.rinconsur.conteoaccesos.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
    val accesos: List<ResumenAcceso> = emptyList()
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val registroDao = AppDatabase.getDatabase(application).registroDao()
    private val accesoDao = AppDatabase.getDatabase(application).accesoDao()

    private val _periodo = MutableStateFlow(Periodo.HOY)
    val periodo: StateFlow<Periodo> = _periodo.asStateFlow()

    val uiState: StateFlow<DashboardUiState> =
        combine(registroDao.getAll(), accesoDao.getAll(), _periodo) { registros, accesos, periodo ->
            val (desde, hasta) = rango(periodo)
            val delPeriodo = registros.filter { it.fechaHora in desde..hasta }
            DashboardUiState(
                periodo = periodo,
                cargando = false,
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
                }
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DashboardUiState()
        )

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
