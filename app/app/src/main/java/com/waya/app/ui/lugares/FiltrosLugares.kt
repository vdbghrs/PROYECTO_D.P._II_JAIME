package com.waya.app.ui.lugares

import com.waya.app.data.model.Lugar
import com.waya.app.data.model.TipoLugar
import java.text.Normalizer

// Lo que la persona eligió para buscar (RF-04).
// null = sin filtro, es decir, "Todos".
data class FiltrosLugares(
    val texto: String = "",
    val tipo: TipoLugar? = null,
    val categoria: String? = null
)

// Devuelve solo los lugares que cumplen TODOS los filtros.
fun filtrarLugares(lugares: List<Lugar>, filtros: FiltrosLugares): List<Lugar> {
    val buscado = normalizar(filtros.texto)
    return lugares.filter { lugar ->
        val coincideTexto = normalizar(
            "${lugar.nombre} ${lugar.descripcion} ${lugar.categoria} ${lugar.distrito}"
        ).contains(buscado)
        val coincideTipo = filtros.tipo == null || lugar.tipo == filtros.tipo
        val coincideCategoria = filtros.categoria == null || lugar.categoria == filtros.categoria

        coincideTexto && coincideTipo && coincideCategoria
    }
}

// Categorías que existen para el tipo elegido, sin repetir y en orden alfabético.
fun categoriasDe(lugares: List<Lugar>, tipo: TipoLugar?): List<String> =
    lugares
        .filter { tipo == null || it.tipo == tipo }
        .map { it.categoria }
        .distinct()
        .sorted()

// Quita tildes, mayúsculas y espacios de los extremos: "Amantaní " -> "amantani".
// Así se encuentra el lugar aunque se escriba sin tildes.
private fun normalizar(texto: String): String =
    Normalizer.normalize(texto.trim().lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
