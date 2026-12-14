package com.waya.app.ui.mapa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.waya.app.data.model.Lugar

// Centro inicial del mapa: entre Puno, Juliaca y Juli, para que se vean casi todos los lugares.
private val CENTRO_PUNO = LatLng(-15.6, -69.9)
private const val ZOOM_INICIAL = 8f

// Pantalla conectada al ViewModel: lee el estado y se lo pasa al contenido.
@Composable
fun MapaScreen(
    onLugarClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MapaViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    MapaContenido(
        estado = estado,
        onReintentar = viewModel::cargarLugares,
        onLugarClick = onLugarClick,
        modifier = modifier
    )
}

// Solo dibuja según el estado.
@Composable
fun MapaContenido(
    estado: MapaUiState,
    onReintentar: () -> Unit,
    onLugarClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    when (estado) {
        is MapaUiState.Cargando -> Box(modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }

        is MapaUiState.Vacio -> Box(modifier.fillMaxSize(), Alignment.Center) {
            Text("Aún no hay lugares registrados")
        }

        is MapaUiState.Error -> Column(
            modifier = modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(estado.mensaje)
            Button(onClick = onReintentar, modifier = Modifier.padding(top = 16.dp)) {
                Text("Reintentar")
            }
        }

        is MapaUiState.Exito -> MapaDeLugares(estado.lugares, onLugarClick, modifier)
    }
}

// El mapa de Google con un marcador por lugar.
// Al tocar un marcador se ve su nombre; al tocar ese globito se abre el detalle.
@Composable
fun MapaDeLugares(
    lugares: List<Lugar>,
    onLugarClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val camara = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(CENTRO_PUNO, ZOOM_INICIAL)
    }

    GoogleMap(
        modifier = modifier.fillMaxSize(),
        cameraPositionState = camara
    ) {
        lugares.forEach { lugar ->
            Marker(
                state = MarkerState(position = LatLng(lugar.latitud, lugar.longitud)),
                title = lugar.nombre,
                snippet = "${lugar.categoria} · ${lugar.distrito}  (toca para ver más)",
                onInfoWindowClick = { onLugarClick(lugar.id) }
            )
        }
    }
}
