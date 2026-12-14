package com.waya.app.ui.navegacion

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.ui.graphics.vector.ImageVector

// Cada pantalla tiene una "ruta": un texto que funciona como su dirección.
object Rutas {
    const val INICIO = "inicio"
    const val LUGARES = "lugares"
    const val DETALLE = "detalle/{lugarId}"   // {lugarId} se reemplaza por el número
    const val MAPA = "mapa"
    const val ITINERARIOS = "itinerarios"
    const val ITINERARIO_DETALLE = "itinerario/{itinerarioId}"
    const val PERFIL = "perfil"
    const val ITINERARIO_RUTA = "itinerario/{itinerarioId}/ruta"   // ruta óptima en el mapa
    const val ADMIN_USUARIOS = "admin/usuarios"   // RF-14: solo administrador

    // Arma la ruta real del detalle, por ejemplo "detalle/3"
    fun detalle(lugarId: Int) = "detalle/$lugarId"

    // Arma la ruta real del detalle de un itinerario, por ejemplo "itinerario/2"
    fun itinerario(itinerarioId: Int) = "itinerario/$itinerarioId"
    fun rutaItinerario(itinerarioId: Int) = "itinerario/$itinerarioId/ruta"
}

// Una pestaña de la barra inferior: su ruta, el texto y el ícono.
data class Pestana(
    val ruta: String,
    val titulo: String,
    val icono: ImageVector
)

// Las 4 pestañas de la barra inferior (módulos del PDF).
val pestanas = listOf(
    Pestana(Rutas.INICIO, "Inicio", Icons.Filled.Home),
    Pestana(Rutas.MAPA, "Mapa", Icons.Filled.Place),                  // Módulo 4, RF-05
    Pestana(Rutas.ITINERARIOS, "Itinerarios", Icons.Filled.DateRange), // Módulo 5, RF-07
    Pestana(Rutas.PERFIL, "Perfil", Icons.Filled.Person)              // Módulo 1, RF-01, RF-09
)
