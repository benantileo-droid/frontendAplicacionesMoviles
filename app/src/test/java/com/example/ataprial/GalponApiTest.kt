package com.example.ataprial

import com.example.ataprial.data.remote.GalponApi
import com.example.ataprial.data.remote.dto.GalponRequest
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class GalponApiTest {

    private lateinit var servidor: MockWebServer
    private lateinit var api: GalponApi

    private val galponJson = """
        {
            "idGalpon": "galpon-001",
            "idGranja": "granja-001",
            "nombreGalpon": "Galpon Norte",
            "temperatura": 25.0,
            "humedad": 60.0,
            "estadoGalpon": "NORMAL",
            "fechaActualizacion": "2026-11-27T20:00:00Z",
            "alertasActivas": false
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
            .create(GalponApi::class.java)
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
    fun listarGalponesCorrectamente() = runBlocking {

        responder(200, "[$galponJson]")

        val respuesta = api.listarGalpones()

        assertTrue(respuesta.isSuccessful)
        assertEquals(1, respuesta.body()?.size)
        assertEquals(
            "Galpon Norte",
            respuesta.body()?.first()?.nombreGalpon
        )
    }

    @Test
    fun listarGalponesVacios() = runBlocking {

        responder(200, "[]")

        val respuesta = api.listarGalpones()

        assertTrue(respuesta.isSuccessful)
        assertTrue(respuesta.body()!!.isEmpty())
    }

    @Test
    fun filtrarGalponesPorGranja() = runBlocking {

        responder(200, "[$galponJson]")

        val respuesta = api.listarGalpones("granja-001")

        assertTrue(respuesta.isSuccessful)

        val peticion = servidor.takeRequest()

        assertEquals(
            "granja-001",
            peticion.requestUrl?.queryParameter("idGranja")
        )
    }

    @Test
    fun buscarGalponPorId() = runBlocking {

        responder(200, galponJson)

        val respuesta = api.buscarGalpon("galpon-001")

        assertTrue(respuesta.isSuccessful)
        assertEquals(
            "galpon-001",
            respuesta.body()?.idGalpon
        )

        assertEquals(
            "/api/v1/galpon/galpon-001",
            servidor.takeRequest().path
        )
    }

    @Test
    fun crearGalponCorrectamente() = runBlocking {

        responder(201, galponJson)

        val respuesta = api.crearGalpon(
            GalponRequest(
                "granja-001",
                "Galpon Norte",
                25.0,
                60.0
            )
        )

        assertEquals(201, respuesta.code())
        assertNotNull(respuesta.body())

        val peticion = servidor.takeRequest()

        assertEquals("POST", peticion.method)
        assertEquals("/api/v1/galpon", peticion.path)
    }

    @Test
    fun actualizarGalponCorrectamente() = runBlocking {

        responder(
            200,
            galponJson.replace(
                "Galpon Norte",
                "Galpon Editado"
            )
        )

        val respuesta = api.actualizarGalpon(
            "galpon-001",
            GalponRequest(
                "granja-001",
                "Galpon Editado",
                25.0,
                60.0
            )
        )

        assertTrue(respuesta.isSuccessful)

        assertEquals(
            "Galpon Editado",
            respuesta.body()?.nombreGalpon
        )

        assertEquals(
            "PUT",
            servidor.takeRequest().method
        )
    }

    @Test
    fun eliminarGalponCorrectamente() = runBlocking {

        responder(204)

        val respuesta = api.eliminarGalpon("galpon-001")

        assertTrue(respuesta.isSuccessful)
        assertEquals(204, respuesta.code())

        val peticion = servidor.takeRequest()

        assertEquals("DELETE", peticion.method)

        assertEquals(
            "/api/v1/galpon/galpon-001",
            peticion.path
        )
    }

    @Test
    fun recibirEstadoNormal() = runBlocking {

        responder(200, galponJson)

        val galpon = api.buscarGalpon("galpon-001").body()!!

        assertEquals("NORMAL", galpon.estadoGalpon)
        assertFalse(galpon.alertasActivas)
        assertEquals(25.0, galpon.temperatura, 0.01)
    }

    @Test
    fun recibirEstadoAdvertencia() = runBlocking {

        val respuestaJson = galponJson
            .replace("25.0", "32.0")
            .replace("NORMAL", "ADVERTENCIA")
            .replace("false", "true")

        responder(200, respuestaJson)

        val galpon = api.buscarGalpon("galpon-001").body()!!

        assertEquals("ADVERTENCIA", galpon.estadoGalpon)
        assertTrue(galpon.alertasActivas)
    }

    @Test
    fun recibirEstadoCritico() = runBlocking {

        val respuestaJson = galponJson
            .replace("25.0", "39.0")
            .replace("NORMAL", "CRITICO")
            .replace("false", "true")

        responder(200, respuestaJson)

        val galpon = api.buscarGalpon("galpon-001").body()!!

        assertEquals("CRITICO", galpon.estadoGalpon)
        assertTrue(galpon.alertasActivas)
        assertEquals(39.0, galpon.temperatura, 0.01)
    }

    @Test
    fun datosInvalidos() = runBlocking {

        responder(400)

        val respuesta = api.crearGalpon(
            GalponRequest(
                "granja-001",
                "",
                25.0,
                150.0
            )
        )

        assertFalse(respuesta.isSuccessful)
        assertEquals(400, respuesta.code())
    }

    @Test
    fun accesoSinPermisos() = runBlocking {

        responder(403)

        val respuesta = api.eliminarGalpon("galpon-001")

        assertFalse(respuesta.isSuccessful)
        assertEquals(403, respuesta.code())
    }

    @Test
    fun galponNoEncontrado() = runBlocking {

        responder(404)

        val respuesta = api.buscarGalpon("inexistente")

        assertFalse(respuesta.isSuccessful)
        assertEquals(404, respuesta.code())
    }

    @Test
    fun errorInternoServidor() = runBlocking {

        responder(500)

        val respuesta = api.listarGalpones()

        assertFalse(respuesta.isSuccessful)
        assertEquals(500, respuesta.code())
    }
}