package cl.rinconsur.conteoaccesos.view.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.rinconsur.conteoaccesos.view.utils.ChipSeleccion
import cl.rinconsur.conteoaccesos.view.utils.EtiquetaCampo
import cl.rinconsur.conteoaccesos.view.utils.Formatos
import cl.rinconsur.conteoaccesos.viewmodels.DetalleAccesoViewModel
import cl.rinconsur.conteoaccesos.viewmodels.Periodo

@Composable
fun DetalleAccesoScreen(viewModel: DetalleAccesoViewModel, accesoId: Int) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(accesoId) { viewModel.cargar(accesoId) }

    if (state.cargando) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (state.error != null) {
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
                    text = state.error ?: "Sin conexión, no se pudo cargar la lista",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                OutlinedButton(
                    onClick = { viewModel.cargar(accesoId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reintentar")
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Periodo.entries.forEach { periodo ->
                ChipSeleccion(
                    texto = periodo.etiqueta,
                    seleccionado = state.periodo == periodo,
                    onClick = { viewModel.setPeriodo(periodo) }
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = Formatos.formatearNumero(state.total),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = (if (state.total == 1) "ingreso" else "ingresos") +
                                " ${state.periodo.descripcion}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${Formatos.porcentaje(state.transito, state.total)}%",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "solo transita",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp
                        )
                    }
                }

                if (state.porDia.isNotEmpty()) {
                    val maximo = maxOf(1, state.porDia.maxOf { it.transito + it.compra })
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            state.porDia.forEach { dia ->
                                val totalDia = dia.transito + dia.compra
                                val altura = ((totalDia.toFloat() / maximo) * 92f).dp
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    if (totalDia > 0) {
                                        Column(
                                            modifier = Modifier
                                                .width(14.dp)
                                                .height(altura)
                                                .clip(RoundedCornerShape(3.dp))
                                        ) {
                                            if (dia.transito > 0) {
                                                Box(
                                                    Modifier
                                                        .weight(dia.transito.toFloat())
                                                        .fillMaxWidth()
                                                        .background(MaterialTheme.colorScheme.primary)
                                                )
                                            }
                                            if (dia.compra > 0) {
                                                Box(
                                                    Modifier
                                                        .weight(dia.compra.toFloat())
                                                        .fillMaxWidth()
                                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                                )
                                            }
                                        }
                                    } else {
                                        Box(
                                            Modifier
                                                .width(14.dp)
                                                .height(3.dp)
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.porDia.forEach { dia ->
                                Text(
                                    text = dia.etiqueta,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Text("Tránsito", fontSize = 9.sp)
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                )
                                Text(
                                    text = "Compra",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Perfil de quienes transitan", fontWeight = FontWeight.Bold)

                EtiquetaCampo("Sexo")
                val totalSexo = state.mujer + state.hombre
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    if (totalSexo > 0) {
                        if (state.mujer > 0) {
                            Box(
                                Modifier
                                    .weight(state.mujer.toFloat())
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.onSurface)
                            )
                        }
                        if (state.hombre > 0) {
                            Box(
                                Modifier
                                    .weight(state.hombre.toFloat())
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.outline)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "● Mujer ${Formatos.porcentaje(state.mujer, totalSexo)}%",
                        fontSize = 11.sp
                    )
                    Text(
                        text = "● Hombre ${Formatos.porcentaje(state.hombre, totalSexo)}%",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }

                EtiquetaCampo("Edad")
                state.porRango.forEach { rango ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = rango.rango,
                            modifier = Modifier.width(38.dp),
                            fontSize = 11.sp
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(rango.porcentaje / 100f)
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                        Text(
                            text = "${rango.porcentaje}%",
                            modifier = Modifier.width(34.dp),
                            textAlign = TextAlign.End,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
