package com.example.ataprial

import com.example.ataprial.data.remote.UsuarioApi
import com.example.ataprial.data.remote.dto.LoginRequest
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class UsuarioApiTest {

    private lateinit var servidor: MockWebServer
    private lateinit var api: UsuarioApi

    @Before
    fun preparar() {

        servidor = MockWebServer()
        servidor.start()

        api = Retrofit.Builder()
            .baseUrl(servidor.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UsuarioApi::class.java)
    }

    @After
    fun finalizar() {
        servidor.shutdown()
    }

    private fun prepararLoginCorrecto() {

        servidor.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(
                    """
                    {
                        "token": "jwt_token_prueba",
                        "usuario": {
                            "id": "usuario-001",
                            "nombre": "Administrador",
                            "correo": "admin@ejemplo.cl",
                            "rol": "JEFATURA"
                        }
                    }
                    """.trimIndent()
                )
        )
    }

    private suspend fun iniciarSesion() =
        api.login(
            LoginRequest(
                "admin@ejemplo.cl",
                "ClavePrueba123"
            )
        )

    @Test
    fun loginExitoso() = runBlocking {

        prepararLoginCorrecto()

        val respuesta = iniciarSesion()

        assertTrue(respuesta.isSuccessful)
        assertNotNull(respuesta.body())
    }

    @Test
    fun recibirTokenCorrectamente() = runBlocking {

        prepararLoginCorrecto()

        val respuesta = iniciarSesion()

        assertEquals(
            "jwt_token_prueba",
            respuesta.body()?.token
        )
    }

    @Test
    fun recibirRolCorrectamente() = runBlocking {

        prepararLoginCorrecto()

        val respuesta = iniciarSesion()

        assertEquals(
            "JEFATURA",
            respuesta.body()?.usuario?.rol
        )
    }

    @Test
    fun recibirDatosUsuario() = runBlocking {

        prepararLoginCorrecto()

        val usuario = iniciarSesion().body()?.usuario

        assertEquals("usuario-001", usuario?.id)
        assertEquals("Administrador", usuario?.nombre)
        assertEquals("admin@ejemplo.cl", usuario?.correo)
    }

    @Test
    fun credencialesIncorrectas() = runBlocking {

        servidor.enqueue(
            MockResponse().setResponseCode(401)
        )

        val respuesta = iniciarSesion()

        assertFalse(respuesta.isSuccessful)
        assertEquals(401, respuesta.code())
        assertNull(respuesta.body())
    }

    @Test
    fun accesoDenegado() = runBlocking {

        servidor.enqueue(
            MockResponse().setResponseCode(403)
        )

        val respuesta = iniciarSesion()

        assertFalse(respuesta.isSuccessful)
        assertEquals(403, respuesta.code())
    }

    @Test
    fun errorInternoServidor() = runBlocking {

        servidor.enqueue(
            MockResponse().setResponseCode(500)
        )

        val respuesta = iniciarSesion()

        assertFalse(respuesta.isSuccessful)
        assertEquals(500, respuesta.code())
    }

    @Test
    fun comprobarPeticionLogin() = runBlocking {

        prepararLoginCorrecto()

        iniciarSesion()

        val peticion = servidor.takeRequest()

        assertEquals("POST", peticion.method)
        assertEquals("/api/usuarios/login", peticion.path)

        val cuerpo = peticion.body.readUtf8()

        assertTrue(cuerpo.contains("admin@ejemplo.cl"))
        assertTrue(cuerpo.contains("ClavePrueba123"))
    }
}