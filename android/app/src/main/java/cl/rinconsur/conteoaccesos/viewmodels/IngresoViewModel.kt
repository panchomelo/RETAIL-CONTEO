package cl.rinconsur.conteoaccesos.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.rinconsur.conteoaccesos.network.ApiResult
import cl.rinconsur.conteoaccesos.network.mensajeError
import cl.rinconsur.conteoaccesos.repository.BackendRepository
import cl.rinconsur.conteoaccesos.repository.data.AppDatabase
import cl.rinconsur.conteoaccesos.repository.models.Acceso
import cl.rinconsur.conteoaccesos.repository.models.Registro
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/** Una persona dentro de un ingreso (principal o acompañante). */
data class PersonaIngreso(
    val tipo: String,
    val sexo: String,
    val rangoEtario: String
)

/** Borrador compartido entre la pantalla de ingreso y la de acompañantes. */
data class BorradorIngreso(
    val accesoId: Int = 1,
    val fechaHora: Long = System.currentTimeMillis(),
    val personas: List<PersonaIngreso> = emptyList()
)

class IngresoViewModel(application: Application) : AndroidViewModel(application) {

    private val registroDao = AppDatabase.getDatabase(application).registroDao()
    private val repository = BackendRepository(registroDao)

    private val _accesos = MutableStateFlow<List<Acceso>>(emptyList())
    val accesos: StateFlow<List<Acceso>> = _accesos.asStateFlow()

    private val _draft = MutableStateFlow<BorradorIngreso?>(null)
    val draft: StateFlow<BorradorIngreso?> = _draft.asStateFlow()

    // Acceso del último registro guardado: dispara el snackbar del dashboard
    private val _ultimoGuardado = MutableStateFlow<Int?>(null)
    val ultimoGuardado: StateFlow<Int?> = _ultimoGuardado.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun clearMessage() { _message.value = null }

    fun clearUltimoGuardado() { _ultimoGuardado.value = null }

    fun reset() {
        _draft.value = null
        _message.value = null
    }

    /** Catálogo de accesos desde el backend. */
    fun cargarAccesos() {
        if (_accesos.value.isNotEmpty()) return
        viewModelScope.launch {
            when (val resultado = repository.getAccesos()) {
                is ApiResult.Ok -> _accesos.value = resultado.data
                is ApiResult.HttpError -> _message.value = resultado.mensajeError()
                is ApiResult.NetworkError -> _message.value = resultado.mensajeError()
            }
        }
    }

    /**
     * Prepara el borrador para la pantalla de acompañantes.
     * Si se vuelve a entrar con el mismo acceso y la misma fecha, se conservan
     * los acompañantes ya agregados y solo se actualiza el principal.
     */
    fun prepararAcompanantes(
        accesoId: Int,
        fechaHora: Long,
        tipo: String,
        sexo: String,
        rangoEtario: String
    ) {
        val principal = PersonaIngreso(tipo, sexo, rangoEtario)
        val actual = _draft.value
        val personas = if (actual != null && actual.accesoId == accesoId && actual.fechaHora == fechaHora) {
            listOf(principal) + actual.personas.drop(1)
        } else {
            listOf(principal)
        }
        _draft.value = BorradorIngreso(accesoId, fechaHora, personas)
    }

    fun agregarPersona(tipo: String, sexo: String, rangoEtario: String) {
        val actual = _draft.value ?: return
        _draft.value = actual.copy(personas = actual.personas + PersonaIngreso(tipo, sexo, rangoEtario))
    }

    fun quitarPersona(index: Int) {
        val actual = _draft.value ?: return
        if (index !in actual.personas.indices) return
        _draft.value = actual.copy(
            personas = actual.personas.filterIndexed { i, _ -> i != index }
        )
    }

    /** Guarda solo la persona principal (sin acompañantes). */
    fun crear(
        accesoId: Int,
        fechaHora: Long,
        tipo: String,
        sexo: String,
        rangoEtario: String,
        usuarioId: Int?,
        creadoPor: String,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            val registro = Registro(
                accesoId = accesoId,
                fechaHora = fechaHora,
                tipo = tipo,
                sexo = sexo,
                rangoEtario = rangoEtario,
                usuarioId = usuarioId,
                creadoPor = creadoPor,
                grupoId = UUID.randomUUID().toString(),
                esPrincipal = true
            )
            withContext(Dispatchers.IO) { registroDao.insert(registro) }
            // Outbox: intenta enviar de inmediato. Si falla, queda en Room.
            repository.sincronizarRegistros()
            _ultimoGuardado.value = accesoId
            _draft.value = null
            onSaved()
        }
    }

    /** Guarda el principal + acompañantes como filas separadas del mismo grupo. */
    fun guardarGrupo(usuarioId: Int?, creadoPor: String, onSaved: () -> Unit) {
        val borrador = _draft.value ?: return
        if (borrador.personas.isEmpty()) {
            _message.value = "Agrega al menos una persona"
            return
        }
        viewModelScope.launch {
            val grupoId = UUID.randomUUID().toString()
            val registros = borrador.personas.mapIndexed { index, persona ->
                Registro(
                    accesoId = borrador.accesoId,
                    fechaHora = borrador.fechaHora,
                    tipo = persona.tipo,
                    sexo = persona.sexo,
                    rangoEtario = persona.rangoEtario,
                    usuarioId = usuarioId,
                    creadoPor = creadoPor,
                    grupoId = grupoId,
                    esPrincipal = index == 0
                )
            }
            withContext(Dispatchers.IO) { registroDao.insertAll(registros) }
            // Outbox: intenta enviar de inmediato. Si falla, queda en Room.
            repository.sincronizarRegistros()
            _ultimoGuardado.value = borrador.accesoId
            _draft.value = null
            onSaved()
        }
    }

    /** Lee un ingreso desde el backend (pantalla de edición). */
    suspend fun getRegistro(id: Int): Registro? =
        when (val resultado = repository.getRegistro(id)) {
            is ApiResult.Ok -> resultado.data
            else -> {
                _message.value = resultado.mensajeError()
                null
            }
        }

    /** Actualiza una sola persona directamente en el backend. */
    fun actualizar(
        original: Registro,
        accesoId: Int,
        tipo: String,
        sexo: String,
        rangoEtario: String,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            val actualizado = original.copy(
                accesoId = accesoId,
                tipo = tipo,
                sexo = sexo,
                rangoEtario = rangoEtario
            )
            when (val resultado = repository.actualizarRegistro(actualizado)) {
                is ApiResult.Ok -> onSaved()
                is ApiResult.HttpError -> _message.value = resultado.mensajeError()
                is ApiResult.NetworkError -> _message.value = resultado.mensajeError()
            }
        }
    }
}
