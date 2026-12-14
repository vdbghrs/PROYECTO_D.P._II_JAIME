package com.waya.app.ui.admin

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.waya.app.data.model.UsuarioAdmin
import com.waya.app.data.model.rolEnEspanol
import com.waya.app.ui.theme.WayaTheme

private val ROLES = listOf("registered_user", "business_manager", "administrator")
// Nombres cortos para que quepan en los botones
private val ROL_CORTO = mapOf(
    "registered_user" to "Turista",
    "business_manager" to "Responsable",
    "administrator" to "Admin"
)

// Pantalla del administrador: usuarios, su rol y restablecer contraseña (RF-14).
@Composable
fun AdminUsuariosScreen(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminUsuariosViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    LaunchedEffect(mensaje) {
        mensaje?.let {
            Toast.makeText(contexto, it, Toast.LENGTH_SHORT).show()
            viewModel.mensajeMostrado()
        }
    }
    AdminUsuariosContenido(
        estado = estado,
        onReintentar = viewModel::cargar,
        onCambiarRol = viewModel::cambiarRol,
        onRestablecer = viewModel::restablecerPassword,
        onVolver = onVolver,
        modifier = modifier
    )
}

@Composable
fun AdminUsuariosContenido(
    estado: AdminUiState,
    onReintentar: () -> Unit,
    onCambiarRol: (UsuarioAdmin, String) -> Unit,
    onRestablecer: (UsuarioAdmin, String) -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Usuario al que se le va a poner una contraseña temporal (abre el diálogo)
    var aRestablecer by remember { mutableStateOf<UsuarioAdmin?>(null) }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Administrar usuarios", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Cambia el rol de cada cuenta o asígnale una contraseña temporal si la olvidó.",
            style = MaterialTheme.typography.bodySmall
        )
        when (estado) {
            is AdminUiState.Cargando -> Box(Modifier.fillMaxWidth().weight(1f), Alignment.Center) {
                CircularProgressIndicator()
            }
            is AdminUiState.Error -> Column(Modifier.weight(1f)) {
                Text(estado.mensaje)
                Button(onClick = onReintentar) { Text("Reintentar") }
            }
            is AdminUiState.Exito -> LazyColumn(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(estado.usuarios, key = { it.id }) { usuario ->
                    TarjetaUsuario(
                        usuario,
                        onRol = { rol -> onCambiarRol(usuario, rol) },
                        onRestablecer = { aRestablecer = usuario }
                    )
                }
            }
        }
        TextButton(onClick = onVolver) { Text("Volver al perfil") }
    }

    aRestablecer?.let { usuario ->
        DialogoPasswordTemporal(
            nombre = usuario.nombre,
            onConfirmar = { nueva -> onRestablecer(usuario, nueva); aRestablecer = null },
            onCerrar = { aRestablecer = null }
        )
    }
}

@Composable
private fun TarjetaUsuario(usuario: UsuarioAdmin, onRol: (String) -> Unit, onRestablecer: () -> Unit) {
    // Si tiene varios roles, se marca el de más permisos (igual que el backend)
    val rolActual = ROLES.lastOrNull { usuario.roles.contains(it) } ?: "registered_user"
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
            Text(
                "${usuario.email} · ${rolEnEspanol(rolActual)}",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ROLES.forEach { rol ->
                    FilterChip(
                        selected = rol == rolActual,
                        onClick = { if (rol != rolActual) onRol(rol) },
                        label = { Text(ROL_CORTO.getValue(rol)) }
                    )
                }
            }
            TextButton(onClick = onRestablecer) { Text("Restablecer contraseña") }
        }
    }
}

@Composable
private fun DialogoPasswordTemporal(nombre: String, onConfirmar: (String) -> Unit, onCerrar: () -> Unit) {
    var clave by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Contraseña temporal") },
        text = {
            Column {
                Text("Escribe una contraseña temporal para $nombre. Luego podrá cambiarla en su Perfil.")
                OutlinedTextField(
                    value = clave,
                    onValueChange = { clave = it; error = null },
                    label = { Text("Nueva contraseña") },
                    singleLine = true
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (clave.length < 6) error = "Debe tener al menos 6 caracteres" else onConfirmar(clave)
            }) { Text("Asignar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}

@Preview(showBackground = true)
@Composable
fun AdminUsuariosPreview() {
    WayaTheme {
        AdminUsuariosContenido(
            estado = AdminUiState.Exito(
                listOf(
                    UsuarioAdmin("1", "turista@waya.pe", "Turista Demo", true, "registered_user"),
                    UsuarioAdmin("2", "negocio@waya.pe", "Negocio Demo", true, "business_manager")
                )
            ),
            onReintentar = {}, onCambiarRol = { _, _ -> }, onRestablecer = { _, _ -> }, onVolver = {}
        )
    }
}
