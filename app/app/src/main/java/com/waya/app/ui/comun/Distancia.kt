package com.waya.app.ui.comun

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// Distancia del usuario al lugar (módulo 4 del PDF: "cálculo de distancia").
// Se calcula en el teléfono: la ubicación del usuario NO se envía ni se guarda (RNF-05).

private const val RADIO_TIERRA_KM = 6371.0

// Fórmula de Haversine: distancia en línea recta entre dos puntos (lat/lng en grados).
// Función simple, sin Android, para poder probarla con JUnit (DistanciaTest).
fun distanciaKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2) * sin(dLng / 2)
    return RADIO_TIERRA_KM * 2 * atan2(sqrt(a), sqrt(1 - a))
}

// "A 850 m de ti" o "A 12.4 km de ti"
fun textoDistancia(km: Double): String =
    if (km < 1) "A ${(km * 1000).toInt()} m de ti"
    else "A ${"%.1f".format(java.util.Locale.US, km)} km de ti"

// ¿El usuario ya dio permiso de ubicación? (se pide en el Mapa, con explicación: RNF-05)
fun tienePermisoUbicacion(context: Context): Boolean =
    listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        .any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }

// Última ubicación conocida del teléfono, solo si el usuario ya dio el permiso.
// Si no hay permiso o no hay señal, devuelve null y la app no muestra distancia.
@SuppressLint("MissingPermission")   // el permiso se revisa en la línea de abajo
fun ultimaUbicacion(context: Context): Pair<Double, Double>? {
    if (!tienePermisoUbicacion(context)) return null
    val gestor = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val ubicacion = gestor.getProviders(true)
        .mapNotNull { runCatching { gestor.getLastKnownLocation(it) }.getOrNull() }
        .maxByOrNull { it.time }
        ?: return null
    return ubicacion.latitude to ubicacion.longitude
}

// Pide UNA ubicación actual (si no había una guardada). Solo con permiso.
// Cuando llega, llama a alRecibir; si no hay señal, no pasa nada.
@SuppressLint("MissingPermission")   // el permiso se revisa en la línea de abajo
fun pedirUbicacionActual(context: Context, alRecibir: (Pair<Double, Double>) -> Unit) {
    if (!tienePermisoUbicacion(context)) return
    val gestor = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return
    val proveedor = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        .firstOrNull { gestor.isProviderEnabled(it) } ?: return
    LocationManagerCompat.getCurrentLocation(
        gestor, proveedor, null as android.os.CancellationSignal?, ContextCompat.getMainExecutor(context),
        androidx.core.util.Consumer<android.location.Location?> { ubicacion ->
            ubicacion?.let { alRecibir(it.latitude to it.longitude) }
        }
    )
}
