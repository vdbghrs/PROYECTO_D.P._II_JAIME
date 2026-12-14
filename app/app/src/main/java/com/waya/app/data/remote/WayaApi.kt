package com.waya.app.data.remote

import com.waya.app.data.model.Lugar
import retrofit2.http.GET
import retrofit2.http.Path

// Los endpoints del backend (backend/src/routes/lugares.routes.js).
// Retrofit escribe el código que hace la petición HTTP y Gson convierte el JSON en Lugar.
interface WayaApi {

    // GET http://.../api/lugares
    @GET("lugares")
    suspend fun obtenerLugares(): List<Lugar>

    // GET http://.../api/lugares/3
    @GET("lugares/{id}")
    suspend fun obtenerLugar(@Path("id") id: Int): Lugar
}
