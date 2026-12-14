package com.waya.app.ui.itinerarios

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.waya.app.data.local.lugaresDePrueba
import com.waya.app.data.model.Itinerario
import com.waya.app.data.model.Lugar
import com.waya.app.ui.theme.WayaTheme

@Composable
fun ItinerarioDetalleScreen(
    itinerarioId: Int,
    onLugarClick: (Int) -> Unit,
    onRutaOptima: (Int) -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ItinerarioDetalleViewModel = hiltViewModel()
) {
    // Se recarga al volver de la ruta, por si se aplicó el orden de Google
    LaunchedEffect(itinerarioId) { viewModel.cargar(itinerarioId) }

    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()
    val contexto = LocalContext.current

    LaunchedEffect(mensaje) {
        mensaje?.let {
            Toast.makeText(contexto, it, Toast.LENGTH_LONG).show()
            viewModel.mensajeMostrado()
        }
    }

    when (val actual = estado) {
        is ItinerarioDetalleUiState.Cargando -> Box(modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }
        is ItinerarioDetalleUiState.Error -> Column(
            modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(actual.mensaje, textAlign = TextAlign.Center)
            Button(onClick = { viewModel.cargar(itinerarioId) }) { Text("Reintentar") }
            OutlinedButton(onClick = onVolver) { Text("Volver") }
        }
        is ItinerarioDetalleUiState.Exito -> ItinerarioDetalleContenido(
            itinerario = actual.itinerario,
            onLugarClick = onLugarClick,
            onEditar = viewModel::editar,
            onQuitar = viewModel::quitar,
            onMover = viewModel::mover,
            onRutaOptima = { onRutaOptima(itinerarioId) },
            onVerRuta = { url ->
                // Abre Google Maps (o el navegador) con la ruta.
                // Si el teléfono no tiene ninguna app para abrirla, se avisa en vez de cerrarse.
                try {
                    contexto.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                } catch (e: ActivityNotFoundException) {
                    Toast.makeText(contexto, "Instala Google Maps o un navegador para ver la ruta", Toast.LENGTH_LONG).show()
                }
            },
            onVolver = onVolver,
            modifier = modifier
        )
    }
}

@Composable
fun ItinerarioDetalleContenido(
    itinerario: Itinerario,
    onLugarClick: (Int) -> Unit,
    onEditar: (titulo: String, fecha: String) -> Unit,
    onQuitar: (lugarId: Int) -> Unit,
    onMover: (posicion: Int, direccion: Int) -> Unit,
    onRutaOptima: () -> Unit,
    onVerRuta: (String) -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editando by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(itinerario.titulo, style = MaterialTheme.typography.headlineMedium)
                    Text(itinerario.fecha ?: "Sin fecha", style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(onClick = { editando = true }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Editar título y fecha")
                }
            }
        }

        if (itinerario.lugares.isEmpty()) {
            item {
                Text(
                    "Este itinerario no tiene lugares. Abre un lugar (desde Inicio o el Mapa) " +
                        "y toca \"Agregar a itinerario\".",
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        } else {
            item {
                Text("Orden de visita", style = MaterialTheme.typography.titleMedium)
            }
            itemsIndexed(itinerario.lugares, key = { _, lugar -> lugar.id }) { posicion, lugar ->
                FilaParada(
                    numero = posicion + 1,
                    lugar = lugar,
                    puedeSubir = posicion > 0,
                    puedeBajar = posicion < itinerario.lugares.lastIndex,
                    onClick = { onLugarClick(lugar.id) },
                    onSubir = { onMover(posicion, -1) },
                    onBajar = { onMover(posicion, +1) },
                    onQuitar = { onQuitar(lugar.id) }
                )
            }
            if (itinerario.lugares.size >= 2) {
                item {
                    Button(onClick = onRutaOptima, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Place, contentDescription = null)
                        Text("  Ruta óptima en el mapa")
                    }
                }
            }
            item {
                enlaceRuta(itinerario.lugares)?.let { url ->
                    OutlinedButton(onClick = { onVerRuta(url) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Ver ruta en Google Maps")
                    }
                }
            }
        }

        item {
            OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                Text("Volver a mis itinerarios")
            }
        }
    }

    if (editando) {
        DialogoItinerario(
            tituloDialogo = "Editar itinerario",
            tituloInicial = itinerario.titulo,
            fechaInicial = itinerario.fecha.orEmpty(),
            onAceptar = { titulo, fecha -> onEditar(titulo, fecha); editando = false },
            onCancelar = { editando = false }
        )
    }
}

// Una parada del itinerario: número, nombre y botones para subir, bajar y quitar.
@Composable
private fun FilaParada(
    numero: Int,
    lugar: Lugar,
    puedeSubir: Boolean,
    puedeBajar: Boolean,
    onClick: () -> Unit,
    onSubir: () -> Unit,
    onBajar: () -> Unit,
    onQuitar: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("$numero.", style = MaterialTheme.typography.titleLarge)
            Column(
                Modifier.weight(1f).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(lugar.nombre, style = MaterialTheme.typography.titleMedium)
                Text(lugar.distrito, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onSubir, enabled = puedeSubir) {
                Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Subir ${lugar.nombre}")
            }
            IconButton(onClick = onBajar, enabled = puedeBajar) {
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Bajar ${lugar.nombre}")
            }
            IconButton(onClick = onQuitar) {
                Icon(Icons.Filled.Delete, contentDescription = "Quitar ${lugar.nombre}")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ItinerarioDetallePreview() {
    WayaTheme {
        ItinerarioDetalleContenido(
            itinerario = Itinerario(1, "Día 1 en Puno", "2026-12-20", lugaresDePrueba.take(3)),
            onLugarClick = {}, onEditar = { _, _ -> }, onQuitar = {},
            onMover = { _, _ -> }, onRutaOptima = {}, onVerRuta = {}, onVolver = {}
        )
    }
}
