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
    )
)
