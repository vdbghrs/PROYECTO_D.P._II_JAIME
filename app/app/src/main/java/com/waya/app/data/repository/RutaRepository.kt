package com.waya.app.data.repository

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import com.waya.app.data.model.Lugar
import com.waya.app.data.model.PeticionRuta
import com.waya.app.data.model.comoPuntoRuta
import com.waya.app.data.remote.OsrmApi
import com.waya.app.data.remote.RoutesApi
import com.waya.app.ui.comun.distanciaKm
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named

// Quién calculó la ruta (se muestra en la pantalla para ser transparentes)
enum class FuenteRuta(val texto: String, val porCalles: Boolean) {
    GOOGLE("Google Routes API", true),
    OSRM("OpenStreetMap (OSRM)", true),
    TELEFONO("calculada en el teléfono, en línea recta", false)
}

// Resultado listo para la pantalla
data class RutaOptima(
    val puntos: List<LatLng>,          // la línea que se dibuja en el mapa
    val distanciaKm: Double,
    val duracion: String,              // "35 min", "1 h 10 min" o "sin dato"
    val lugaresEnOrden: List<Lugar>,   // el orden propuesto
    val fuente: FuenteRuta
)

// Ruta óptima del itinerario, con 3 niveles para que la demostración nunca falle:
//  1. Google Routes API (si hay key), igual que el ejemplo del ingeniero.
//  2. OSRM de OpenStreetMap (sin key).
//  3. Cálculo en el teléfono (sin internet): mejor orden por distancia y líneas rectas.
// En todos: sale del primer lugar, termina en el último y se ordenan las paradas del medio.
class RutaRepository @Inject constructor(
    private val google: RoutesApi,
    private val osrm: OsrmApi,
    @param:Named("mapsKey") private val key: String
) {
    val tieneKey: Boolean get() = keyConfigurada(key)

    suspend fun rutaOptima(lugares: List<Lugar>): RutaOptima {
        require(lugares.size >= 2) { "Agrega al menos 2 lugares para calcular la ruta" }
        if (tieneKey) {
            try { return conGoogle(lugares) } catch (_: Exception) { /* sigue con el nivel 2 */ }
        }
        try { return conOsrm(lugares) } catch (_: Exception) { /* sigue con el nivel 3 */ }
        return enElTelefono(lugares)
    }

    private suspend fun conGoogle(lugares: List<Lugar>): RutaOptima {
        val intermedios = lugares.subList(1, lugares.size - 1)
        val peticion = PeticionRuta(
            origin = lugares.first().comoPuntoRuta(),
            destination = lugares.last().comoPuntoRuta(),
            intermediates = intermedios.map { it.comoPuntoRuta() },
            optimizeWaypointOrder = intermedios.size > 1
        )
        val ruta = google.calcularRuta(key, peticion).routes?.firstOrNull()
        val linea = ruta?.polyline?.encodedPolyline ?: error("Google no encontró ruta")
        return RutaOptima(
            puntos = PolyUtil.decode(linea),
            distanciaKm = (ruta.distanceMeters ?: 0) / 1000.0,
            duracion = textoDuracion(ruta.duration),
            lugaresEnOrden = ordenarSegunGoogle(lugares, ruta.ordenOptimizado),
            fuente = FuenteRuta.GOOGLE
        )
    }

    private suspend fun conOsrm(lugares: List<Lugar>): RutaOptima {
        // OSRM pide "longitud,latitud" separados por ";"
        val coordenadas = lugares.joinToString(";") {
            String.format(Locale.US, "%.6f,%.6f", it.longitud, it.latitud)
        }
        val respuesta = osrm.viaje(coordenadas)
        val viaje = respuesta.trips?.firstOrNull()
        val linea = viaje?.geometry
        if (respuesta.code != "Ok" || linea == null) error("OSRM no encontró ruta")
        return RutaOptima(
            puntos = PolyUtil.decode(linea),
            distanciaKm = (viaje.distance ?: 0.0) / 1000.0,
            duracion = textoDuracion(viaje.duration?.let { "${it}s" }),
            lugaresEnOrden = ordenarSegunOsrm(lugares, respuesta.waypoints?.map { it.waypoint_index }),
            fuente = FuenteRuta.OSRM
        )
    }

    private fun enElTelefono(lugares: List<Lugar>): RutaOptima {
        val orden = ordenOptimoLocal(lugares)
        return RutaOptima(
            puntos = orden.map { LatLng(it.latitud, it.longitud) },
            distanciaKm = distanciaTotalKm(orden),
            duracion = "sin dato",
            lugaresEnOrden = orden,
            fuente = FuenteRuta.TELEFONO
        )
    }
}

