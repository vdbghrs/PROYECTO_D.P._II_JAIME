package com.waya.app.data.model

import com.google.gson.annotations.SerializedName

// Datos que se envían y reciben de la Routes API de Google (computeRoutes).
// Misma estructura que el ejemplo del ingeniero (Sample_Maps_Routes).

data class PeticionRuta(
    val origin: PuntoRuta,
    val destination: PuntoRuta,
    val intermediates: List<PuntoRuta> = emptyList(),
    val travelMode: String = "DRIVE",
    val routingPreference: String = "TRAFFIC_AWARE",
    val optimizeWaypointOrder: Boolean = true,   // Google elige el mejor orden de las paradas
    val languageCode: String = "es-419"
)

data class PuntoRuta(val location: UbicacionRuta)
data class UbicacionRuta(val latLng: CoordenadaRuta)
data class CoordenadaRuta(val latitude: Double, val longitude: Double)

data class RespuestaRuta(val routes: List<RutaGoogle>?)

data class RutaGoogle(
    val distanceMeters: Int?,
    val duration: String?,                       // por ejemplo "1534s"
    val polyline: LineaRuta?,
    @SerializedName("optimizedIntermediateWaypointIndex")
    val ordenOptimizado: List<Int>?              // nuevo orden de las paradas intermedias
)

data class LineaRuta(val encodedPolyline: String?)

fun Lugar.comoPuntoRuta() = PuntoRuta(UbicacionRuta(CoordenadaRuta(latitud, longitud)))
