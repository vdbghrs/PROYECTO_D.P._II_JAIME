package com.waya.app.data.model

// Un lugar turístico de Puno (atractivo o negocio).
// "data class" = clase que solo guarda datos.
data class Lugar(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val categoria: String,
    val distrito: String,
    val latitud: Double,
    val longitud: Double,
    val calificacion: Double
)
