package com.waya.app.data.repository

import com.waya.app.data.model.DatosItinerario
import com.waya.app.data.model.Itinerario
import com.waya.app.data.model.LugarParaAgregar
import com.waya.app.data.model.NuevoOrden
import com.waya.app.data.remote.ClienteApi
import com.waya.app.data.remote.WayaApi

// RF-07 y RF-08: itinerarios del usuario y sus lugares en orden.
class ItinerarioRepository(private val api: WayaApi = ClienteApi.api) {
    suspend fun obtenerItinerarios(): List<Itinerario> = api.obtenerItinerarios()
    suspend fun obtenerItinerario(id: Int): Itinerario = api.obtenerItinerario(id)

    suspend fun crear(titulo: String, fecha: String?): Itinerario =
        api.crearItinerario(DatosItinerario(titulo.trim(), fecha))

    suspend fun editar(id: Int, titulo: String, fecha: String?): Itinerario =
        api.editarItinerario(id, DatosItinerario(titulo.trim(), fecha))

    suspend fun eliminar(id: Int) = api.eliminarItinerario(id)

    suspend fun agregarLugar(id: Int, lugarId: Int): Itinerario =
        api.agregarLugarAItinerario(id, LugarParaAgregar(lugarId))

    suspend fun quitarLugar(id: Int, lugarId: Int): Itinerario =
        api.quitarLugarDeItinerario(id, lugarId)

    suspend fun reordenar(id: Int, lugaresEnOrden: List<Int>): Itinerario =
        api.reordenarItinerario(id, NuevoOrden(lugaresEnOrden))
}
