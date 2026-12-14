package com.waya.app.data.remote

import com.waya.app.data.model.PeticionRuta
import com.waya.app.data.model.RespuestaRuta
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

// Routes API de Google: calcula la ruta óptima entre los lugares del itinerario.
// La key es la misma MAPS_API_KEY de local.properties (debe tener habilitada "Routes API").
interface RoutesApi {
    @POST("directions/v2:computeRoutes")
    suspend fun calcularRuta(
        @Header("X-Goog-Api-Key") key: String,
        @Body peticion: PeticionRuta,
        // Pedimos solo los campos que usamos (Google cobra y responde según estos campos)
        @Header("X-Goog-FieldMask") campos: String =
            "routes.duration,routes.distanceMeters,routes.polyline.encodedPolyline," +
                "routes.optimizedIntermediateWaypointIndex"
    ): RespuestaRuta
}
