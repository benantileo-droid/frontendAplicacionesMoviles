package com.example.ataprial

import com.example.ataprial.data.remote.AuthInterceptor
import com.example.ataprial.data.session.SessionManager
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class AuthInterceptorTest {

    private lateinit var servidor: MockWebServer
    private lateinit var cliente: OkHttpClient

    @Before
    fun preparar() {

        SessionManager.cerrarSesion()

        servidor = MockWebServer()
        servidor.start()

        cliente = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor())
            .build()
    }

    @After
    fun finalizar() {

        SessionManager.cerrarSesion()
        servidor.shutdown()
    }

    private fun realizarPeticion() {

        servidor.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("{}")
        )

        val request = Request.Builder()
            .url(servidor.url("/prueba"))
            .build()

        cliente.newCall(request).execute().use {
            assertEquals(200, it.code)
        }
    }

    @Test
    fun enviarTokenEnPeticion() {

        SessionManager.guardarToken("token_prueba")

        realizarPeticion()

        val peticion = servidor.takeRequest()

        assertEquals(
            "Bearer token_prueba",
            peticion.getHeader("Authorization")
        )
    }

    @Test
    fun peticionSinSesion() {

        realizarPeticion()

        val peticion = servidor.takeRequest()

        assertNull(
            peticion.getHeader("Authorization")
        )
    }

    @Test
    fun noEnviarTokenVacio() {

        SessionManager.guardarToken("")

        realizarPeticion()

        val peticion = servidor.takeRequest()

        assertNull(
            peticion.getHeader("Authorization")
        )
    }

    @Test
    fun noEnviarTokenConEspacios() {

        SessionManager.guardarToken("   ")

        realizarPeticion()

        val peticion = servidor.takeRequest()

        assertNull(
            peticion.getHeader("Authorization")
        )
    }

    @Test
    fun enviarTokenActualizado() {

        SessionManager.guardarToken("token_antiguo")
        SessionManager.guardarToken("token_nuevo")

        realizarPeticion()

        val peticion = servidor.takeRequest()

        assertEquals(
            "Bearer token_nuevo",
            peticion.getHeader("Authorization")
        )
    }

    @Test
    fun noEnviarTokenDespuesDeCerrarSesion() {

        SessionManager.guardarToken("token_prueba")
        SessionManager.cerrarSesion()

        realizarPeticion()

        val peticion = servidor.takeRequest()

        assertNull(
            peticion.getHeader("Authorization")
        )
    }
}