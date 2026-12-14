package com.waya.app.data.model

// El PDF separa dos tipos de lugar: atractivos turísticos y negocios.
enum class TipoLugar(val etiqueta: String) {
    ATRACTIVO("Atractivo"),
    NEGOCIO("Negocio")
}

// Un lugar turístico de Puno (atractivo o negocio).
// "data class" = clase que solo guarda datos.
// Los campos con "= null" son opcionales: un atractivo no tiene teléfono,
// y un negocio puede no tener recomendaciones.
data class Lugar(
    val id: Int,
    val nombre: String,
    val tipo: TipoLugar,
    val descripcion: String,
    val categoria: String,
    val distrito: String,
    val latitud: Double,
    val longitud: Double,
    val calificacion: Double,
    // Atractivos: consejos prácticos para la visita (PDF, módulo 2)
    val recomendaciones: String? = null,
    // Negocios: datos operativos (PDF, módulo 3)
    val direccion: String? = null,
    val horario: String? = null,
    val telefono: String? = null,
    // Fecha de la última actualización de la ficha (sale de la investigación:
    // en Puno circulan datos viejos mezclados con nuevos)
    val ultimaActualizacion: String,
    // true = dato de referencia sin verificar en el lugar (PDF: los datos
    // de muestra deben identificarse como tales)
    val esDatoDeReferencia: Boolean = true,
    // Solo en recomendaciones (RF-12): por qué se recomienda, p. ej. "Mejor valorado"
    val motivo: String? = null
)
