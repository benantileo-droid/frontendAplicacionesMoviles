package com.example.ataprial

import com.example.ataprial.data.remote.GranjaApi
import com.example.ataprial.data.remote.dto.GranjaRequest
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class GranjaApiTest {

    private lateinit var servidor: MockWebServer
    private lateinit var api: GranjaApi

    private val granjaJson = """
        {
            "idGranja": "granja-001",
            "nombreGranja": "Granja Melipilla",
            "ubicacion": "Melipilla"
        }
    """.trimIndent()

    @Before
    fun preparar() {

        servidor = MockWebServer()
        servidor.start()

        api = Retrofit.Builder()
            .baseUrl(servidor.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GranjaApi::class.java)
    }

    @After
    fun finalizar() {
        servidor.shutdown()
    }

    private fun responder(codigo: Int, cuerpo: String = "") {

        servidor.enqueue(
            MockResponse()
                .setResponseCode(codigo)
                .setHeader("Content-Type", "application/json")
                .setBody(cuerpo)
        )
    }

    @Test
    fun listarGranjasCorrectamente() = runBlocking {

        responder(200, "[$granjaJson]")

        val respuesta = api.listarGranjas()

        assertTrue(respuesta.isSuccessful)
        assertEquals(1, respuesta.body()?.size)
        assertEquals(
            "Granja Melipilla",
            respuesta.body()?.first()?.nombreGranja
        )
    }

    @Test
    fun listarGranjasVacias() = runBlocking {

        responder(200, "[]")

        val respuesta = api.listarGranjas()

        assertTrue(respuesta.isSuccessful)
        assertTrue(respuesta.body()!!.isEmpty())
    }

    @Test
    fun buscarGranjaPorId() = runBlocking {

        responder(200, granjaJson)

        val respuesta = api.buscarGranja("granja-001")

        assertTrue(respuesta.isSuccessful)
        assertEquals(
            "granja-001",
            respuesta.body()?.idGranja
        )

        assertEquals(
            "/api/granjas/granja-001",
            servidor.takeRequest().path
        )
    }

    @Test
    fun crearGranjaCorrectamente() = runBlocking {

        responder(201, granjaJson)

        val respuesta = api.crearGranja(
            GranjaRequest("Granja Melipilla", "Melipilla")
        )

        assertEquals(201, respuesta.code())
        assertNotNull(respuesta.body())

        val peticion = servidor.takeRequest()

        assertEquals("POST", peticion.method)
        assertEquals("/api/granjas", peticion.path)

        val cuerpo = peticion.body.readUtf8()

        assertTrue(cuerpo.contains("Granja Melipilla"))
    }

    @Test
    fun actualizarGranjaCorrectamente() = runBlocking {

        responder(
            200,
            granjaJson.replace(
                "Granja Melipilla",
                "Granja Editada"
            )
        )

        val respuesta = api.actualizarGranja(
            "granja-001",
            GranjaRequest("Granja Editada", "Melipilla")
        )

        assertTrue(respuesta.isSuccessful)
        assertEquals(
            "Granja Editada",
            respuesta.body()?.nombreGranja
        )

        val peticion = servidor.takeRequest()

        assertEquals("PUT", peticion.method)
        assertEquals("/api/granjas/granja-001", peticion.path)
    }

    @Test
    fun eliminarGranjaCorrectamente() = runBlocking {

        responder(204)

        val respuesta = api.eliminarGranja("granja-001")

        assertTrue(respuesta.isSuccessful)
        assertEquals(204, respuesta.code())

        val peticion = servidor.takeRequest()

        assertEquals("DELETE", peticion.method)
        assertEquals("/api/granjas/granja-001", peticion.path)
    }

    @Test
    fun datosInvalidos() = runBlocking {

        responder(400)

        val respuesta = api.crearGranja(
            GranjaRequest("", "")
        )

        assertFalse(respuesta.isSuccessful)
        assertEquals(400, respuesta.code())
    }

    @Test
    fun accesoSinPermisos() = runBlocking {

        responder(403)

        val respuesta = api.crearGranja(
            GranjaRequest("Granja Prueba", "Santiago")
        )

        assertFalse(respuesta.isSuccessful)
        assertEquals(403, respuesta.code())
    }

    @Test
    fun granjaNoEncontrada() = runBlocking {

        responder(404)

        val respuesta = api.buscarGranja("inexistente")

        assertFalse(respuesta.isSuccessful)
        assertEquals(404, respuesta.code())
    }

    @Test
    fun errorInternoServidor() = runBlocking {

        responder(500)

        val respuesta = api.listarGranjas()

        assertFalse(respuesta.isSuccessful)
        assertEquals(500, respuesta.code())
    }
}