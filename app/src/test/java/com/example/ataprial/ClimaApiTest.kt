package com.example.ataprial

import com.example.ataprial.data.remote.ClimaApi
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ClimaApiTest {

    private lateinit var servidor: MockWebServer
    private lateinit var api: ClimaApi

    @Before
    fun preparar() {

        servidor = MockWebServer()
        servidor.start()

        api = Retrofit.Builder()
            .baseUrl(servidor.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClimaApi::class.java)
    }

    @After
    fun finalizar() {
        servidor.shutdown()
    }

    private fun prepararRespuestaCorrecta() {

        servidor.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(
                    """
                    {
                        "current": {
                            "time": "2026-11-27T20:00",
                            "temperature_2m": 25.5,
                            "relative_humidity_2m": 60,
                            "wind_speed_10m": 12.3,
                            "weather_code": 2
                        }
                    }
                    """.trimIndent()
                )
        )
    }

    @Test
    fun respuestaExitosa() = runBlocking {

        prepararRespuestaCorrecta()

        val respuesta = api.obtenerClima()

        assertTrue(respuesta.isSuccessful)
        assertNotNull(respuesta.body())
    }

    @Test
    fun temperaturaCorrecta() = runBlocking {

        prepararRespuestaCorrecta()

        val datos = api.obtenerClima().body()!!.current

        assertEquals(25.5, datos.temperatura, 0.01)
    }

    @Test
    fun humedadCorrecta() = runBlocking {

        prepararRespuestaCorrecta()

        val datos = api.obtenerClima().body()!!.current

        assertEquals(60, datos.humedad)
    }

    @Test
    fun velocidadVientoCorrecta() = runBlocking {

        prepararRespuestaCorrecta()

        val datos = api.obtenerClima().body()!!.current

        assertEquals(12.3, datos.velocidadViento, 0.01)
    }

    @Test
    fun codigoMeteorologicoCorrecto() = runBlocking {

        prepararRespuestaCorrecta()

        val datos = api.obtenerClima().body()!!.current

        assertEquals(2, datos.codigoClima)
    }

    @Test
    fun manejarErrorServidor() = runBlocking {

        servidor.enqueue(
            MockResponse().setResponseCode(500)
        )

        val respuesta = api.obtenerClima()

        assertFalse(respuesta.isSuccessful)
        assertEquals(500, respuesta.code())
        assertNull(respuesta.body())
    }

    @Test
    fun comprobarRutaApi() = runBlocking {

        prepararRespuestaCorrecta()

        api.obtenerClima()

        val peticion = servidor.takeRequest()

        assertEquals("GET", peticion.method)
        assertEquals(
            "/v1/forecast",
            peticion.requestUrl?.encodedPath
        )
    }
}