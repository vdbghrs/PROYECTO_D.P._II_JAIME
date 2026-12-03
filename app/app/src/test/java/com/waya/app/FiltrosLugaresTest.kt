package com.waya.app

import com.waya.app.data.local.lugaresDePrueba
import com.waya.app.data.model.TipoLugar
import com.waya.app.ui.lugares.FiltrosLugares
import com.waya.app.ui.lugares.categoriasDe
import com.waya.app.ui.lugares.filtrarLugares
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas de la búsqueda y los filtros (RF-04, CA-02).
class FiltrosLugaresTest {

    private fun ids(filtros: FiltrosLugares) =
        filtrarLugares(lugaresDePrueba, filtros).map { it.id }

    @Test
    fun sinFiltros_devuelveTodos() {
        assertEquals(lugaresDePrueba, filtrarLugares(lugaresDePrueba, FiltrosLugares()))
    }

    @Test
    fun texto_ignoraTildesMayusculasYEspacios() {
        // Isla Taquile (id 3) está en el distrito de Amantaní; Isla Amantaní es el id 8
        assertEquals(listOf(3, 8), ids(FiltrosLugares(texto = " AMANTANI ")))
    }

    @Test
    fun tipoNegocio_devuelveSoloNegocios() {
        assertEquals(listOf(6, 7), ids(FiltrosLugares(tipo = TipoLugar.NEGOCIO)))
    }

    @Test
    fun filtrosCombinados_debenCumplirseTodos() {
        val filtros = FiltrosLugares(
            texto = "catedral",
            tipo = TipoLugar.ATRACTIVO,
            categoria = "Patrimonio cultural"
        )
        assertEquals(listOf(5), ids(filtros))
    }

    @Test
    fun textoInexistente_devuelveListaVacia() {
        assertTrue(ids(FiltrosLugares(texto = "xyz")).isEmpty())
    }

    @Test
    fun categorias_dependenDelTipoYNoSeRepiten() {
        assertEquals(
            listOf("Gastronomía", "Hospedaje"),
            categoriasDe(lugaresDePrueba, TipoLugar.NEGOCIO)
        )
        assertEquals(
            listOf("Mirador", "Naturaleza", "Patrimonio cultural", "Turismo comunitario"),
            categoriasDe(lugaresDePrueba, TipoLugar.ATRACTIVO)
        )
    }
}
