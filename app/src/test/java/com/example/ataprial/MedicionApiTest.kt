package com.example.ataprial

import com.example.ataprial.data.remote.MedicionApi
import com.example.ataprial.data.remote.MedicionRequest
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MedicionApiTest {

    private lateinit var servidor: MockWebServer
    private lateinit var api: MedicionApi

    private val medicionJson = """
        {
            "idMedicion": "medicion-001",
            "idGalpon": "galpon-001",
            "temperatura": 39.0,
            "humedad": 75.0,
            "fechaHora": "2026-11-27T20:00:00Z"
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
            .create(MedicionApi::class.java)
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
    fun listarMedicionesCorrectamente() = runBlocking {

        responder(200, "[$medicionJson]")

        val respuesta = api.listar()

        assertTrue(respuesta.isSuccessful)
        assertEquals(1, respuesta.body()?.size)
        assertEquals(
            "medicion-001",
            respuesta.body()?.first()?.idMedicion
        )
    }

    @Test
    fun historialVacio() = runBlocking {

        responder(200, "[]")

        val respuesta = api.listar()

        assertTrue(respuesta.isSuccessful)
        assertTrue(respuesta.body()!!.isEmpty())
    }

    @Test
    fun filtrarMedicionesPorGalpon() = runBlocking {

        responder(200, "[$medicionJson]")

        val respuesta = api.listar("galpon-001")

        assertTrue(respuesta.isSuccessful)

        val peticion = servidor.takeRequest()

        assertEquals(
            "galpon-001",
            peticion.requestUrl?.queryParameter("idGalpon")
        )
    }

    @Test
    fun registrarMedicionCorrectamente() = runBlocking {

        responder(201, medicionJson)

        val respuesta = api.registrar(
            MedicionRequest(
                "galpon-001",
                39.0,
                75.0
            )
        )

        assertEquals(201, respuesta.code())
        assertNotNull(respuesta.body())

        val peticion = servidor.takeRequest()

        assertEquals("POST", peticion.method)
        assertEquals("/api/v1/medicion", peticion.path)
    }

    @Test
    fun recibirTemperaturaCorrectamente() = runBlocking {

        responder(200, "[$medicionJson]")

        val medicion = api.listar().body()!!.first()

        assertEquals(
            39.0,
            medicion.temperatura,
            0.01
        )
    }

    @Test
    fun recibirHumedadCorrectamente() = runBlocking {

        responder(200, "[$medicionJson]")

        val medicion = api.listar().body()!!.first()

        assertEquals(
            75.0,
            medicion.humedad,
            0.01
        )
    }

    @Test
    fun recibirFechaCorrectamente() = runBlocking {

        responder(200, "[$medicionJson]")

        val medicion = api.listar().body()!!.first()

        assertEquals(
            "2026-11-27T20:00:00Z",
            medicion.fechaHora
        )
    }

    @Test
    fun datosInvalidos() = runBlocking {

        responder(400)

        val respuesta = api.registrar(
            MedicionRequest(
                "galpon-001",
                25.0,
                150.0
            )
        )

        assertFalse(respuesta.isSuccessful)
        assertEquals(400, respuesta.code())
    }

    @Test
    fun sesionNoAutorizada() = runBlocking {

        responder(401)

        val respuesta = api.listar()

        assertFalse(respuesta.isSuccessful)
        assertEquals(401, respuesta.code())
    }

    @Test
    fun galponNoEncontrado() = runBlocking {

        responder(404)

        val respuesta = api.registrar(
            MedicionRequest(
                "inexistente",
                25.0,
                60.0
            )
        )

        assertFalse(respuesta.isSuccessful)
        assertEquals(404, respuesta.code())
    }

    @Test
    fun microservicioNoDisponible() = runBlocking {

        responder(503)

        val respuesta = api.registrar(
            MedicionRequest(
                "galpon-001",
                39.0,
                75.0
            )
        )

        assertFalse(respuesta.isSuccessful)
        assertEquals(503, respuesta.code())
    }

    @Test
    fun errorInternoServidor() = runBlocking {

        responder(500)

        val respuesta = api.listar()

        assertFalse(respuesta.isSuccessful)
        assertEquals(500, respuesta.code())
    }
}