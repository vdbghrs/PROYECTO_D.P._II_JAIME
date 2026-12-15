package com.waya.app.ui.bienvenida

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.waya.app.data.local.lugaresDePrueba
import com.waya.app.data.model.Lugar
import com.waya.app.ui.theme.WayaTheme
import com.waya.app.ui.theme.fondoFotoPuno

// Pantalla conectada al ViewModel: lee el estado y se lo pasa al contenido.
@Composable
fun BienvenidaScreen(
    onExplorar: () -> Unit,
    onLugarClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BienvenidaViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    // Al volver a Inicio se actualizan las recomendaciones (pudo cambiar la sesión o los favoritos)
    LaunchedEffect(Unit) { viewModel.cargarRecomendaciones() }

    BienvenidaContenido(
        estado = estado,
        onReintentar = viewModel::cargarLugares,
        onExplorar = onExplorar,
        onLugarClick = onLugarClick,
        modifier = modifier
    )
}

// Solo dibuja: recibe el estado y no sabe de dónde vienen los datos.
@Composable
fun BienvenidaContenido(
    estado: BienvenidaUiState,
    onReintentar: () -> Unit,
    onExplorar: () -> Unit,
    modifier: Modifier = Modifier,
    onLugarClick: (Int) -> Unit = {}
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
                if (estado.recomendados.isNotEmpty()) {
                    Spacer(Modifier.height(32.dp))
                    Recomendados(estado.recomendados, onLugarClick)
                }
            }
            is BienvenidaUiState.Error -> {
                Text(estado.mensaje)
                Button(onClick = onReintentar) { Text("Reintentar") }
            }
        }
    }
}

// RF-12: fila de lugares recomendados que se desliza hacia el costado.
@Composable
private fun Recomendados(lugares: List<Lugar>, onLugarClick: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            "Recomendados para ti",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            lugares.forEach { lugar ->
                Card(Modifier.width(180.dp).clickable { onLugarClick(lugar.id) }) {
                    Column(Modifier.padding(12.dp)) {
                        Text(lugar.nombre, style = MaterialTheme.typography.titleSmall,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("★ ${lugar.calificacion} · ${lugar.distrito}",
                            style = MaterialTheme.typography.bodySmall)
                        lugar.motivo?.let {
                            Text(it, style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BienvenidaExitoPreview() {
    WayaTheme {
        BienvenidaContenido(
            estado = BienvenidaUiState.Exito(5, lugaresDePrueba.take(3).map { it.copy(motivo = "Mejor valorado") }),
            onReintentar = {},
            onExplorar = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BienvenidaErrorPreview() {
    WayaTheme {
        BienvenidaContenido(
            estado = BienvenidaUiState.Error("Sin conexión con el servidor. Intenta de nuevo"),
            onReintentar = {},
            onExplorar = {}
        )
    }
}
