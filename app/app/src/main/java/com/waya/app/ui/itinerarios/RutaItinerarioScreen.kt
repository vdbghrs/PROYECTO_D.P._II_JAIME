package com.waya.app.ui.itinerarios

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import java.util.Locale

// Ruta óptima del itinerario dibujada en el mapa (Routes API), como el ejemplo del ingeniero.
@Composable
fun RutaItinerarioScreen(
    itinerarioId: Int,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RutaItinerarioViewModel = hiltViewModel()
) {
    LaunchedEffect(itinerarioId) { viewModel.cargar(itinerarioId) }
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val contexto = LocalContext.current

    LaunchedEffect(estado.aviso) {
        estado.aviso?.let {
            Toast.makeText(contexto, it, Toast.LENGTH_SHORT).show()
            viewModel.avisoMostrado()
        }
    }

    val itinerario = estado.itinerario
    if (estado.cargando || itinerario == null) {
        Box(modifier.fillMaxSize(), Alignment.Center) {
            if (estado.cargando) CircularProgressIndicator()
            else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(estado.error ?: "No se pudo cargar el itinerario")
                Button(onClick = { viewModel.cargar(itinerarioId) }) { Text("Reintentar") }
                OutlinedButton(onClick = onVolver) { Text("Volver") }
            }
        }
        return
    }

    // Lugares en el orden que se muestra: el de Google si ya calculó, si no el del itinerario
    val lugares = estado.ruta?.lugaresEnOrden ?: itinerario.lugares
    val inicio = lugares.firstOrNull()?.let { LatLng(it.latitud, it.longitud) } ?: LatLng(-15.8402, -70.0219)
    val camara = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(inicio, 11f)
    }

    Box(modifier.fillMaxSize()) {
        GoogleMap(modifier = Modifier.fillMaxSize(), cameraPositionState = camara) {
            lugares.forEachIndexed { i, lugar ->
                val color = when (i) {
                    0 -> BitmapDescriptorFactory.HUE_GREEN            // salida
                    lugares.lastIndex -> BitmapDescriptorFactory.HUE_RED  // llegada
                    else -> BitmapDescriptorFactory.HUE_AZURE         // paradas
                }
                Marker(
                    state = rememberUpdatedMarkerState(LatLng(lugar.latitud, lugar.longitud)),
                    title = "${i + 1}. ${lugar.nombre}",
                    icon = BitmapDescriptorFactory.defaultMarker(color)
                )
            }
            estado.ruta?.let { ruta ->
                Polyline(points = ruta.puntos, color = Color(0xFF1A73E8), width = 12f)
            }
        }

        Card(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Ruta de \"${itinerario.titulo}\"", style = MaterialTheme.typography.titleMedium)
                Text(
                    lugares.mapIndexed { i, l -> "${i + 1}. ${l.nombre}" }.joinToString("\n"),
                    style = MaterialTheme.typography.bodySmall
                )
                estado.ruta?.let { ruta ->
                    Text(
                        "Distancia: %.1f km · Tiempo en auto: %s".format(Locale.US, ruta.distanciaKm, ruta.duracion),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = viewModel::calcular,
                        enabled = !estado.calculando,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (estado.calculando) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary)
                        } else Text("Ruta óptima")
                    }
                    if (estado.ordenCambia) {
                        OutlinedButton(onClick = viewModel::aplicarOrden, modifier = Modifier.weight(1f)) {
                            Text("Usar este orden")
                        }
                    }
                }
                Row {
                    // Alternativa de demostración: abrir la ruta en la app de Google Maps
                    enlaceRuta(lugares)?.let { url ->
                        TextButton(onClick = {
                            try {
                                contexto.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                            } catch (_: ActivityNotFoundException) {
                                Toast.makeText(contexto, "Instala Google Maps o un navegador", Toast.LENGTH_LONG).show()
                            }
                        }) { Text("Ver en Google Maps") }
                    }
                    TextButton(onClick = onVolver) { Text("Volver") }
                }
            }
        }
    }
}
