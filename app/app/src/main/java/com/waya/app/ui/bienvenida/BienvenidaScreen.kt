package com.waya.app.ui.bienvenida

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.waya.app.ui.theme.WayaTheme
import com.waya.app.ui.theme.fondoFotoPuno

// Pantalla conectada al ViewModel: lee el estado y se lo pasa al contenido.
@Composable
fun BienvenidaScreen(
    onExplorar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BienvenidaViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    BienvenidaContenido(
        estado = estado,
        onReintentar = viewModel::cargarLugares,
        onExplorar = onExplorar,
        modifier = modifier
    )
}

// Solo dibuja: recibe el estado y no sabe de dónde vienen los datos.
@Composable
fun BienvenidaContenido(
    estado: BienvenidaUiState,
    onReintentar: () -> Unit,
    onExplorar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().fondoFotoPuno(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Waya",
            style = MaterialTheme.typography.displayMedium
        )
        Text(
            text = "Descubre Puno a tu ritmo",
            style = MaterialTheme.typography.bodyLarge
        )

        when (estado) {
            is BienvenidaUiState.Cargando -> CircularProgressIndicator()
            is BienvenidaUiState.Vacio -> Text("Aún no hay lugares registrados")
            is BienvenidaUiState.Exito -> {
                Text(
                    text = "${estado.cantidadLugares} lugares para descubrir",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(24.dp))
                Button(onClick = onExplorar) { Text("Explorar lugares") }
            }
            is BienvenidaUiState.Error -> {
                Text(estado.mensaje)
                Button(onClick = onReintentar) { Text("Reintentar") }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BienvenidaExitoPreview() {
    WayaTheme {
        BienvenidaContenido(estado = BienvenidaUiState.Exito(5), onReintentar = {}, onExplorar = {})
    }
}

@Preview(showBackground = true)
@Composable
fun BienvenidaErrorPreview() {
    WayaTheme {
        BienvenidaContenido(
            estado = BienvenidaUiState.Error("No se pudieron cargar los lugares"),
            onReintentar = {},
            onExplorar = {}
        )
    }
}
