package com.waya.app.ui.mapa

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.waya.app.data.model.Lugar
import com.waya.app.ui.comun.MapaOsm
import com.waya.app.ui.comun.PuntoMapa
import com.waya.app.ui.comun.usarGoogleMaps

// Centro inicial del mapa: entre Puno, Juliaca y Juli, para que se vean casi todos los lugares.
private val CENTRO_PUNO = LatLng(-15.6, -69.9)
private const val ZOOM_INICIAL = 8f

// Pantalla conectada al ViewModel: lee el estado y se lo pasa al contenido.
@Composable
fun MapaScreen(
    onLugarClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MapaViewModel = hiltViewModel()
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
//
// Ubicación (RF-05, RF-06, RNF-05): NO se pide al abrir el mapa. Se pide solo cuando
// el usuario toca "Mostrar mi ubicación", después de explicarle para qué sirve.
// Si la niega, el mapa sigue funcionando igual, sin su posición.
// La app no guarda la ubicación del usuario.
@Composable
fun MapaDeLugares(
    lugares: List<Lugar>,
    onLugarClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val camara = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(CENTRO_PUNO, ZOOM_INICIAL)
    }
    val contexto = LocalContext.current

    // ¿Ya dio permiso antes?
    var conPermiso by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(contexto, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var explicando by remember { mutableStateOf(false) }
    var negado by remember { mutableStateOf(false) }

    // Ventana del sistema que pregunta "¿Permitir que Waya acceda a tu ubicación?"
    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { respuesta ->
        conPermiso = respuesta.values.any { it }
        negado = !conPermiso
    }

    // Solo para OpenStreetMap: lugar tocado y botón "centrar en mí"
    var elegido by remember { mutableStateOf<Lugar?>(null) }
    var centrar by remember { mutableStateOf(0) }

    Box(modifier.fillMaxSize()) {
        if (!usarGoogleMaps) {
            // Sin key de Google: mapa de OpenStreetMap (gratis, sin key)
            MapaOsm(
                puntos = lugares.map { lugar ->
                    PuntoMapa(
                        posicion = LatLng(lugar.latitud, lugar.longitud),
                        titulo = lugar.nombre,
                        onClick = { elegido = lugar }
                    )
                },
                centro = CENTRO_PUNO,
                zoom = ZOOM_INICIAL.toDouble(),
                mostrarMiUbicacion = conPermiso,
                centrarEnMi = centrar,
                modifier = Modifier.fillMaxSize()
            )
            if (conPermiso) {
                ExtendedFloatingActionButton(
                    onClick = { centrar++ },
                    icon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                    text = { Text("Centrar en mí") },
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                )
            }
            // Tarjeta del lugar tocado: nombre y botón para abrir su ficha
            elegido?.let { lugar ->
                Card(Modifier.align(Alignment.BottomCenter).padding(16.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(lugar.nombre, style = MaterialTheme.typography.titleMedium)
                        Text("${lugar.categoria} · ${lugar.distrito}", style = MaterialTheme.typography.bodySmall)
                        Row(Modifier.align(Alignment.End)) {
                            TextButton(onClick = { elegido = null }) { Text("Cerrar") }
                            Button(onClick = { onLugarClick(lugar.id) }) { Text("Ver ficha") }
                        }
                    }
                }
            }
        } else GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = camara,
            // Con permiso: punto azul y botón de Google para centrar en mi posición
            properties = MapProperties(isMyLocationEnabled = conPermiso),
            uiSettings = MapUiSettings(myLocationButtonEnabled = conPermiso)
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

        if (!conPermiso) {
            ExtendedFloatingActionButton(
                onClick = { explicando = true },
                icon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                text = { Text("Mostrar mi ubicación") },
                modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
            )
        }

        // Explicación antes de pedir el permiso (RNF-05)
        if (explicando) {
            AvisoUbicacion(
                texto = "Waya usa tu ubicación solo para mostrarte en el mapa y ver qué lugares " +
                    "tienes cerca. No se guarda ni se envía a nadie.",
                textoBoton = "Continuar",
                onAceptar = {
                    explicando = false
                    pedirPermiso.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                },
                onCerrar = { explicando = false },
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        // Permiso negado: se avisa y el mapa sigue funcionando
        if (negado) {
            AvisoUbicacion(
                texto = "Sin permiso de ubicación. Puedes seguir usando el mapa; " +
                    "para ver tu posición, actívalo en Ajustes > Apps > Waya > Permisos.",
                textoBoton = "Entendido",
                onAceptar = { negado = false },
                onCerrar = null,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun AvisoUbicacion(
    texto: String,
    textoBoton: String,
    onAceptar: () -> Unit,
    onCerrar: (() -> Unit)?,          // null = sin botón "Ahora no"
    modifier: Modifier = Modifier
) {
    Card(modifier.padding(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(texto, style = MaterialTheme.typography.bodyMedium)
            Row(Modifier.align(Alignment.End)) {
                onCerrar?.let { TextButton(onClick = it) { Text("Ahora no") } }
                TextButton(onClick = onAceptar) { Text(textoBoton) }
            }
        }
    }
}
