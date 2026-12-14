package com.waya.app.data.repository

import com.waya.app.data.model.DatosResena
import com.waya.app.data.model.ResumenResenas
import com.waya.app.data.remote.ClienteApi
import com.waya.app.data.remote.WayaApi

// RF-10 y RF-11: reseñas de un lugar y su promedio (lo calcula el backend).
class ResenaRepository(private val api: WayaApi = ClienteApi.api) {
    suspend fun obtenerResumen(lugarId: Int): ResumenResenas = api.obtenerResenas(lugarId)

    // Crea la reseña o edita la que ya tenía el usuario (regla: una por lugar)
    suspend fun guardar(lugarId: Int, puntuacion: Int, comentario: String): ResumenResenas =
        api.guardarResena(lugarId, DatosResena(puntuacion, comentario.trim()))

    suspend fun eliminar(resenaId: Int) = api.eliminarResena(resenaId)
}
