package com.waya.app.data.repository

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import com.waya.app.data.model.Lugar
import com.waya.app.data.model.PeticionRuta
import com.waya.app.data.model.comoPuntoRuta
import com.waya.app.data.remote.RoutesApi
import javax.inject.Inject
import javax.inject.Named

// Resultado listo para la pantalla
data class RutaOptima(
    val puntos: List<LatLng>,          // la línea que se dibuja en el mapa
    val distanciaKm: Double,
    val duracion: String,              // "35 min", "1 h 10 min"
    val lugaresEnOrden: List<Lugar>    // el orden que propone Google
)

// Pide a Google la ruta óptima: sale del primer lugar, termina en el último
// y Google ordena las paradas del medio para recorrer menos (como en el ejemplo del ingeniero).
class RutaRepository @Inject constructor(
    private val api: RoutesApi,
    @param:Named("mapsKey") private val key: String
) {
    val tieneKey: Boolean get() = keyConfigurada(key)

    suspend fun rutaOptima(lugares: List<Lugar>): RutaOptima {
        require(lugares.size >= 2) { "Agrega al menos 2 lugares al itinerario" }
        val intermedios = lugares.subList(1, lugares.size - 1)
        val peticion = PeticionRuta(
            origin = lugares.first().comoPuntoRuta(),
            destination = lugares.last().comoPuntoRuta(),
            intermediates = intermedios.map { it.comoPuntoRuta() },
            optimizeWaypointOrder = intermedios.size > 1
        )
        val ruta = api.calcularRuta(key, peticion).routes?.firstOrNull()
        val linea = ruta?.polyline?.encodedPolyline
            ?: throw IllegalStateException(
                "Google no encontró una ruta por carretera entre estos lugares " +
                    "(por ejemplo, las islas solo se visitan en bote)"
            )
        return RutaOptima(
            puntos = PolyUtil.decode(linea),
            distanciaKm = (ruta.distanceMeters ?: 0) / 1000.0,
            duracion = textoDuracion(ruta.duration),
            lugaresEnOrden = ordenarSegunGoogle(lugares, ruta.ordenOptimizado)
        )
    }
}

// --- Funciones simples para poder probarlas con JUnit ---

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
