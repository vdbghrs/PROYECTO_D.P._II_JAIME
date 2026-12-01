package com.waya.app.data.repository

import com.waya.app.data.local.lugaresDePrueba
import com.waya.app.data.model.Lugar

// El repositorio es la única puerta para pedir lugares.
// El ViewModel no sabe si los datos vienen de una lista de prueba o del backend.
interface LugarRepository {
    suspend fun obtenerLugares(): List<Lugar>

    // Devuelve un lugar por su id, o null si no existe
    suspend fun obtenerLugar(id: Int): Lugar?
}

// Implementación con datos de prueba.
// Más adelante se creará otra que pida los datos al backend con Retrofit,
// y el resto de la app no tendrá que cambiar.
class LugarRepositoryPrueba : LugarRepository {
    override suspend fun obtenerLugares(): List<Lugar> = lugaresDePrueba

    override suspend fun obtenerLugar(id: Int): Lugar? =
        lugaresDePrueba.find { it.id == id }
}
