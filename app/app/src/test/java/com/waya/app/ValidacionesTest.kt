package com.waya.app

import com.waya.app.data.local.lugaresDePrueba
import com.waya.app.ui.comun.validarItinerario
import com.waya.app.ui.comun.validarLogin
import com.waya.app.ui.comun.validarRegistro
import com.waya.app.ui.comun.validarResena
import com.waya.app.ui.itinerarios.enlaceRuta
import com.waya.app.ui.itinerarios.moverEnLista
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas de las validaciones de formularios y de las funciones de itinerarios.
class ValidacionesTest {

    @Test
    fun loginCorrectoNoTieneError() {
        assertNull(validarLogin("turista@waya.pe", "Demo1234"))
    }

    @Test
    fun loginConCorreoMaloOContrasenaVacia() {
        assertNotNull(validarLogin("turista", "Demo1234"))
        assertNotNull(validarLogin("turista@waya.pe", ""))
    }

    @Test
    fun registroRevisaNombreContrasenaYConfirmacion() {
        assertNull(validarRegistro("Ana", "ana@correo.com", "secreto1", "secreto1"))
        assertNotNull(validarRegistro("A", "ana@correo.com", "secreto1", "secreto1"))
        assertNotNull(validarRegistro("Ana", "ana@correo.com", "123", "123"))
        assertEquals(
            "Las contraseñas no coinciden",
            validarRegistro("Ana", "ana@correo.com", "secreto1", "secreto2")
        )
    }

    @Test
    fun resenaNecesitaEstrellasYComentario() {
        assertNull(validarResena(5, "Muy bonito"))
        assertNotNull(validarResena(0, "Muy bonito"))   // sin estrellas
        assertNotNull(validarResena(6, "Muy bonito"))
        assertNotNull(validarResena(4, "ok"))           // muy corto
        assertNotNull(validarResena(4, "x".repeat(501)))
    }

    @Test
    fun itinerarioConFechaOpcional() {
        assertNull(validarItinerario("Día 1", ""))
        assertNull(validarItinerario("Día 1", "2026-12-20"))
        assertNotNull(validarItinerario("   ", ""))
        assertNotNull(validarItinerario("Día 1", "20/12/2026"))
        assertNotNull(validarItinerario("Día 1", "2026-13-01"))
    }

    @Test
    fun moverEnListaSubeYBaja() {
        val lista = listOf("A", "B", "C")
        assertEquals(listOf("B", "A", "C"), moverEnLista(lista, 1, -1))   // subir B
        assertEquals(listOf("A", "C", "B"), moverEnLista(lista, 1, +1))   // bajar B
        assertEquals(lista, moverEnLista(lista, 0, -1))                  // el primero no sube
        assertEquals(lista, moverEnLista(lista, 2, +1))                  // el último no baja
    }

    @Test
    fun enlaceRutaTerminaEnElUltimoLugar() {
        assertNull(enlaceRuta(emptyList()))
        val tres = lugaresDePrueba.take(3)
        val url = enlaceRuta(tres)!!
        assertTrue(url.contains("destination=${tres[2].latitud},${tres[2].longitud}"))
        assertTrue(url.contains("waypoints=${tres[0].latitud},${tres[0].longitud}|"))
    }
}
