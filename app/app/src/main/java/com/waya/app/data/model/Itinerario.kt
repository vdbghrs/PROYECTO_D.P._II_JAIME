package com.waya.app.data.model

// Un plan de visita del usuario (RF-07), con sus lugares en orden (RF-08).
data class Itinerario(
    val id: Int,
    val titulo: String,
    val fecha: String?,          // AAAA-MM-DD o null si no tiene fecha
    val lugares: List<Lugar>     // en el orden de visita
)

// Lo que la app envía al backend
data class DatosItinerario(val titulo: String, val fecha: String?)
data class LugarParaAgregar(val lugarId: Int)
data class NuevoOrden(val lugares: List<Int>)
