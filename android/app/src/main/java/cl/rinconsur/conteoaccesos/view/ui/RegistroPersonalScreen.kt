package cl.rinconsur.conteoaccesos.view.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.rinconsur.conteoaccesos.repository.models.Rol
import cl.rinconsur.conteoaccesos.view.utils.AnimacionEntradaFormulario
import cl.rinconsur.conteoaccesos.view.utils.NotificationHelper
import cl.rinconsur.conteoaccesos.view.utils.PhotoBox
import cl.rinconsur.conteoaccesos.viewmodels.UserViewModel
import cl.rinconsur.conteoaccesos.viewmodels.Validaciones

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroPersonalScreen(
    viewModel: UserViewModel,
    esSupervisor: Boolean,
    onTakeSelfie: () -> Unit,
    onDone: () -> Unit
) {
    val roles by viewModel.roles.collectAsStateWithLifecycle()
    val selfie by viewModel.selfieTemporal.collectAsStateWithLifecycle()
    val dbMessage by viewModel.message.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val contexto = LocalContext.current

    LaunchedEffect(Unit) { viewModel.cargarRoles() }

    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmacion by rememberSaveable { mutableStateOf("") }
    var rolId by rememberSaveable { mutableIntStateOf(Rol.OPERADOR_ID) }
    var mostrarPassword by rememberSaveable { mutableStateOf(false) }
    var mostrarConfirmacion by rememberSaveable { mutableStateOf(false) }
    var rolExpanded by remember { mutableStateOf(false) }
    var visible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }
    LaunchedEffect(esSupervisor) {
        if (!esSupervisor) rolId = Rol.OPERADOR_ID
    }
    DisposableEffect(Unit) { onDispose { viewModel.clearMessage() } }

    val nombreInvalido = nombre.isNotEmpty() && !Validaciones.esSoloLetras(nombre)
    val correoInvalido = correo.isNotEmpty() && !Validaciones.emailValido(correo)
    val passwordInvalida = password.isNotEmpty() && !Validaciones.passwordValida(password)
    val confirmacionInvalida = confirmacion.isNotEmpty() &&
        !Validaciones.passwordsCoinciden(password, confirmacion)
    val puedeCrear = selfie != null &&
        Validaciones.esSoloLetras(nombre) &&
        Validaciones.emailValido(correo) &&
        Validaciones.passwordValida(password) &&
        Validaciones.passwordsCoinciden(password, confirmacion) &&
        roles.any { it.id == rolId }

    fun crearCuenta(notificar: Boolean) {
        if (!puedeCrear) return
        viewModel.saveUser(
            id = 0,
            name = nombre,
            email = correo,
            password = password,
            imageUri = selfie,
            rolId = rolId,
            activo = true
        ) { user ->
            val rol = roles.firstOrNull { it.id == user.rolId }?.rol ?: "Operador"
            if (notificar) {
                NotificationHelper.notificarCuentaCreada(contexto, user.name, rol)
            }
            viewModel.limpiarSelfie()
            onDone()
        }
    }

    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { concedido -> crearCuenta(concedido) }
    )

    AnimacionEntradaFormulario(visible = visible) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    PhotoBox(
                        imageUri = selfie,
                        circle = true,
                        onTakePhoto = onTakeSelfie,
                        size = 76.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Selfie", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Obligatoria para crear la cuenta",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 10.sp
                        )
                    }
                    OutlinedButton(onClick = onTakeSelfie) { Text("Tomar") }
                }
            }

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it; viewModel.clearMessage() },
                label = { Text("Nombre completo") },
                isError = nombreInvalido,
                supportingText = {
                    if (nombreInvalido) Text("Solo letras y un espacio entre palabras")
                },
                trailingIcon = {
                    if (nombre.isNotEmpty() && !nombreInvalido) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it; viewModel.clearMessage() },
                label = { Text("Correo") },
                isError = correoInvalido,
                supportingText = { if (correoInvalido) Text("Ingresa un correo válido") },
                trailingIcon = {
                    if (correo.isNotEmpty()) {
                        Icon(
                            imageVector = if (correoInvalido) Icons.Default.Error else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (correoInvalido) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.tertiary
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; viewModel.clearMessage() },
                label = { Text("Contraseña") },
                isError = passwordInvalida,
                supportingText = {
                    if (passwordInvalida) Text("Mínimo 8 caracteres, con mayúscula y número")
                },
                trailingIcon = {
                    IconButton(onClick = { mostrarPassword = !mostrarPassword }) {
                        Icon(
                            imageVector = if (mostrarPassword) Icons.Default.VisibilityOff
                            else Icons.Default.Visibility,
                            contentDescription = "Mostrar contraseña"
                        )
                    }
                },
                visualTransformation = if (mostrarPassword) VisualTransformation.None
                else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = confirmacion,
                onValueChange = { confirmacion = it },
                label = { Text("Confirmar contraseña") },
                isError = confirmacionInvalida,
                supportingText = {
                    if (confirmacionInvalida) Text("Las contraseñas no coinciden")
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (confirmacion.isNotEmpty()) {
                            Icon(
                                imageVector = if (confirmacionInvalida) Icons.Default.Error
                                else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (confirmacionInvalida) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.tertiary
                            )
                        }
                        IconButton(onClick = { mostrarConfirmacion = !mostrarConfirmacion }) {
                            Icon(
                                imageVector = if (mostrarConfirmacion) Icons.Default.VisibilityOff
                                else Icons.Default.Visibility,
                                contentDescription = "Mostrar confirmación"
                            )
                        }
                    }
                },
                visualTransformation = if (mostrarConfirmacion) VisualTransformation.None
                else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (esSupervisor) {
                ExposedDropdownMenuBox(
                    expanded = rolExpanded,
                    onExpandedChange = { rolExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = roles.firstOrNull { it.id == rolId }?.rol ?: "Operador",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Rol") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = rolExpanded)
                        },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = rolExpanded,
                        onDismissRequest = { rolExpanded = false }
                    ) {
                        roles.forEach { rol ->
                            DropdownMenuItem(
                                text = { Text(rol.rol) },
                                onClick = {
                                    rolId = rol.id
                                    rolExpanded = false
                                }
                            )
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = "Operador",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Rol") },
                    trailingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            (dbMessage ?: error)?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }

            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !NotificationHelper.permisoNotificacionesConcedido(contexto)
                    ) {
                        permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        crearCuenta(true)
                    }
                },
                enabled = puedeCrear,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Crear cuenta")
            }
        }
    }
}
