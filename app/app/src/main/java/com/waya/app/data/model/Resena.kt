package com.waya.app.data.model

// Una reseña de un lugar (RF-10).
data class Resena(
    val id: Int,
    val puntuacion: Int,          // de 1 a 5 estrellas
    val comentario: String,
    val estado: String,           // "publicada" u "oculta" (moderada por el administrador)
    val autor: String,
    val fecha: String,
    val esMia: Boolean            // true si la escribió el usuario de la sesión
)

// Promedio y reseñas de un lugar. El promedio lo calcula el backend (RF-11).
data class ResumenResenas(
    val promedio: Double?,        // null si todavía no hay reseñas
    val total: Int,
    val resenas: List<Resena>
)

// Lo que la app envía al backend
data class DatosResena(val puntuacion: Int, val comentario: String)
