package com.waya.app.data.repository

import com.waya.app.data.model.Lugar
import com.waya.app.data.remote.WayaApi
import javax.inject.Inject

// RF-09: favoritos del usuario. Se guardan en el backend, así no se pierden (CA-05).
class FavoritoRepository @Inject constructor(private val api: WayaApi) {
    suspend fun obtenerFavoritos(): List<Lugar> = api.obtenerFavoritos()
    suspend fun agregar(lugarId: Int) = api.agregarFavorito(lugarId)
    suspend fun quitar(lugarId: Int) = api.quitarFavorito(lugarId)
}
