package com.waya.app.ui.perfil

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.waya.app.data.local.lugaresDePrueba
import com.waya.app.data.model.Lugar
import com.waya.app.data.model.Usuario
import com.waya.app.ui.theme.WayaTheme

// Pestaña Perfil: si no hay sesión muestra el formulario; si hay, los datos y los favoritos.
@Composable
fun PerfilScreen(
    onLugarClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    val usuario by viewModel.usuario.collectAsStateWithLifecycle()
    val formulario by viewModel.formulario.collectAsStateWithLifecycle()
    val favoritos by viewModel.favoritosUiState.collectAsStateWithLifecycle()

    // Cada vez que se abre la pestaña se recargan los favoritos
    // (el usuario pudo agregar o quitar alguno en el detalle).
    LaunchedEffect(usuario) { viewModel.cargarFavoritos() }

    val actual = usuario
    if (actual == null) {
        FormularioSesionContenido(
            formulario = formulario,
            onModo = viewModel::cambiarModo,
            onNombre = viewModel::cambiarNombre,
            onEmail = viewModel::cambiarEmail,
            onPassword = viewModel::cambiarPassword,
            onConfirmacion = viewModel::cambiarConfirmacion,
            onEnviar = viewModel::enviar,
            modifier = modifier
        )
    } else {
        PerfilContenido(
            usuario = actual,
            favoritos = favoritos,
            onLugarClick = onLugarClick,
            onReintentar = viewModel::cargarFavoritos,
            onCerrarSesion = viewModel::cerrarSesion,
            modifier = modifier
        )
    }
}

// Formulario de "Iniciar sesión" / "Crear cuenta" (RF-01).
@Composable
fun FormularioSesionContenido(
    formulario: FormularioSesion,
    onModo: (Boolean) -> Unit,
    onNombre: (String) -> Unit,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onConfirmacion: (String) -> Unit,
    onEnviar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Perfil", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Inicia sesión para guardar favoritos, armar itinerarios y dejar reseñas.",
            style = MaterialTheme.typography.bodyMedium
        )

        // Dos botones unidos para elegir el modo
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = !formulario.esRegistro,
                onClick = { onModo(false) },
                shape = SegmentedButtonDefaults.itemShape(0, 2)
            ) { Text("Iniciar sesión") }
            SegmentedButton(
                selected = formulario.esRegistro,
                onClick = { onModo(true) },
                shape = SegmentedButtonDefaults.itemShape(1, 2)
            ) { Text("Crear cuenta") }
        }

        if (formulario.esRegistro) {
            OutlinedTextField(
                value = formulario.nombre,
                onValueChange = onNombre,
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        OutlinedTextField(
            value = formulario.email,
            onValueChange = onEmail,
            label = { Text("Correo") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = formulario.password,
            onValueChange = onPassword,
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),   // muestra puntitos
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        if (formulario.esRegistro) {
            OutlinedTextField(
                value = formulario.confirmacion,
                onValueChange = onConfirmacion,
                label = { Text("Repite la contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
        }

        formulario.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = onEnviar,
            enabled = !formulario.enviando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (formulario.enviando) CircularProgressIndicator(Modifier.padding(2.dp))
            else Text(if (formulario.esRegistro) "Crear cuenta" else "Entrar")
        }

        Text(
            "Cuenta de prueba: turista@waya.pe / Demo1234",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

// Datos del usuario, sus favoritos y el botón para cerrar sesión.
@Composable
fun PerfilContenido(
    usuario: Usuario,
    favoritos: FavoritosUiState,
    onLugarClick: (Int) -> Unit,
    onReintentar: () -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Hola, ${usuario.nombre}", style = MaterialTheme.typography.headlineMedium)
        Text(usuario.email, style = MaterialTheme.typography.bodyMedium)
        Text(usuario.rolEnEspanol, style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary)

        Text("Mis favoritos", style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 12.dp))

        when (favoritos) {
            is FavoritosUiState.Cargando -> Box(Modifier.fillMaxWidth(), Alignment.Center) {
                CircularProgressIndicator()
            }
            is FavoritosUiState.Vacio -> Text(
                "Aún no tienes favoritos. Abre un lugar y toca el corazón ♡ para guardarlo."
            )
            is FavoritosUiState.Error -> Column {
                Text(favoritos.mensaje)
                Button(onClick = onReintentar) { Text("Reintentar") }
            }
            is FavoritosUiState.Exito -> favoritos.lugares.forEach { lugar ->
                FilaFavorito(lugar, onClick = { onLugarClick(lugar.id) })
            }
        }

        OutlinedButton(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) { Text("Cerrar sesión") }
    }
}

@Composable
private fun FilaFavorito(lugar: Lugar, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Filled.Favorite, contentDescription = null,
                tint = MaterialTheme.colorScheme.error)
            Column {
                Text(lugar.nombre, style = MaterialTheme.typography.titleMedium)
                Text("${lugar.categoria} · ${lugar.distrito}",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FormularioSesionPreview() {
    WayaTheme {
        FormularioSesionContenido(FormularioSesion(), {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
fun PerfilPreview() {
    WayaTheme {
        PerfilContenido(
            usuario = Usuario("1", "Turista Demo", "turista@waya.pe", "registered_user"),
            favoritos = FavoritosUiState.Exito(lugaresDePrueba.take(2)),
            onLugarClick = {}, onReintentar = {}, onCerrarSesion = {}
        )
    }
}
