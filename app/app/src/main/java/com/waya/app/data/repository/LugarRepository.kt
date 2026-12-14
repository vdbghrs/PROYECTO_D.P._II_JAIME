package com.waya.app.data.repository

import com.waya.app.data.local.lugaresDePrueba
import com.waya.app.data.model.Lugar
import com.waya.app.data.remote.WayaApi
import retrofit2.HttpException
import javax.inject.Inject

// El repositorio es la única puerta para pedir lugares.
// El ViewModel no sabe si los datos vienen de una lista de prueba o del backend.
interface LugarRepository {
    suspend fun obtenerLugares(): List<Lugar>

    // Devuelve un lugar por su id, o null si no existe
    suspend fun obtenerLugar(id: Int): Lugar?

    // RF-12: lugares recomendados (con sesión, según los favoritos del usuario)
    suspend fun obtenerRecomendaciones(): List<Lugar>
}

// Implementación que pide los datos al backend con Retrofit (Paso 9b).
// Es la que usa la app. Si el backend no responde, el ViewModel muestra Error + Reintentar.
// Hilt la entrega cuando un ViewModel pide LugarRepository (ver di/ModuloDatos.kt).
class LugarRepositoryRemoto @Inject constructor(
    private val api: WayaApi
) : LugarRepository {
    override suspend fun obtenerLugares(): List<Lugar> = api.obtenerLugares()

    override suspend fun obtenerLugar(id: Int): Lugar? =
        try {
            api.obtenerLugar(id)
        } catch (e: HttpException) {
            if (e.code() == 404) null else throw e   // 404 = el lugar no existe
        }

    override suspend fun obtenerRecomendaciones(): List<Lugar> = api.obtenerRecomendaciones()
}

// Implementación con datos de prueba (sin internet).
// Se usa en las vistas previas y sirve para probar sin backend.
class LugarRepositoryPrueba : LugarRepository {
    override suspend fun obtenerLugares(): List<Lugar> = lugaresDePrueba

    override suspend fun obtenerLugar(id: Int): Lugar? =
        lugaresDePrueba.find { it.id == id }

    // Sin backend: los 5 con mejor calificación (la misma regla del backend para visitantes)
    override suspend fun obtenerRecomendaciones(): List<Lugar> =
        lugaresDePrueba.sortedByDescending { it.calificacion }.take(5)
            .map { it.copy(motivo = "Mejor valorado") }
}
