package cl.rinconsur.conteoaccesos.view.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.rinconsur.conteoaccesos.repository.models.Acceso
import cl.rinconsur.conteoaccesos.repository.models.Registro
import cl.rinconsur.conteoaccesos.view.utils.ChipSeleccion
import cl.rinconsur.conteoaccesos.view.utils.EtiquetaCampo
import cl.rinconsur.conteoaccesos.view.utils.EtiquetaTipo
import cl.rinconsur.conteoaccesos.view.utils.Formatos
import cl.rinconsur.conteoaccesos.viewmodels.FiltrosHistorial
import cl.rinconsur.conteoaccesos.viewmodels.HistorialViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun HistorialScreen(
    viewModel: HistorialViewModel,
    esSupervisor: Boolean,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val accesos by viewModel.accesos.collectAsStateWithLifecycle()
    var mostrarFiltros by rememberSaveable { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Registro?>(null) }

    LaunchedEffect(Unit) { viewModel.cargar() }

    val nombrePorAcceso = accesos.associate { it.id to it.nombre }
    fun nombreAcceso(registro: Registro): String =
        nombrePorAcceso[registro.accesoId] ?: "Acceso ${registro.accesoId}"

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            EtiquetaCampo("Acceso")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ChipSeleccion(
                    texto = "Todos",
                    seleccionado = state.filtros.accesoId == null,
                    onClick = { viewModel.setAcceso(null) }
                )
                accesos.forEach { acceso ->
                    ChipSeleccion(
                        texto = acceso.nombre,
                        seleccionado = state.filtros.accesoId == acceso.id,
                        onClick = { viewModel.setAcceso(acceso.id) }
                    )
                }
            }

            EtiquetaCampo("Tipo de ingreso")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ChipSeleccion(
                    texto = "Todos",
                    seleccionado = state.filtros.tipo == null,
                    onClick = { viewModel.setTipo(null) }
                )
                ChipSeleccion(
                    texto = "Tránsito",
                    seleccionado = state.filtros.tipo == Registro.TIPO_TRANSITO,
                    onClick = { viewModel.setTipo(Registro.TIPO_TRANSITO) }
                )
                ChipSeleccion(
                    texto = "Compra",
                    seleccionado = state.filtros.tipo == Registro.TIPO_COMPRA,
                    onClick = { viewModel.setTipo(Registro.TIPO_COMPRA) }
                )
            }

            EtiquetaCampo("Fechas")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ChipSeleccion(
                    texto = state.filtros.desde?.let { "Desde ${Formatos.formatearFecha(it)}" }
                        ?: "Desde",
                    seleccionado = state.filtros.desde != null,
                    onClick = { mostrarFiltros = true },
                    icono = Icons.Default.CalendarMonth
                )
                ChipSeleccion(
                    texto = state.filtros.hasta?.let { "Hasta ${Formatos.formatearFecha(it)}" }
                        ?: "Hasta",
                    seleccionado = state.filtros.hasta != null,
                    onClick = { mostrarFiltros = true },
                    icono = Icons.Default.CalendarMonth
                )
            }

            Text(
                text = "${state.registros.size} " +
                    if (state.registros.size == 1) "ingreso encontrado" else "ingresos encontrados",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )

            state.mensaje?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
            }

            when {
                state.cargando -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.error != null && state.registros.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.error ?: "Sin conexión, no se pudo cargar la lista",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { viewModel.cargar() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                state.registros.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "No hay registros con estos filtros",
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Prueba con otro rango de fechas o crea un nuevo registro.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { viewModel.limpiarFiltros() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Limpiar filtros")
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.registros, key = { it.id }) { registro ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${nombreAcceso(registro)} · ${Formatos.formatearFechaHora(registro.fechaHora)}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        if (esSupervisor) {
                                            Row {
                                                IconButton(onClick = { onEdit(registro.id) }) {
                                                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                                                }
                                                IconButton(onClick = { toDelete = registro }) {
                                                    Icon(
                                                        Icons.Default.Delete,
                                                        contentDescription = "Eliminar",
                                                        tint = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${registro.rangoEtario} años · ${registro.sexo}",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 10.sp
                                        )
                                        EtiquetaTipo(
                                            texto = registro.tipo,
                                            esTransito = registro.tipo == Registro.TIPO_TRANSITO
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(72.dp))
        }

        FloatingActionButton(
            onClick = onAdd,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Registrar ingreso")
        }
    }

    if (mostrarFiltros) {
        FiltroHistorialSheet(
            accesos = accesos,
            filtrosActuales = state.filtros,
            onDismiss = { mostrarFiltros = false },
            onAplicar = { filtros ->
                viewModel.aplicarFiltros(
                    filtros.accesoId,
                    filtros.tipo,
                    filtros.desde,
                    filtros.hasta
                )
                mostrarFiltros = false
            }
        )
    }

    toDelete?.let { registro ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("¿Eliminar este registro?") },
            text = {
                Text(
                    "Ingreso en ${nombreAcceso(registro)} · ${Formatos.formatearFechaHora(registro.fechaHora)} · " +
                        "${registro.tipo} · ${registro.rangoEtario} años. Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(registro)
                    toDelete = null
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Cancelar") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FiltroHistorialSheet(
    accesos: List<Acceso>,
    filtrosActuales: FiltrosHistorial,
    onDismiss: () -> Unit,
    onAplicar: (FiltrosHistorial) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var accesoId by remember { mutableStateOf(filtrosActuales.accesoId) }
    var tipo by remember { mutableStateOf(filtrosActuales.tipo) }
    var desde by remember { mutableStateOf(filtrosActuales.desde) }
    var hasta by remember { mutableStateOf(filtrosActuales.hasta) }
    val rangoInvalido = desde != null && hasta != null && desde!! > hasta!!

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Filtrar historial", fontWeight = FontWeight.Bold, fontSize = 15.sp)

            EtiquetaCampo("Acceso")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ChipSeleccion(
                    texto = "Todos",
                    seleccionado = accesoId == null,
                    onClick = { accesoId = null }
                )
                accesos.forEach { acceso ->
                    ChipSeleccion(
                        texto = acceso.nombre,
                        seleccionado = accesoId == acceso.id,
                        onClick = { accesoId = acceso.id }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    EtiquetaCampo("Desde")
                    CampoFecha(valor = desde, esHasta = false, onSelect = { desde = it })
                }
                Column(modifier = Modifier.weight(1f)) {
                    EtiquetaCampo("Hasta")
                    CampoFecha(valor = hasta, esHasta = true, onSelect = { hasta = it })
                }
            }

            if (rangoInvalido) {
                Text(
                    text = "La fecha inicial no puede ser posterior a la final",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 10.sp
                )
            }

            EtiquetaCampo("Tipo de ingreso")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ChipSeleccion(
                    texto = "Todos",
                    seleccionado = tipo == null,
                    onClick = { tipo = null }
                )
                ChipSeleccion(
                    texto = "Tránsito",
                    seleccionado = tipo == Registro.TIPO_TRANSITO,
                    onClick = { tipo = Registro.TIPO_TRANSITO }
                )
                ChipSeleccion(
                    texto = "Compra",
                    seleccionado = tipo == Registro.TIPO_COMPRA,
                    onClick = { tipo = Registro.TIPO_COMPRA }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        accesoId = null
                        tipo = null
                        desde = null
                        hasta = null
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Limpiar")
                }
                Button(
                    onClick = { onAplicar(FiltrosHistorial(accesoId, tipo, desde, hasta)) },
                    enabled = !rangoInvalido,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Aplicar")
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampoFecha(
    valor: Long?,
    esHasta: Boolean,
    onSelect: (Long?) -> Unit
) {
    var mostrarSelector by remember { mutableStateOf(false) }
    val fecha = valor?.let { Formatos.localDateDe(it) } ?: LocalDate.now()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable { mostrarSelector = true }
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = valor?.let { Formatos.formatearFecha(it) } ?: "dd/MM",
                fontSize = 12.sp,
                color = if (valor == null) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface
            )
            Icon(
                Icons.Default.CalendarMonth,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }

    if (mostrarSelector) {
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = fecha
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { mostrarSelector = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        estado.selectedDateMillis?.let { millis ->
                            val seleccionada = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            onSelect(
                                if (esHasta) Formatos.finDeDia(seleccionada)
                                else Formatos.inicioDeDia(seleccionada)
                            )
                        }
                        mostrarSelector = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSelector = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = estado)
        }
    }
}
