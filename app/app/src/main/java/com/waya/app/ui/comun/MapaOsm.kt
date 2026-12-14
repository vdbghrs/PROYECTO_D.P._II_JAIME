package com.waya.app.ui.comun

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.google.android.gms.maps.model.LatLng
import com.waya.app.BuildConfig
import com.waya.app.data.repository.keyConfigurada
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import java.io.File

// ¿Qué mapa usa la app?
//  - Con key de Google en local.properties: Google Maps (como el ejemplo del ingeniero).
//  - Sin key: OpenStreetMap (osmdroid), gratis y sin key. Así el mapa nunca sale en gris.
val usarGoogleMaps: Boolean get() = keyConfigurada(BuildConfig.MAPS_API_KEY)

// Un marcador del mapa de OpenStreetMap
data class PuntoMapa(
    val posicion: LatLng,
    val titulo: String,
    val numero: Int? = null,          // si tiene número, se dibuja un círculo con ese número
    val color: Int? = null,           // color del círculo (ARGB)
    val onClick: (() -> Unit)? = null
)

// Mapa de OpenStreetMap para Compose (osmdroid es una View clásica: se usa con AndroidView).
// centrarEnMi: cada vez que cambia de valor, el mapa se mueve a la posición del usuario.
@Composable
fun MapaOsm(
    puntos: List<PuntoMapa>,
    centro: LatLng,
    zoom: Double,
    modifier: Modifier = Modifier,
    linea: List<LatLng> = emptyList(),
    lineaRecta: Boolean = false,
    mostrarMiUbicacion: Boolean = false,
    centrarEnMi: Int = 0
) {
    val contexto = LocalContext.current
    val mapa = remember { crearMapa(contexto, centro, zoom) }

    // El mapa necesita saber cuándo la pantalla se pausa o se reanuda
    val ciclo = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(ciclo) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> mapa.onResume()
                Lifecycle.Event.ON_PAUSE -> mapa.onPause()
                else -> Unit
            }
        }
        ciclo.addObserver(observador)
        onDispose {
            ciclo.removeObserver(observador)
            mapa.onDetach()
        }
    }

    AndroidView(factory = { mapa }, modifier = modifier) { vista ->
        dibujar(vista, puntos, linea, lineaRecta, mostrarMiUbicacion, centrarEnMi)
    }
}

private fun crearMapa(contexto: Context, centro: LatLng, zoom: Double): MapView {
    // Configuración de osmdroid: quién pide los mapas y dónde se guardan.
    // Los mapas ya vistos quedan guardados en el teléfono y se ven aunque falle la red.
    Configuration.getInstance().apply {
        userAgentValue = contexto.packageName
        osmdroidBasePath = File(contexto.filesDir, "osmdroid")
        osmdroidTileCache = File(contexto.filesDir, "osmdroid/mapas")
    }
    return MapView(contexto).apply {
        setTileSource(TileSourceFactory.MAPNIK)
        setMultiTouchControls(true)
        isTilesScaledToDpi = true                   // letras del mapa legibles en pantallas densas
        controller.setZoom(zoom)
        controller.setCenter(GeoPoint(centro.latitude, centro.longitude))
        overlays.add(CopyrightOverlay(contexto))   // "© OpenStreetMap contributors" (lo exige su licencia)
    }
}

private var ultimoCentrado = 0

