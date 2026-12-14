package com.waya.app.data.repository

import com.waya.app.data.model.Lugar
import com.waya.app.data.remote.ClienteApi
import com.waya.app.data.remote.WayaApi

// RF-09: favoritos del usuario. Se guardan en el backend, así no se pierden (CA-05).
class FavoritoRepository(private val api: WayaApi = ClienteApi.api) {
    suspend fun obtenerFavoritos(): List<Lugar> = api.obtenerFavoritos()
    suspend fun agregar(lugarId: Int) = api.agregarFavorito(lugarId)
    suspend fun quitar(lugarId: Int) = api.quitarFavorito(lugarId)
}
