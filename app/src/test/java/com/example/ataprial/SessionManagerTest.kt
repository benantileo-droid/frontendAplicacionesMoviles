package com.example.ataprial

import com.example.ataprial.data.session.SessionManager
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class SessionManagerTest {

    @Before
    fun preparar() {
        SessionManager.cerrarSesion()
    }

    @After
    fun finalizar() {
        SessionManager.cerrarSesion()
    }

    @Test
    fun sesionInicialVacia() {
        assertNull(SessionManager.obtenerToken())
    }

    @Test
    fun guardarTokenCorrectamente() {
        SessionManager.guardarToken("token_prueba")

        assertEquals(
            "token_prueba",
            SessionManager.obtenerToken()
        )
    }

    @Test
    fun detectarSesionActiva() {
        SessionManager.guardarToken("token_prueba")

        assertTrue(SessionManager.tieneSesion())
    }

    @Test
    fun detectarSesionInactiva() {
        assertFalse(SessionManager.tieneSesion())
    }

    @Test
    fun cerrarSesionCorrectamente() {
        SessionManager.guardarToken("token_prueba")
        SessionManager.cerrarSesion()

        assertNull(SessionManager.obtenerToken())
        assertFalse(SessionManager.tieneSesion())
    }

    @Test
    fun reemplazarTokenAnterior() {
        SessionManager.guardarToken("token_antiguo")
        SessionManager.guardarToken("token_nuevo")

        assertEquals(
            "token_nuevo",
            SessionManager.obtenerToken()
        )
    }

    @Test
    fun tokenVacioNoGeneraSesion() {
        SessionManager.guardarToken("")

        assertFalse(SessionManager.tieneSesion())
    }

    @Test
    fun tokenConEspaciosNoGeneraSesion() {
        SessionManager.guardarToken("   ")

        assertFalse(SessionManager.tieneSesion())
    }
}