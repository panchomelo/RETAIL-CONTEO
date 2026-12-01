package cl.rinconsur.conteoaccesos.view.ui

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.rinconsur.conteoaccesos.repository.models.Rol
import cl.rinconsur.conteoaccesos.repository.models.User
import cl.rinconsur.conteoaccesos.view.utils.AnimacionEntradaFormulario
import cl.rinconsur.conteoaccesos.view.utils.AvatarUsuario
import cl.rinconsur.conteoaccesos.viewmodels.UserViewModel
import cl.rinconsur.conteoaccesos.viewmodels.Validaciones

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarUsuarioScreen(
    viewModel: UserViewModel,
    userId: Int,
    currentUserId: Int?,
    onSaved: (User) -> Unit,
    onDeleted: () -> Unit
) {
    val roles by viewModel.roles.collectAsStateWithLifecycle()
    val dbMessage by viewModel.message.collectAsStateWithLifecycle()

    var usuario by remember { mutableStateOf<User?>(null) }
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var rolId by rememberSaveable { mutableIntStateOf(Rol.OPERADOR_ID) }
    var activo by rememberSaveable { mutableStateOf(true) }
    var rolExpanded by remember { mutableStateOf(false) }
    var cargando by rememberSaveable { mutableStateOf(true) }
    var visible by rememberSaveable { mutableStateOf(false) }
    var confirmarEliminar by remember { mutableStateOf(false) }
    var intento by rememberSaveable { mutableIntStateOf(0) }

    val esYo = userId == currentUserId

    LaunchedEffect(userId, intento) {
        cargando = true
        viewModel.cargarRoles()
        viewModel.getUser(userId)?.let { encontrado ->
            usuario = encontrado
            nombre = encontrado.name
            correo = encontrado.email
            rolId = encontrado.rolId
            activo = encontrado.activo
        }
        cargando = false
        visible = true
    }

    DisposableEffect(Unit) { onDispose { viewModel.clearMessage() } }

    if (cargando) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val nombreInvalido = nombre.isNotEmpty() && !Validaciones.esSoloLetras(nombre)
    val correoInvalido = correo.isNotEmpty() && !Validaciones.emailValido(correo)
    val passwordInvalida = password.isNotEmpty() && !Validaciones.passwordValida(password)
    val puedeGuardar = Validaciones.esSoloLetras(nombre) &&
        Validaciones.emailValido(correo) &&
        !passwordInvalida

    AnimacionEntradaFormulario(visible = visible) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (usuario == null) {
                Text(
                    text = dbMessage ?: "Sin conexión, no se pudo cargar el usuario",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
                OutlinedButton(
                    onClick = { intento++ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reintentar")
                }
            }

            usuario?.let { actual ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarUsuario(
                        nombre = actual.name,
                        imageUri = actual.profileImageUri,
                        size = 48.dp
                    )
                    Column {
                        Text(actual.name, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (esYo) "Tu cuenta" else actual.email,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp
                        )
                    }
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
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it; viewModel.clearMessage() },
                label = { Text("Correo") },
                isError = correoInvalido,
                supportingText = { if (correoInvalido) Text("Ingresa un correo válido") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; viewModel.clearMessage() },
                label = { Text("Nueva contraseña (opcional)") },
                isError = passwordInvalida,
                supportingText = {
                    if (passwordInvalida) {
                        Text("Mínimo 8 caracteres, con mayúscula y número")
                    } else {
                        Text("Déjala vacía para conservar la contraseña actual")
                    }
                },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = rolExpanded && !esYo,
                onExpandedChange = { if (!esYo) rolExpanded = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = roles.firstOrNull { it.id == rolId }?.rol ?: "Operador",
                    onValueChange = {},
                    readOnly = true,
                    enabled = !esYo,
                    label = { Text("Rol") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = rolExpanded && !esYo)
                    },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = rolExpanded && !esYo,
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
            if (esYo) {
                Text(
                    text = "No puedes cambiar tu propio rol.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Cuenta activa", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(
                        text = if (esYo) "No puedes desactivar tu propia cuenta."
                        else "Un usuario inactivo no puede iniciar sesión.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
                Switch(
                    checked = activo,
                    onCheckedChange = { activo = it },
                    enabled = !esYo
                )
            }

            dbMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }

            Button(
                onClick = {
                    usuario?.let { actual ->
                        viewModel.saveUser(
                            id = actual.id,
                            name = nombre,
                            email = correo,
                            password = password.ifBlank { null },
                            imageUri = actual.profileImageUri,
                            rolId = if (esYo) actual.rolId else rolId,
                            activo = if (esYo) actual.activo else activo,
                            onSuccess = onSaved
                        )
                    }
                },
                enabled = puedeGuardar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Guardar cambios")
            }

            if (!esYo) {
                OutlinedButton(
                    onClick = { confirmarEliminar = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Text("  Eliminar usuario", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (confirmarEliminar) {
        val actual = usuario
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("¿Eliminar a ${actual?.name ?: "este usuario"}?") },
            text = {
                Text(
                    "Se eliminará su cuenta. Los registros históricos se conservan con su nombre. " +
                        "Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmarEliminar = false
                    actual?.let {
                        viewModel.deleteUser(it) { onDeleted() }
                    }
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminar = false }) { Text("Cancelar") }
            }
        )
    }
}
