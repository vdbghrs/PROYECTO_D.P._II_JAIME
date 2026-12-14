package com.waya.app.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

// Nivel 2 de la ruta: OSRM (Open Source Routing Machine), con los mapas de OpenStreetMap.
// Servicio público y gratuito, SIN key. Solo para uso ligero (como una demostración).
// Se le envían únicamente las coordenadas de los lugares turísticos, nunca las del usuario.
interface OsrmApi {
    // "trip" = viaje que pasa por todos los puntos en el mejor orden.
    // source=first y destination=last: la salida y la llegada no se mueven.
    @GET("trip/v1/driving/{coordenadas}")
    suspend fun viaje(
        @Path("coordenadas", encoded = true) coordenadas: String,   // "lng,lat;lng,lat;..."
        @Query("source") salida: String = "first",
        @Query("destination") llegada: String = "last",
        @Query("roundtrip") idaYVuelta: Boolean = false,
        @Query("overview") detalle: String = "full",
        @Query("geometries") formato: String = "polyline"        // mismo formato que Google
    ): RespuestaOsrm

    companion object {
        fun crear(): OsrmApi = Retrofit.Builder()
            .baseUrl("https://router.project-osrm.org/")
            .client(
                OkHttpClient.Builder()
                    // Si no responde rápido, la app pasa al nivel 3 (cálculo en el teléfono)
                    .connectTimeout(6, TimeUnit.SECONDS)
                    .readTimeout(8, TimeUnit.SECONDS)
                    .addInterceptor { cadena ->
                        cadena.proceed(
                            cadena.request().newBuilder()
                                .header("User-Agent", "Waya/1.0 (app academica UNA Puno)")
                                .build()
                        )
                    }
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OsrmApi::class.java)
    }
}

data class RespuestaOsrm(
    val code: String?,
    val trips: List<ViajeOsrm>?,
    val waypoints: List<ParadaOsrm>?
)

data class ViajeOsrm(val geometry: String?, val distance: Double?, val duration: Double?)

// waypoint_index = en qué posición del viaje quedó este punto
data class ParadaOsrm(val waypoint_index: Int?)
