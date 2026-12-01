package com.waya.app.data.local

import com.waya.app.data.model.Lugar

// DATOS DE PRUEBA: descripciones, coordenadas y calificaciones aproximadas,
// sin verificar. Más adelante estos datos vendrán del backend.
val lugaresDePrueba = listOf(
    Lugar(
        id = 1,
        nombre = "Islas Flotantes de los Uros",
        descripcion = "Islas hechas de totora sobre el lago Titicaca.",
        categoria = "Naturaleza",
        distrito = "Puno",
        latitud = -15.8200,
        longitud = -69.9700,
        calificacion = 4.6
    ),
    Lugar(
        id = 2,
        nombre = "Complejo Arqueológico de Sillustani",
        descripcion = "Chullpas o torres funerarias junto a la laguna Umayo.",
        categoria = "Patrimonio cultural",
        distrito = "Atuncolla",
        latitud = -15.7200,
        longitud = -70.1500,
        calificacion = 4.7
    ),
    Lugar(
        id = 3,
        nombre = "Isla Taquile",
        descripcion = "Isla conocida por sus tejidos y su cultura viva.",
        categoria = "Patrimonio cultural",
        distrito = "Amantaní",
        latitud = -15.7700,
        longitud = -69.6800,
        calificacion = 4.5
    ),
    Lugar(
        id = 4,
        nombre = "Mirador Cerrito de Huajsapata",
        descripcion = "Mirador con vista a la ciudad y a la bahía de Puno.",
        categoria = "Mirador",
        distrito = "Puno",
        latitud = -15.8450,
        longitud = -70.0300,
        calificacion = 4.3
    ),
    Lugar(
        id = 5,
        nombre = "Catedral de Puno",
        descripcion = "Templo colonial de piedra en la Plaza de Armas.",
        categoria = "Patrimonio cultural",
        distrito = "Puno",
        latitud = -15.8400,
        longitud = -70.0280,
        calificacion = 4.4
    )
)