// --- Funciones simples para poder probarlas con JUnit (RutaOptimaTest) ---

// La key de ejemplo (local.defaults.properties) no sirve: hay que poner una real.
fun keyConfigurada(key: String): Boolean = key.isNotBlank() && key != "DEFAULT_API_KEY"

// "1534s" -> "26 min"; "4200s" -> "1 h 10 min"
fun textoDuracion(duracion: String?): String {
    val segundos = duracion?.removeSuffix("s")?.toDoubleOrNull()?.toLong() ?: return "sin dato"
    val minutos = (segundos + 59) / 60
    return if (minutos < 60) "$minutos min" else "${minutos / 60} h ${minutos % 60} min"
}

// Google devuelve el nuevo orden solo de las paradas del medio.
// El primero y el último lugar no se mueven.
fun ordenarSegunGoogle(lugares: List<Lugar>, orden: List<Int>?): List<Lugar> {
    if (lugares.size < 3 || orden == null) return lugares
    val medio = lugares.subList(1, lugares.size - 1)
    if (orden.sorted() != medio.indices.toList()) return lugares   // respuesta rara: no cambiar
    return listOf(lugares.first()) + orden.map { medio[it] } + lugares.last()
}

// OSRM dice, para cada lugar enviado, en qué posición del viaje quedó.
fun ordenarSegunOsrm(lugares: List<Lugar>, posiciones: List<Int?>?): List<Lugar> {
    if (posiciones == null || posiciones.size != lugares.size || posiciones.any { it == null }) return lugares
    if (posiciones.filterNotNull().sorted() != lugares.indices.toList()) return lugares
    return lugares.indices.sortedBy { posiciones[it] }.map { lugares[it] }
}

// Suma de las distancias en línea recta siguiendo el orden
fun distanciaTotalKm(lugares: List<Lugar>): Double =
    lugares.zipWithNext { a, b -> distanciaKm(a.latitud, a.longitud, b.latitud, b.longitud) }.sum()

// Nivel 3: prueba todos los órdenes de las paradas del medio y se queda con el más corto.
// Con hasta 8 paradas (40 320 órdenes) es instantáneo; con más, usa "el más cercano primero".
fun ordenOptimoLocal(lugares: List<Lugar>): List<Lugar> {
    if (lugares.size < 4) return lugares
    val inicio = lugares.first()
    val fin = lugares.last()
    val medio = lugares.subList(1, lugares.size - 1)
    if (medio.size > 8) return masCercanoPrimero(inicio, medio, fin)
    var mejor = lugares
    var mejorKm = distanciaTotalKm(lugares)
    permutaciones(medio).forEach { orden ->
        val candidato = listOf(inicio) + orden + fin
        val km = distanciaTotalKm(candidato)
        if (km < mejorKm - 1e-9) {
            mejor = candidato
            mejorKm = km
        }
    }
    return mejor
}

private fun masCercanoPrimero(inicio: Lugar, medio: List<Lugar>, fin: Lugar): List<Lugar> {
    val pendientes = medio.toMutableList()
    val ruta = mutableListOf(inicio)
    while (pendientes.isNotEmpty()) {
        val actual = ruta.last()
        val cercano = pendientes.minBy { distanciaKm(actual.latitud, actual.longitud, it.latitud, it.longitud) }
        ruta += cercano
        pendientes -= cercano
    }
    return ruta + fin
}

private fun <T> permutaciones(lista: List<T>): Sequence<List<T>> = sequence {
    if (lista.size <= 1) {
        yield(lista)
    } else {
        for (i in lista.indices) {
            val resto = lista.toMutableList().apply { removeAt(i) }
            for (p in permutaciones(resto)) yield(listOf(lista[i]) + p)
        }
    }
}