@SuppressLint("MissingPermission")   // solo se activa si la pantalla ya tiene el permiso
private fun dibujar(
    mapa: MapView,
    puntos: List<PuntoMapa>,
    linea: List<LatLng>,
    lineaRecta: Boolean,
    mostrarMiUbicacion: Boolean,
    centrarEnMi: Int
) {
    val contexto = mapa.context
    // Se quitan los marcadores y la línea anteriores (se dejan el copyright y "mi ubicación")
    mapa.overlays.removeAll { it is Marker || it is Polyline }

    if (linea.isNotEmpty()) {
        mapa.overlays.add(Polyline(mapa).apply {
            setPoints(linea.map { GeoPoint(it.latitude, it.longitude) })
            outlinePaint.color = 0xFF1A73E8.toInt()
            outlinePaint.strokeWidth = 12f
            if (lineaRecta) outlinePaint.pathEffect = android.graphics.DashPathEffect(floatArrayOf(30f, 20f), 0f)
        })
        // Cuando llega una ruta nueva, el mapa se acerca para mostrarla completa
        if (mapa.tag != linea) {
            mapa.tag = linea
            val ruta = BoundingBox.fromGeoPoints(linea.map { GeoPoint(it.latitude, it.longitude) })
            val alto = ruta.latNorth - ruta.latSouth
            val ancho = ruta.lonEast - ruta.lonWest
            // Se agranda la caja hacia abajo: la tarjeta de la pantalla tapa la mitad inferior
            val caja = BoundingBox(
                ruta.latNorth + alto * 0.15, ruta.lonEast + ancho * 0.15,
                ruta.latSouth - alto * 1.1, ruta.lonWest - ancho * 0.15
            )
            mapa.post { mapa.zoomToBoundingBox(caja, true) }
        }
    }

    puntos.forEach { punto ->
        mapa.overlays.add(Marker(mapa).apply {
            position = GeoPoint(punto.posicion.latitude, punto.posicion.longitude)
            title = punto.titulo
            // Círculo de color (con número en las paradas de una ruta)
            icon = iconoNumerado(contexto, punto.numero, punto.color ?: 0xFFD32F2F.toInt())
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            punto.onClick?.let { accion ->
                setOnMarkerClickListener { _, _ -> accion(); true }
            }
        })
    }

    // Mi ubicación (punto del usuario), solo con permiso
    val actual = mapa.overlays.filterIsInstance<MyLocationNewOverlay>().firstOrNull()
    if (mostrarMiUbicacion && actual == null) {
        mapa.overlays.add(MyLocationNewOverlay(GpsMyLocationProvider(contexto), mapa).apply {
            enableMyLocation()
        })
    } else if (!mostrarMiUbicacion && actual != null) {
        actual.disableMyLocation()
        mapa.overlays.remove(actual)
    }
    // "Mi ubicación" siempre encima de los marcadores
    mapa.overlays.filterIsInstance<MyLocationNewOverlay>().firstOrNull()?.let {
        mapa.overlays.remove(it)
        mapa.overlays.add(it)
    }
    if (centrarEnMi != ultimoCentrado) {
        ultimoCentrado = centrarEnMi
        mapa.overlays.filterIsInstance<MyLocationNewOverlay>().firstOrNull()?.myLocation?.let {
            mapa.controller.animateTo(it)
        }
    }
    mapa.invalidate()
}

// Círculo de color con borde blanco; si hay número, lo escribe en blanco (paradas de la ruta)
private fun iconoNumerado(contexto: Context, numero: Int?, color: Int): BitmapDrawable {
    val lado = ((if (numero == null) 22 else 36) * contexto.resources.displayMetrics.density).toInt()
    val bitmap = Bitmap.createBitmap(lado, lado, Bitmap.Config.ARGB_8888)
    val lienzo = Canvas(bitmap)
    val pintura = Paint(Paint.ANTI_ALIAS_FLAG)
    pintura.color = android.graphics.Color.WHITE
    lienzo.drawCircle(lado / 2f, lado / 2f, lado / 2f, pintura)
    pintura.color = color
    lienzo.drawCircle(lado / 2f, lado / 2f, lado / 2f - lado * 0.08f, pintura)
    if (numero == null) return BitmapDrawable(contexto.resources, bitmap)
    pintura.color = android.graphics.Color.WHITE
    pintura.textSize = lado * 0.5f
    pintura.textAlign = Paint.Align.CENTER
    pintura.isFakeBoldText = true
    lienzo.drawText(numero.toString(), lado / 2f, lado / 2f - (pintura.descent() + pintura.ascent()) / 2, pintura)
    return BitmapDrawable(contexto.resources, bitmap)
}
