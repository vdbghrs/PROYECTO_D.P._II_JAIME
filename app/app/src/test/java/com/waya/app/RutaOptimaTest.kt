package com.waya.app

import com.waya.app.data.repository.distanciaTotalKm
import com.waya.app.data.repository.keyConfigurada
import com.waya.app.data.repository.ordenOptimoLocal
import com.waya.app.data.repository.ordenarSegunOsrm
import com.waya.app.data.repository.ordenarSegunGoogle
import com.waya.app.data.repository.textoDuracion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas de la ruta óptima (Routes API): formato del tiempo y orden que propone Google
class RutaOptimaTest {

    private fun lugar(id: Int) = PLANTILLA.copy(id = id, nombre = "Lugar $id")

    @Test
    fun `el tiempo se muestra en minutos y horas`() {
        assertEquals("26 min", textoDuracion("1534s"))
        assertEquals("1 h 10 min", textoDuracion("4200s"))
        assertEquals("sin dato", textoDuracion(null))
    }

    @Test
    fun `google reordena solo las paradas del medio`() {
        val lugares = listOf(lugar(1), lugar(2), lugar(3), lugar(4))
        // Google dice: primero la parada 1 (Lugar 3) y luego la 0 (Lugar 2)
        val orden = ordenarSegunGoogle(lugares, listOf(1, 0)).map { it.id }
        assertEquals(listOf(1, 3, 2, 4), orden)
    }

    @Test
    fun `si google no manda orden o manda uno raro se deja igual`() {
        val lugares = listOf(lugar(1), lugar(2), lugar(3))
        assertEquals(lugares, ordenarSegunGoogle(lugares, null))
        assertEquals(lugares, ordenarSegunGoogle(lugares, listOf(5)))
    }

    @Test
    fun `la key de ejemplo no cuenta como key`() {
        assertFalse(keyConfigurada("DEFAULT_API_KEY"))
        assertFalse(keyConfigurada(""))
        assertTrue(keyConfigurada("AIzaEjemplo"))
    }

    @Test
    fun `osrm ordena segun la posicion de cada lugar en el viaje`() {
        val lugares = listOf(lugar(1), lugar(2), lugar(3), lugar(4))
        // Lugar 2 quedó tercero y Lugar 3 quedó segundo
        val orden = ordenarSegunOsrm(lugares, listOf(0, 2, 1, 3)).map { it.id }
        assertEquals(listOf(1, 3, 2, 4), orden)
        assertEquals(lugares, ordenarSegunOsrm(lugares, listOf(0, 1)))   // respuesta incompleta
    }

    @Test
    fun `sin internet el telefono encuentra el orden mas corto`() {
        // 4 puntos sobre una misma línea (de oeste a este), con las paradas del medio al revés
        fun en(id: Int, lng: Double) = PLANTILLA.copy(id = id, latitud = -15.84, longitud = lng)
        val desordenado = listOf(en(1, -70.10), en(3, -70.02), en(2, -70.06), en(4, -69.98))
        val optimo = ordenOptimoLocal(desordenado)
        assertEquals(listOf(1, 2, 3, 4), optimo.map { it.id })
        assertTrue(distanciaTotalKm(optimo) < distanciaTotalKm(desordenado))
    }

    companion object {
        private val PLANTILLA = com.waya.app.data.local.lugaresDePrueba.first()
    }
}
