package com.waya.app.ui.itinerarios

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.waya.app.data.local.lugaresDePrueba
import com.waya.app.data.model.Itinerario
import com.waya.app.ui.theme.WayaTheme

// Pestaña Itinerarios (RF-07). Necesita sesión.
@Composable
fun ItinerariosScreen(
    onItinerarioClick: (Int) -> Unit,
    onIrAPerfil: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ItinerariosViewModel = hiltViewModel()
) {
    val usuario by viewModel.usuario.collectAsStateWithLifecycle()
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()
    val contexto = LocalContext.current

    // Se recarga cada vez que se abre la pestaña o cambia la sesión
    LaunchedEffect(usuario) { viewModel.cargar() }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            Toast.makeText(contexto, it, Toast.LENGTH_LONG).show()
            viewModel.mensajeMostrado()
        }
    }

    if (usuario == null) {
        SinSesion(onIrAPerfil, modifier)
    } else {
        ItinerariosContenido(
            estado = estado,
            onItinerarioClick = onItinerarioClick,
            onCrear = viewModel::crear,
            onEliminar = viewModel::eliminar,
            onReintentar = viewModel::cargar,
            modifier = modifier
        )
    }
}

@Composable
private fun SinSesion(onIrAPerfil: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Itinerarios", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Inicia sesión para planificar tus visitas por fecha y en orden.",
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp)
        )
        Button(onClick = onIrAPerfil) { Text("Iniciar sesión") }
    }
}

@Composable
fun ItinerariosContenido(
    estado: ItinerariosUiState,
    onItinerarioClick: (Int) -> Unit,
    onCrear: (titulo: String, fecha: String) -> Unit,
    onEliminar: (Int) -> Unit,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var creando by remember { mutableStateOf(false) }
    var porEliminar by remember { mutableStateOf<Itinerario?>(null) }

    Box(modifier.fillMaxSize()) {
        when (estado) {
            is ItinerariosUiState.Cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))

            is ItinerariosUiState.Vacio -> Text(
                "Aún no tienes itinerarios.\nToca \"Nuevo itinerario\" para crear el primero.",
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(24.dp)
            )

            is ItinerariosUiState.Error -> Column(
                Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(estado.mensaje, textAlign = TextAlign.Center)
                Button(onClick = onReintentar) { Text("Reintentar") }
            }

            is ItinerariosUiState.Exito -> LazyColumn(
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Text("Mis itinerarios", style = MaterialTheme.typography.headlineMedium) }
                items(estado.itinerarios, key = { it.id }) { itinerario ->
                    TarjetaItinerario(
                        itinerario = itinerario,
                        onClick = { onItinerarioClick(itinerario.id) },
                        onEliminar = { porEliminar = itinerario }
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { creando = true },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Nuevo itinerario") },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        )
    }

    if (creando) {
        DialogoItinerario(
            tituloDialogo = "Nuevo itinerario",
            onAceptar = { titulo, fecha -> onCrear(titulo, fecha); creando = false },
            onCancelar = { creando = false }
        )
    }

    // Confirmación antes de eliminar
    porEliminar?.let { itinerario ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("¿Eliminar itinerario?") },
            text = { Text("Se eliminará \"${itinerario.titulo}\" con sus lugares.") },
            confirmButton = {
                TextButton(onClick = { onEliminar(itinerario.id); porEliminar = null }) {
                    Text("Eliminar")
                }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun TarjetaItinerario(itinerario: Itinerario, onClick: () -> Unit, onEliminar: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(itinerario.titulo, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${itinerario.fecha ?: "Sin fecha"} · ${itinerario.lugares.size} lugares",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar ${itinerario.titulo}")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ItinerariosPreview() {
    WayaTheme {
        ItinerariosContenido(
            estado = ItinerariosUiState.Exito(
                listOf(Itinerario(1, "Día 1 en Puno", "2026-12-20", lugaresDePrueba.take(3)))
            ),
            onItinerarioClick = {}, onCrear = { _, _ -> }, onEliminar = {}, onReintentar = {}
        )
    }
}
