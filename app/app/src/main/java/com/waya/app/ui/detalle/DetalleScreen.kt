package com.waya.app.ui.detalle

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.waya.app.data.local.lugaresDePrueba
import com.waya.app.data.model.Itinerario
import com.waya.app.data.model.Lugar
import com.waya.app.ui.theme.BotonGlobo
import com.waya.app.ui.theme.WayaTheme

// Pantalla conectada al ViewModel: carga el lugar con el id recibido.
@Composable
fun DetalleScreen(
    lugarId: Int,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetalleViewModel = hiltViewModel()
) {
    // Se ejecuta al abrir la pantalla y cada vez que cambia el id
    LaunchedEffect(lugarId) { viewModel.cargarLugar(lugarId) }

    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val acciones by viewModel.acciones.collectAsStateWithLifecycle()
    val usuario by viewModel.usuario.collectAsStateWithLifecycle()
    val contexto = LocalContext.current

    // Avisos cortos (guardado en favoritos, error, etc.)
    LaunchedEffect(acciones.mensaje) {
        acciones.mensaje?.let {
            Toast.makeText(contexto, it, Toast.LENGTH_SHORT).show()
            viewModel.mensajeMostrado()
        }
    }

    DetalleContenido(
        estado = estado,
        onReintentar = { viewModel.cargarLugar(lugarId) },
        onVolver = onVolver,
        modifier = modifier,
        acciones = acciones,
        haySesion = usuario != null,
        onFavorito = { viewModel.cambiarFavorito(lugarId) },
        onAgregarAItinerario = viewModel::cargarItinerarios,
        onElegirItinerario = { viewModel.agregarAItinerario(it, lugarId) },
        onCerrarItinerarios = viewModel::cerrarItinerarios,
        onGuardarResena = { puntos, texto -> viewModel.guardarResena(lugarId, puntos, texto) },
        onEliminarResena = { viewModel.eliminarResena(lugarId, it) }
    )
}

// Solo dibuja según el estado.
@Composable
fun DetalleContenido(
    estado: DetalleUiState,
    onReintentar: () -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    acciones: AccionesDetalle = AccionesDetalle(),
    haySesion: Boolean = false,
    onFavorito: () -> Unit = {},
    onAgregarAItinerario: () -> Unit = {},
    onElegirItinerario: (Itinerario) -> Unit = {},
    onCerrarItinerarios: () -> Unit = {},
    onGuardarResena: (Int, String) -> Unit = { _, _ -> },
    onEliminarResena: (Int) -> Unit = {}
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
            modifier = modifier,
            acciones = acciones,
            haySesion = haySesion,
            onFavorito = onFavorito,
            onAgregarAItinerario = onAgregarAItinerario,
            onGuardarResena = onGuardarResena,
            onEliminarResena = onEliminarResena
        )
    }

    // Diálogo para elegir a qué itinerario agregar el lugar
    acciones.itinerarios?.let { lista ->
        AlertDialog(
            onDismissRequest = onCerrarItinerarios,
            title = { Text("Agregar a itinerario") },
            text = {
                Column {
                    if (lista.isEmpty()) {
                        Text("Aún no tienes itinerarios. Créalo primero en la pestaña Itinerarios.")
                    }
                    lista.forEach { itinerario ->
                        TextButton(onClick = { onElegirItinerario(itinerario) }) {
                            Text("${itinerario.titulo} (${itinerario.lugares.size} lugares)")
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = onCerrarItinerarios) { Text("Cerrar") } }
        )
    }
}

// La ficha completa de un lugar.
@Composable
fun FichaLugar(
    lugar: Lugar,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    acciones: AccionesDetalle = AccionesDetalle(),
    haySesion: Boolean = false,
    onFavorito: () -> Unit = {},
    onAgregarAItinerario: () -> Unit = {},
    onGuardarResena: (Int, String) -> Unit = { _, _ -> },
    onEliminarResena: (Int) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Nombre y corazón de favorito (RF-09)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = lugar.nombre,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onFavorito) {
                Icon(
                    imageVector = if (acciones.esFavorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (acciones.esFavorito) "Quitar de favoritos" else "Guardar en favoritos",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }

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

        // RF-08: agregar este lugar a un itinerario
        OutlinedButton(onClick = onAgregarAItinerario, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.DateRange, contentDescription = null)
            Text("  Agregar a itinerario")
        }

        // RF-10, RF-11: reseñas y promedio
        SeccionResenas(
            resumen = acciones.resenas,
            error = acciones.errorResenas,
            haySesion = haySesion,
            onGuardar = onGuardarResena,
            onEliminar = onEliminarResena
        )

        BotonGlobo(onClick = onVolver) { Text("Volver") }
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
