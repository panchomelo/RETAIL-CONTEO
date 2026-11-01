package cl.rinconsur.conteoaccesos.view.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import cl.rinconsur.conteoaccesos.viewmodels.IngresoViewModel

/**
 * Pantalla 6: acompañantes del ingreso.
 * El principal es siempre la primera persona de la lista; si se elimina,
 * la siguiente pasa a ser el principal.
 */
@Composable
fun AcompanantesScreen(
    viewModel: IngresoViewModel,
    usuario: User?,
    onDone: () -> Unit
) {
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val dbMessage by viewModel.message.collectAsStateWithLifecycle()

    var tipo by rememberSaveable { mutableStateOf<String?>(null) }
    var sexo by rememberSaveable { mutableStateOf<String?>(null) }
    var rango by rememberSaveable { mutableStateOf<String?>(null) }
    var mostrarError by remember { mutableStateOf(false) }
    var visible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    val personas = draft?.personas.orEmpty()
    val puedeAgregar = tipo != null && sexo != null && rango != null

    AnimacionEntradaFormulario(visible = visible) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Registra a cada persona que ingresa con el principal.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
            Text(
                text = "${personas.size} ${if (personas.size == 1) "persona" else "personas"} en este ingreso",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            personas.forEachIndexed { index, persona ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (index == 0) "PRINCIPAL" else "ACOMPAÑANTE",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${persona.rangoEtario} años · ${persona.sexo}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = persona.tipo,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                        }
                        IconButton(onClick = { viewModel.quitarPersona(index) }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Quitar persona",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            if (personas.isEmpty()) {
                Text(
                    text = "Agrega al menos una persona para guardar el ingreso.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 11.sp
                )
            }

            Text("Agregar acompañante", fontWeight = FontWeight.Bold)

            EtiquetaCampo("Tipo")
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
                            onClick = { rango = opcion },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (mostrarError && !puedeAgregar) {
                Text(
                    text = "Completa tipo, sexo y rango etario",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 10.sp
                )
            }

            OutlinedButton(
                onClick = {
                    if (puedeAgregar) {
                        viewModel.agregarPersona(tipo!!, sexo!!, rango!!)
                        tipo = null
                        sexo = null
                        rango = null
                        mostrarError = false
                    } else {
                        mostrarError = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("  Agregar persona")
            }

            dbMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }

            Button(
                onClick = {
                    viewModel.guardarGrupo(
                        usuarioId = usuario?.id,
                        creadoPor = usuario?.name ?: "",
                        onSaved = onDone
                    )
                },
                enabled = personas.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Listo · guardar ${personas.size} ${if (personas.size == 1) "persona" else "personas"}")
            }
        }
    }
}
