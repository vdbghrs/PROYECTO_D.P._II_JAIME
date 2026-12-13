package com.waya.app.data.local

import com.waya.app.data.model.Lugar
import com.waya.app.data.model.TipoLugar

// DATOS DE PRUEBA: descripciones, coordenadas, calificaciones y horarios
// aproximados, sin verificar. Los negocios son FICTICIOS (prefijo "Demo:").
// Más adelante estos datos vendrán del backend.
val lugaresDePrueba = listOf(
    Lugar(
        id = 1,
        nombre = "Islas Flotantes de los Uros",
        tipo = TipoLugar.ATRACTIVO,
        descripcion = "Islas hechas de totora sobre el lago Titicaca.",
        categoria = "Naturaleza",
        distrito = "Puno",
        latitud = -15.8200,
        longitud = -69.9700,
        calificacion = 4.6,
        recomendaciones = "Salir desde el puerto de Puno por la mañana. " +
            "Llevar bloqueador y abrigo. Preguntar el precio total antes de embarcar.",
        ultimaActualizacion = "01/12/2026"
    ),
    Lugar(
        id = 2,
        nombre = "Complejo Arqueológico de Sillustani",
        tipo = TipoLugar.ATRACTIVO,
        descripcion = "Chullpas o torres funerarias junto a la laguna Umayo.",
        categoria = "Patrimonio cultural",
        distrito = "Atuncolla",
        latitud = -15.7200,
        longitud = -70.1500,
        calificacion = 4.7,
        recomendaciones = "Ideal por la tarde. Caminar despacio por la altura.",
        ultimaActualizacion = "01/12/2026"
    ),
    Lugar(
        id = 3,
        nombre = "Isla Taquile",
        tipo = TipoLugar.ATRACTIVO,
        descripcion = "Isla conocida por sus tejidos y su cultura viva.",
        categoria = "Patrimonio cultural",
        distrito = "Amantaní",
        latitud = -15.7700,
        longitud = -69.6800,
        calificacion = 4.5,
        recomendaciones = "Viaje largo en bote: salir temprano. La señal de celular es intermitente.",
        ultimaActualizacion = "01/12/2026"
    ),
    Lugar(
        id = 4,
        nombre = "Mirador Cerrito de Huajsapata",
        tipo = TipoLugar.ATRACTIVO,
        descripcion = "Mirador con vista a la ciudad y a la bahía de Puno.",
        categoria = "Mirador",
        distrito = "Puno",
        latitud = -15.8450,
        longitud = -70.0300,
        calificacion = 4.3,
        recomendaciones = "Subir de día y acompañado.",
        ultimaActualizacion = "01/12/2026"
    ),
    Lugar(
        id = 5,
        nombre = "Catedral de Puno",
        tipo = TipoLugar.ATRACTIVO,
        descripcion = "Templo colonial de piedra en la Plaza de Armas.",
        categoria = "Patrimonio cultural",
        distrito = "Puno",
        latitud = -15.8400,
        longitud = -70.0280,
        calificacion = 4.4,
        ultimaActualizacion = "01/12/2026"
    ),
    Lugar(
        id = 6,
        nombre = "Demo: Restaurante Altiplano",
        tipo = TipoLugar.NEGOCIO,
        descripcion = "Negocio ficticio para probar la app: comida típica puneña.",
        categoria = "Gastronomía",
        distrito = "Puno",
        latitud = -15.8410,
        longitud = -70.0270,
        calificacion = 4.2,
        direccion = "Dirección de prueba, Puno",
        horario = "Lun a sáb, 12:00 a 21:00",
        telefono = "000 000 000",
        ultimaActualizacion = "01/12/2026"
    ),
    Lugar(
        id = 7,
        nombre = "Demo: Hospedaje Titicaca",
        tipo = TipoLugar.NEGOCIO,
        descripcion = "Negocio ficticio para probar la app: hospedaje cerca del puerto.",
        categoria = "Hospedaje",
        distrito = "Puno",
        latitud = -15.8380,
        longitud = -70.0180,
        calificacion = 4.0,
        direccion = "Dirección de prueba, Puno",
        horario = "Atención las 24 horas",
        telefono = "000 000 000",
        ultimaActualizacion = "01/12/2026"
    ),
    // Atractivos poco visibles: según la investigación, el turismo se concentra en Uros
    Lugar(
        id = 8,
        nombre = "Isla Amantaní",
        tipo = TipoLugar.ATRACTIVO,
        descripcion = "Isla del lago Titicaca, al norte de Taquile, con comunidades agrícolas y tejido tradicional.",
        categoria = "Turismo comunitario",
        distrito = "Amantaní",
        latitud = -15.6650,
        longitud = -69.7107,
        calificacion = 4.5,
        recomendaciones = "Se llega en bote: confirmar horarios de ida y vuelta. Llevar abrigo. " +
            "Caminar despacio por la altura.",
        ultimaActualizacion = "03/12/2026"
    ),
    Lugar(
        id = 9,
        nombre = "Llachón",
        tipo = TipoLugar.ATRACTIVO,
        descripcion = "Comunidad rural de la península de Capachica, a orillas del lago Titicaca.",
        categoria = "Turismo comunitario",
        distrito = "Capachica",
        latitud = -15.7229,
        longitud = -69.7839,
        calificacion = 4.4,
        recomendaciones = "Se llega por carretera o en bote. " +
            "Coordinar la visita con la comunidad antes de viajar.",
        ultimaActualizacion = "03/12/2026"
    ),
    Lugar(
        id = 10,
        nombre = "Chucuito e Inca Uyo",
        tipo = TipoLugar.ATRACTIVO,
        descripcion = "Pueblo con templos coloniales y el sitio arqueológico Inca Uyo, a unos 18 km de Puno.",
        categoria = "Patrimonio cultural",
        distrito = "Chucuito",
        latitud = -15.8922,
        longitud = -69.8888,
        calificacion = 4.2,
        recomendaciones = "Se puede visitar en medio día desde Puno. " +
            "Confirmar el horario de los templos.",
        ultimaActualizacion = "03/12/2026"
    ),
    Lugar(
        id = 11,
        nombre = "Templos coloniales de Juli",
        tipo = TipoLugar.ATRACTIVO,
        descripcion = "Ciudad a orillas del lago, llamada \"pequeña Roma de América\" por sus cuatro templos coloniales.",
        categoria = "Patrimonio cultural",
        distrito = "Juli",
        latitud = -16.2133,
        longitud = -69.4592,
        calificacion = 4.3,
        recomendaciones = "Está lejos de Puno: salir temprano. " +
            "Confirmar qué templos están abiertos.",
        ultimaActualizacion = "03/12/2026"
    ),
    Lugar(
        id = 12,
        nombre = "Chullpas de Cutimbo",
        tipo = TipoLugar.ATRACTIVO,
        descripcion = "Torres funerarias sobre una meseta, a más de 4000 metros de altura.",
        categoria = "Patrimonio cultural",
        distrito = "Pichacani",
        latitud = -16.0208,
        longitud = -70.0022,
        calificacion = 4.3,
        recomendaciones = "Subir despacio por la altura. " +
            "Llevar agua y abrigo, y acordar el transporte de regreso.",
        ultimaActualizacion = "03/12/2026"
    ),
    Lugar(
        id = 13,
        nombre = "Mirador Kuntur Wasi",
        tipo = TipoLugar.ATRACTIVO,
        descripcion = "Mirador dedicado al cóndor andino, con vista a la ciudad de Puno y al lago Titicaca.",
        categoria = "Mirador",
        distrito = "Puno",
        latitud = -15.8472,
        longitud = -70.0300,
        calificacion = 4.2,
        recomendaciones = "Visitar con luz de día y llevar abrigo por el viento. " +
            "Subir despacio por la altura.",
        ultimaActualizacion = "10/12/2026"
    ),
    Lugar(
        id = 14,
        nombre = "Lampa, la ciudad rosada",
        tipo = TipoLugar.ATRACTIVO,
        descripcion = "Pueblo colonial de casas color rosa, con el templo Santiago Apóstol y una réplica de La Piedad de Miguel Ángel.",
        categoria = "Patrimonio cultural",
        distrito = "Lampa",
        latitud = -15.3636,
        longitud = -70.3656,
        calificacion = 4.3,
        recomendaciones = "Queda pasando Juliaca: salir temprano. " +
                "Confirmar el horario de visita del templo.",
        ultimaActualizacion = "13/12/2026"
    ),
    Lugar(
        id = 15,
        nombre = "Complejo Arqueológico de Pucará",
        tipo = TipoLugar.ATRACTIVO,
        descripcion = "Sitio preinca con pirámides escalonadas, como Kalasaya, y un museo lítico con esculturas de piedra.",
        categoria = "Patrimonio cultural",
        distrito = "Pucará",
        latitud = -15.0489,
        longitud = -70.3786,
        calificacion = 4.2,
        recomendaciones = "Está en la carretera de Juliaca a Cusco. " +
                "Confirmar el horario del museo y caminar despacio por la altura.",
        ultimaActualizacion = "13/12/2026"
    )
)
