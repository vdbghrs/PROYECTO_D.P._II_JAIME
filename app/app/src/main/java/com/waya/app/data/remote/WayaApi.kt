package com.waya.app.data.remote

import com.waya.app.data.model.DatosItinerario
import com.waya.app.data.model.DatosNuevaPassword
import com.waya.app.data.model.DatosPassword
import com.waya.app.data.model.DatosRol
import com.waya.app.data.model.EstadoResena
import com.waya.app.data.model.Negocio
import com.waya.app.data.model.UsuarioAdmin
import com.waya.app.data.model.DatosLogin
import com.waya.app.data.model.DatosRegistro
import com.waya.app.data.model.DatosResena
import com.waya.app.data.model.Itinerario
import com.waya.app.data.model.Lugar
import com.waya.app.data.model.LugarParaAgregar
import com.waya.app.data.model.NuevoOrden
import com.waya.app.data.model.RespuestaSesion
import com.waya.app.data.model.ResumenResenas
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Los endpoints del backend (backend/src/routes/).
// Retrofit escribe el código que hace la petición HTTP y Gson convierte el JSON en objetos.
// Las rutas que piden sesión reciben el token automáticamente (ver ClienteApi).
interface WayaApi {

    // ---- Lugares (RF-02, RF-03) ----
    @GET("lugares")
    suspend fun obtenerLugares(): List<Lugar>

    @GET("lugares/{id}")
    suspend fun obtenerLugar(@Path("id") id: Int): Lugar

    // ---- Recomendaciones (RF-12) ----
    @GET("recomendaciones")
    suspend fun obtenerRecomendaciones(): List<Lugar>

    // ---- Sesión (RF-01) ----
    @POST("auth/login")
    suspend fun login(@Body datos: DatosLogin): RespuestaSesion

    @POST("auth/registro")
    suspend fun registro(@Body datos: DatosRegistro): RespuestaSesion

    // ---- Favoritos (RF-09) ----
    @GET("favoritos")
    suspend fun obtenerFavoritos(): List<Lugar>

    @POST("favoritos/{lugarId}")
    suspend fun agregarFavorito(@Path("lugarId") lugarId: Int)

    @DELETE("favoritos/{lugarId}")
    suspend fun quitarFavorito(@Path("lugarId") lugarId: Int)

    // ---- Itinerarios (RF-07, RF-08) ----
    @GET("itinerarios")
    suspend fun obtenerItinerarios(): List<Itinerario>

    @GET("itinerarios/{id}")
    suspend fun obtenerItinerario(@Path("id") id: Int): Itinerario

    @POST("itinerarios")
    suspend fun crearItinerario(@Body datos: DatosItinerario): Itinerario

    @PUT("itinerarios/{id}")
    suspend fun editarItinerario(@Path("id") id: Int, @Body datos: DatosItinerario): Itinerario

    @DELETE("itinerarios/{id}")
    suspend fun eliminarItinerario(@Path("id") id: Int)

    @POST("itinerarios/{id}/lugares")
    suspend fun agregarLugarAItinerario(
        @Path("id") id: Int,
        @Body datos: LugarParaAgregar
    ): Itinerario

    @DELETE("itinerarios/{id}/lugares/{lugarId}")
    suspend fun quitarLugarDeItinerario(
        @Path("id") id: Int,
        @Path("lugarId") lugarId: Int
    ): Itinerario

    @PUT("itinerarios/{id}/orden")
    suspend fun reordenarItinerario(@Path("id") id: Int, @Body orden: NuevoOrden): Itinerario

    // ---- Reseñas (RF-10, RF-11) ----
    @GET("lugares/{id}/resenas")
    suspend fun obtenerResenas(@Path("id") lugarId: Int): ResumenResenas

    @POST("lugares/{id}/resenas")
    suspend fun guardarResena(@Path("id") lugarId: Int, @Body datos: DatosResena): ResumenResenas

    @DELETE("resenas/{id}")
    suspend fun eliminarResena(@Path("id") resenaId: Int)

    // ---- Cuenta (RF-01) ----
    @PUT("auth/password")
    suspend fun cambiarPassword(@Body datos: DatosPassword)

    // ---- Responsable de negocio y administrador (RF-13, RF-14) ----
    @GET("auth/negocios")
    suspend fun misNegocios(): List<Negocio>

    @PUT("lugares/{id}")
    suspend fun actualizarLugar(@Path("id") id: Int, @Body cambios: Map<String, String>): Lugar

    @PATCH("resenas/{id}/estado")
    suspend fun moderarResena(@Path("id") resenaId: Int, @Body estado: EstadoResena)

    @GET("admin/usuarios")
    suspend fun listarUsuarios(): List<UsuarioAdmin>

    @PUT("admin/usuarios/{id}/rol")
    suspend fun cambiarRol(@Path("id") usuarioId: String, @Body datos: DatosRol)

    @PUT("admin/usuarios/{id}/password")
    suspend fun restablecerPassword(@Path("id") usuarioId: String, @Body datos: DatosNuevaPassword)
}
