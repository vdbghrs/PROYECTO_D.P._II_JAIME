package com.waya.app.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.waya.app.data.local.lugaresDePrueba
import com.waya.app.data.model.Lugar
import com.waya.app.ui.theme.BotonGlobo
import com.waya.app.ui.theme.WayaTheme

// Pantalla conectada al ViewModel: carga el lugar con el id recibido.
@Composable
fun DetalleScreen(
    lugarId: Int,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetalleViewModel = viewModel()
) {
    // Se ejecuta al abrir la pantalla y cada vez que cambia el id
    LaunchedEffect(lugarId) { viewModel.cargarLugar(lugarId) }

    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    DetalleContenido(
        estado = estado,
        onReintentar = { viewModel.cargarLugar(lugarId) },
        onVolver = onVolver,
        modifier = modifier
    )
}

// Solo dibuja según el estado.
@Composable
fun DetalleContenido(
    estado: DetalleUiState,
    onReintentar: () -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (estado) {
        is DetalleUiState.Cargando -> Box(modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }

        is DetalleUiState.NoEncontrado -> Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Este lugar ya no está disponible")
            Button(onClick = onVolver) { Text("Volver") }
        }

        is DetalleUiState.Error -> Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(estado.mensaje)
            Button(onClick = onReintentar) { Text("Reintentar") }
        }

        is DetalleUiState.Exito -> FichaLugar(
            lugar = estado.lugar,
            onVolver = onVolver,
            modifier = modifier
        )
    }
}

// La ficha completa de un lugar.
@Composable
fun FichaLugar(lugar: Lugar, onVolver: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = lugar.nombre, style = MaterialTheme.typography.headlineMedium)

        // Etiqueta con el tipo y la categoría
        AssistChip(
            onClick = {},
            label = { Text("${lugar.tipo.etiqueta} · ${lugar.categoria}") }
        )

        Text(
            text = "★ ${lugar.calificacion}  ·  ${lugar.distrito}",
            style = MaterialTheme.typography.titleMedium
        )

        Text(text = lugar.descripcion, style = MaterialTheme.typography.bodyLarge)

        // Solo se muestran los datos que el lugar tiene
        lugar.recomendaciones?.let { Dato(titulo = "Recomendaciones", valor = it) }
        lugar.direccion?.let { Dato(titulo = "Dirección", valor = it) }
        lugar.horario?.let { Dato(titulo = "Horario", valor = it) }
        lugar.telefono?.let { Dato(titulo = "Teléfono", valor = it) }

        // Aviso de dato no verificado (PDF: datos de muestra identificados)
        if (lugar.esDatoDeReferencia) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Dato de referencia: confirma precios y horarios en el lugar.",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Text(
            text = "Actualizado: ${lugar.ultimaActualizacion}",
            style = MaterialTheme.typography.bodySmall
        )

        BotonGlobo(onClick = onVolver) { Text("Volver a la lista") }
    }
}

// Un título pequeño con su valor debajo.
@Composable
private fun Dato(titulo: String, valor: String) {
    Column {
        Text(text = titulo, style = MaterialTheme.typography.labelLarge)
        Text(text = valor, style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(showBackground = true)
@Composable
fun DetalleAtractivoPreview() {
    WayaTheme {
        DetalleContenido(
            estado = DetalleUiState.Exito(lugaresDePrueba.first()),
            onReintentar = {},
            onVolver = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DetalleNegocioPreview() {
    WayaTheme {
        DetalleContenido(
            estado = DetalleUiState.Exito(lugaresDePrueba.last()),
            onReintentar = {},
            onVolver = {}
        )
    }
}
