package com.waya.app

import com.waya.app.ui.comun.distanciaKm
import com.waya.app.ui.comun.textoDistancia
import com.waya.app.ui.comun.validarCambioPassword
import com.waya.app.ui.comun.validarDatosLugar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas de la distancia al lugar y de las validaciones nuevas (Paso 12).
class DistanciaYGestionTest {

    @Test
    fun mismaUbicacionEsCero() {
        assertEquals(0.0, distanciaKm(-15.84, -70.02, -15.84, -70.02), 0.0001)
    }

    @Test
    fun plazaDeArmasASillustaniSonUnos22Km() {
        // Plaza de Armas de Puno → Sillustani (en línea recta, ~22 km)
        val km = distanciaKm(-15.8402, -70.0219, -15.7231, -70.1553)
        assertTrue("Salió $km", km in 18.0..26.0)
    }

    @Test
    fun textoEnMetrosYKilometros() {
        assertEquals("A 850 m de ti", textoDistancia(0.85))
        assertEquals("A 12.4 km de ti", textoDistancia(12.41))
    }

    @Test
    fun cambioDePassword() {
        assertNotNull(validarCambioPassword("", "nueva123", "nueva123"))
        assertNotNull(validarCambioPassword("Demo1234", "123", "123"))
        assertNotNull(validarCambioPassword("Demo1234", "nueva123", "otra123"))
        assertNotNull(validarCambioPassword("Demo1234", "Demo1234", "Demo1234"))
        assertNull(validarCambioPassword("Demo1234", "nueva123", "nueva123"))
    }

    @Test
    fun datosDelNegocioNoVacios() {
        assertNotNull(validarDatosLugar(mapOf("horario" to "  ")))
        assertNull(validarDatosLugar(mapOf("horario" to "Lun a vie, 9:00 a 18:00")))
    }
}
