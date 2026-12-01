package cl.rinconsur.conteoaccesos.view.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.rinconsur.conteoaccesos.repository.models.Registro
import cl.rinconsur.conteoaccesos.repository.models.User
import cl.rinconsur.conteoaccesos.view.utils.AnimacionEntradaFormulario
import cl.rinconsur.conteoaccesos.view.utils.ChipSeleccion
import cl.rinconsur.conteoaccesos.view.utils.EtiquetaCampo
import cl.rinconsur.conteoaccesos.view.utils.Formatos
import cl.rinconsur.conteoaccesos.viewmodels.IngresoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroIngresoScreen(
    viewModel: IngresoViewModel,
    registroId: Int,
    usuario: User?,
    onSaved: () -> Unit,
    onCancel: () -> Unit,
    onAcompanantes: () -> Unit
) {
    val accesos by viewModel.accesos.collectAsStateWithLifecycle()
    val dbMessage by viewModel.message.collectAsStateWithLifecycle()

    var accesoId by rememberSaveable { mutableIntStateOf(1) }
    var fechaHora by rememberSaveable { mutableStateOf(System.currentTimeMillis()) }
    var tipo by rememberSaveable { mutableStateOf<String?>(null) }
    var sexo by rememberSaveable { mutableStateOf<String?>(null) }
    var rango by rememberSaveable { mutableStateOf<String?>(null) }
    var mostrarErrorRango by rememberSaveable { mutableStateOf(false) }
    var accesoExpanded by remember { mutableStateOf(false) }
    var original by remember { mutableStateOf<Registro?>(null) }
    var cargando by rememberSaveable { mutableStateOf(registroId > 0) }
    var errorCarga by rememberSaveable { mutableStateOf(false) }
    var visible by rememberSaveable { mutableStateOf(false) }

    val esEdicion = registroId > 0

    LaunchedEffect(registroId) {
        viewModel.cargarAccesos()
        if (registroId > 0) {
            val registro = viewModel.getRegistro(registroId)
            if (registro != null) {
                original = registro
                accesoId = registro.accesoId
                fechaHora = registro.fechaHora
                tipo = registro.tipo
                sexo = registro.sexo
                rango = registro.rangoEtario
            } else {
                errorCarga = true
            }
            cargando = false
        }
        visible = true
    }

    DisposableEffect(Unit) { onDispose { viewModel.clearMessage() } }

    if (cargando) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (errorCarga) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = dbMessage ?: "Sin conexión, no se pudo cargar el registro",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
                OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                    Text("Volver")
                }
            }
        }
        return
    }

    val completo = tipo != null && sexo != null && rango != null

    AnimacionEntradaFormulario(visible = visible) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (esEdicion) {
                original?.let { registro ->
                    Text(
                        text = "Creado por ${registro.creadoPor} · ${Formatos.formatearFechaHora(registro.fechaHora)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    ExposedDropdownMenuBox(
                        expanded = accesoExpanded,
                        onExpandedChange = { accesoExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = accesos.firstOrNull { it.id == accesoId }?.nombre
                                ?: "Acceso $accesoId",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Acceso") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = accesoExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = accesoExpanded,
                            onDismissRequest = { accesoExpanded = false }
                        ) {
                            accesos.forEach { acceso ->
                                DropdownMenuItem(
                                    text = { Text(acceso.nombre) },
                                    onClick = {
                                        accesoId = acceso.id
                                        accesoExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = Formatos.formatearFechaHora(fechaHora),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha y hora") },
                        trailingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            EtiquetaCampo("Tipo de ingreso")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChipSeleccion(
                    texto = "Tránsito",
                    seleccionado = tipo == Registro.TIPO_TRANSITO,
                    onClick = { tipo = Registro.TIPO_TRANSITO },
                    modifier = Modifier.weight(1f)
                )
                ChipSeleccion(
                    texto = "Compra",
                    seleccionado = tipo == Registro.TIPO_COMPRA,
                    onClick = { tipo = Registro.TIPO_COMPRA },
                    modifier = Modifier.weight(1f)
                )
            }

            EtiquetaCampo("Sexo")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChipSeleccion(
                    texto = "Mujer",
                    seleccionado = sexo == Registro.SEXO_MUJER,
                    onClick = { sexo = Registro.SEXO_MUJER },
                    modifier = Modifier.weight(1f)
                )
                ChipSeleccion(
                    texto = "Hombre",
                    seleccionado = sexo == Registro.SEXO_HOMBRE,
                    onClick = { sexo = Registro.SEXO_HOMBRE },
                    modifier = Modifier.weight(1f)
                )
            }

            EtiquetaCampo("Rango etario")
            Registro.RANGOS_ETARIOS.chunked(3).forEach { fila ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    fila.forEach { opcion ->
                        ChipSeleccion(
                            texto = opcion,
                            seleccionado = rango == opcion,
                            onClick = {
                                rango = opcion
                                mostrarErrorRango = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            if (mostrarErrorRango && !completo) {
                Text(
                    text = "Completa tipo, sexo y rango etario",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 10.sp
                )
            }

            if (!esEdicion) {
                Card(
                    onClick = {
                        if (completo) {
                            viewModel.prepararAcompanantes(
                                accesoId = accesoId,
                                fechaHora = fechaHora,
                                tipo = tipo!!,
                                sexo = sexo!!,
                                rangoEtario = rango!!
                            )
                            onAcompanantes()
                        } else {
                            mostrarErrorRango = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("¿Viene acompañado?", fontWeight = FontWeight.Bold)
                        Text(
                            text = "›",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            dbMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }

            if (esEdicion) {
                Button(
                    onClick = {
                        original?.let { registro ->
                            viewModel.actualizar(
                                original = registro,
                                accesoId = accesoId,
                                tipo = tipo!!,
                                sexo = sexo!!,
                                rangoEtario = rango!!,
                                onSaved = onSaved
                            )
                        }
                    },
                    enabled = completo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Guardar cambios")
                }
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancelar")
                }
            } else {
                Button(
                    onClick = {
                        viewModel.crear(
                            accesoId = accesoId,
                            fechaHora = fechaHora,
                            tipo = tipo!!,
                            sexo = sexo!!,
                            rangoEtario = rango!!,
                            usuarioId = usuario?.id,
                            creadoPor = usuario?.name ?: "",
                            onSaved = onSaved
                        )
                    },
                    enabled = completo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Guardar registro")
                }
            }
        }
    }
}
