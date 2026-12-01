package com.waya.app.ui.lugares

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import com.waya.app.data.local.lugaresDePrueba
import com.waya.app.data.model.Lugar
import com.waya.app.ui.theme.WayaTheme

// Pantalla conectada al ViewModel: lee el estado y se lo pasa al contenido.
@Composable
fun LugaresScreen(
    onLugarClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LugaresViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    LugaresContenido(
        estado = estado,
        onReintentar = viewModel::cargarLugares,
        onLugarClick = onLugarClick,
        modifier = modifier
    )
}

// Solo dibuja según el estado.
@Composable
fun LugaresContenido(
    estado: LugaresUiState,
    onReintentar: () -> Unit,
    onLugarClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    when (estado) {
        is LugaresUiState.Cargando -> Box(modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }

        is LugaresUiState.Vacio -> Box(modifier.fillMaxSize(), Alignment.Center) {
            Text("Aún no hay lugares registrados")
        }

        is LugaresUiState.Error -> Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(estado.mensaje)
            Button(onClick = onReintentar) { Text("Reintentar") }
        }

        is LugaresUiState.Exito -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Lugares de Puno",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            // LazyColumn solo dibuja las tarjetas que se ven en pantalla
            items(estado.lugares, key = { it.id }) { lugar ->
                LugarCard(lugar = lugar, onClick = { onLugarClick(lugar.id) })
            }
        }
    }
}

// Tarjeta de un lugar: nombre, tipo, categoría, distrito y calificación.
// Al tocarla se abre el detalle.
@Composable
fun LugarCard(lugar: Lugar, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = lugar.nombre,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "${lugar.tipo.etiqueta} · ${lugar.categoria} · ${lugar.distrito}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "★ ${lugar.calificacion}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LugaresExitoPreview() {
    WayaTheme {
        LugaresContenido(estado = LugaresUiState.Exito(lugaresDePrueba), onReintentar = {}, onLugarClick = {})
    }
}
