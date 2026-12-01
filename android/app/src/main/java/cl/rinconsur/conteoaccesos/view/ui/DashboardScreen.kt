package cl.rinconsur.conteoaccesos.view.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.rinconsur.conteoaccesos.view.utils.BarraSplit
import cl.rinconsur.conteoaccesos.view.utils.CajaCarga
import cl.rinconsur.conteoaccesos.view.utils.ChipSeleccion
import cl.rinconsur.conteoaccesos.view.utils.Formatos
import cl.rinconsur.conteoaccesos.viewmodels.DashboardViewModel
import cl.rinconsur.conteoaccesos.viewmodels.Periodo
import cl.rinconsur.conteoaccesos.viewmodels.ResumenAcceso

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onAdd: () -> Unit,
    onAccessClick: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.cargar() }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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

            if (state.cargando) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CajaCarga(Modifier.weight(1f).height(84.dp))
                        CajaCarga(Modifier.weight(1f).height(84.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CajaCarga(Modifier.weight(1f).height(84.dp))
                        CajaCarga(Modifier.weight(1f).height(84.dp))
                    }
                    CajaCarga(Modifier.fillMaxWidth().height(70.dp))
                    Text(
                        text = "Cargando resumen…",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
            } else if (state.error != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.error ?: "Sin conexión, no se pudo cargar la lista",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(
                        onClick = { viewModel.cargar() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reintentar")
                    }
                }
            } else {
                val textoTotal = when (state.periodo) {
                    Periodo.HOY -> "Total de hoy"
                    Periodo.SEMANA -> "Total de la semana"
                    Periodo.MES -> "Total del mes"
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = textoTotal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp
                        )
                        Text(
                            text = "${Formatos.formatearNumero(state.total)} " +
                                if (state.total == 1) "ingreso" else "ingresos",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        BarraSplit(state.transito, state.compra)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${Formatos.porcentaje(state.transito, state.total)}% tránsito",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                            Text(
                                text = "${Formatos.porcentaje(state.compra, state.total)}% compra",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                state.accesos.chunked(2).forEach { fila ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        fila.forEach { resumen ->
                            TarjetaAcceso(
                                resumen = resumen,
                                onClick = { onAccessClick(resumen.acceso.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (fila.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(72.dp))
        }

        if (!state.cargando) {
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
    }
}

@Composable
private fun TarjetaAcceso(
    resumen: ResumenAcceso,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(resumen.acceso.nombre, fontWeight = FontWeight.Bold)
            Text(
                text = Formatos.formatearNumero(resumen.total),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            BarraSplit(resumen.transito, resumen.compra, altura = 8.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${Formatos.porcentaje(resumen.transito, resumen.total)}% tránsito",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
                Text(
                    text = "›",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
