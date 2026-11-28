package com.example.ataprial

import com.example.ataprial.data.model.EstadoGalpon
import com.example.ataprial.data.remote.*
import com.example.ataprial.data.remote.dto.*
import com.example.ataprial.data.repository.GalponRepository
import com.example.ataprial.ui.viewmodel.GalponesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.*
import org.junit.Assert.*
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class GalponesViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private lateinit var api: FakeGalponApi

    private lateinit var medicionApi: FakeMedicionApi

    private lateinit var vm: GalponesViewModel

    private class FakeGalponApi : GalponApi {

        var galpon = GalponResponse(
            "g1",
            "granja1",
            "Galpon Norte",
            25.0,
            60.0,
            "NORMAL",
            "2026-11-27T20:00:00Z",
            false
        )

        var codigo = 200

        var fallo = false

        var vacio = false

        var filtro: String? = null

        var creado: GalponRequest? = null

        var actualizado: GalponRequest? = null

        var eliminado: String? = null

        var llamadas = 0

        private fun <T> responder(valor: T): Response<T> {

            llamadas++

            if (fallo) {

                throw IOException("Sin conexión")
            }

            return if (codigo in 200..299) {

                Response.success(codigo, valor)

            } else {

                Response.error(
                    codigo,
                    "{}".toResponseBody()
                )
            }
        }

        override suspend fun listarGalpones(
            idGranja: String?
        ): Response<List<GalponResponse>> {

            filtro = idGranja

            return responder(
                if (vacio) emptyList()
                else listOf(galpon)
            )
        }

        override suspend fun buscarGalpon(
            id: String
        ) = responder(galpon)

        override suspend fun crearGalpon(
            request: GalponRequest
        ): Response<GalponResponse> {

            creado = request

            return responder(galpon)
        }

        override suspend fun actualizarGalpon(
            id: String,
            request: GalponRequest
        ): Response<GalponResponse> {

            actualizado = request

            return responder(galpon)
        }

        override suspend fun eliminarGalpon(
            id: String
        ): Response<Unit> {

            eliminado = id

            return responder(Unit)
        }
    }

    private class FakeMedicionApi : MedicionApi {

        var codigo = 200

        var fallo = false

        var registrada: MedicionRequest? = null

        var mediciones = listOf(

            MedicionResponse(
                "m1",
                "g1",
                25.0,
                60.0,
                "2026-11-27T20:00:00Z"
            )
        )

        private fun <T> responder(valor: T): Response<T> {

            if (fallo) {

                throw IOException("Sin conexión")
            }

            return if (codigo in 200..299) {

                Response.success(codigo, valor)

            } else {

                Response.error(
                    codigo,
                    "{}".toResponseBody()
                )
            }
        }

        override suspend fun listar(
            id: String?
        ) = responder(mediciones)

        override suspend fun registrar(
            request: MedicionRequest
        ): Response<MedicionResponse> {

            registrada = request

            return responder(
                MedicionResponse(
                    "m2",
                    request.idGalpon,
                    request.temperatura,
                    request.humedad,
                    "2026-11-27T21:00:00Z"
                )
            )
        }
    }

    @Before
    fun preparar() {

        Dispatchers.setMain(dispatcher)

        api = FakeGalponApi()

        medicionApi = FakeMedicionApi()

        vm = GalponesViewModel(
            GalponRepository(api),
            medicionApi
        )
    }

    @After
    fun finalizar() {

        Dispatchers.resetMain()
    }

    private fun avanzar() =
        dispatcher.scheduler.advanceUntilIdle()

    private fun cargar() {

        vm.establecerGranjaActiva("granja1")

        avanzar()
    }

    @Test
    fun cargarGalponesCorrectamente() {

        cargar()

        assertEquals(
            1,
            vm.galpones.value.size
        )

        assertEquals(
            "Galpon Norte",
            vm.galpones.value.first().galpon.nombreGalpon
        )

        assertNull(vm.error.value)
    }

    @Test
    fun filtrarPorGranja() {

        cargar()

        assertEquals(
            "granja1",
            api.filtro
        )
    }

    @Test
    fun listadoVacio() {

        api.vacio = true

        cargar()

        assertTrue(
            vm.galpones.value.isEmpty()
        )
    }

    @Test
    fun errorAlListar() {

        api.codigo = 500

        cargar()

        assertEquals(
            "Error al listar: 500",
            vm.error.value
        )
    }

    @Test
    fun errorDeConexion() {

        api.fallo = true

        cargar()

        assertEquals(
            "No se pudieron cargar los galpones",
            vm.error.value
        )
    }

    @Test
    fun cargarHistorialCorrectamente() {

        cargar()

        val historial = vm.galpones.value
            .first()
            .historialMediciones

        assertEquals(1, historial.size)

        assertEquals(
            25.0,
            historial.first().temperatura,
            0.01
        )
    }

    @Test
    fun historialFiltradoPorGalpon() {

        medicionApi.mediciones =
            medicionApi.mediciones + MedicionResponse(
                "m3",
                "otro-galpon",
                39.0,
                75.0,
                "2026-11-27T21:00:00Z"
            )

        cargar()

        val historial = vm.galpones.value
            .first()
            .historialMediciones

        assertEquals(1, historial.size)

        assertEquals(
            "g1",
            historial.first().galponId
        )
    }

    @Test
    fun historialNoDisponible() {

        medicionApi.codigo = 503

        cargar()

        assertEquals(
            "Historial no disponible: 503",
            vm.error.value
        )

        assertEquals(
            1,
            vm.galpones.value.size
        )
    }

    @Test
    fun historialSinConexion() {

        medicionApi.fallo = true

        cargar()

        assertEquals(
            "Historial no disponible",
            vm.error.value
        )
    }

    @Test
    fun crearGalponConMedicionInicial() {

        var exito = false

        vm.agregarGalpon(
            "Galpon Nuevo",
            "25",
            "60",
            "granja1"
        ) { ok, _ ->

            exito = ok
        }

        avanzar()

        assertTrue(exito)

        assertEquals(
            "Galpon Nuevo",
            api.creado?.nombreGalpon
        )

        assertEquals(
            "g1",
            medicionApi.registrada?.idGalpon
        )

        assertFalse(vm.ocupado.value)
    }

    @Test
    fun rechazarNombreVacio() {

        vm.agregarGalpon(
            "",
            "25",
            "60",
            "granja1"
        ) { ok, _ ->

            assertFalse(ok)
        }

        assertEquals(0, api.llamadas)
    }

    @Test
    fun rechazarTemperaturaInvalida() {

        vm.agregarGalpon(
            "Galpon",
            "abc",
            "60",
            "granja1"
        ) { ok, _ ->

            assertFalse(ok)
        }

        assertEquals(0, api.llamadas)
    }

    @Test
    fun rechazarHumedadInvalida() {

        vm.agregarGalpon(
            "Galpon",
            "25",
            "150",
            "granja1"
        ) { ok, _ ->

            assertFalse(ok)
        }

        assertEquals(0, api.llamadas)
    }

    @Test
    fun aceptarValoresConComaDecimal() {

        vm.agregarGalpon(
            "Galpon",
            "25,5",
            "60,5",
            "granja1"
        ) { ok, _ ->

            assertTrue(ok)
        }

        avanzar()

        assertEquals(
            25.5,
            api.creado!!.temperatura,
            0.01
        )

        assertEquals(
            60.5,
            api.creado!!.humedad,
            0.01
        )
    }

    @Test
    fun editarConservaTemperaturaYHumedad() {

        vm.guardarGalpon(
            "g1",
            "Galpon Editado",
            "39",
            "90",
            "granja1"
        ) { ok, _ ->

            assertTrue(ok)
        }

        avanzar()

        assertEquals(
            "Galpon Editado",
            api.actualizado?.nombreGalpon
        )

        assertEquals(
            25.0,
            api.actualizado!!.temperatura,
            0.01
        )

        assertEquals(
            60.0,
            api.actualizado!!.humedad,
            0.01
        )

        assertNull(medicionApi.registrada)
    }

    @Test
    fun eliminarGalponCorrectamente() {

        vm.eliminarGalpon("g1") { ok, _ ->

            assertTrue(ok)
        }

        avanzar()

        assertEquals(
            "g1",
            api.eliminado
        )

        assertFalse(vm.ocupado.value)
    }

    @Test
    fun eliminarGalponSinPermisos() {

        api.codigo = 403

        var resultado = ""

        vm.eliminarGalpon("g1") { ok, mensaje ->

            assertFalse(ok)

            resultado = mensaje
        }

        avanzar()

        assertEquals(
            "No se pudo guardar: HTTP 403",
            resultado
        )
    }

    @Test
    fun registrarMedicionCorrectamente() {

        cargar()

        val galpon = vm.galpones.value.first().galpon

        vm.registrarMedicion(
            galpon,
            "39",
            "75"
        ) { ok, _ ->

            assertTrue(ok)
        }

        avanzar()

        assertEquals(
            39.0,
            medicionApi.registrada!!.temperatura,
            0.01
        )

        assertEquals(
            75.0,
            medicionApi.registrada!!.humedad,
            0.01
        )
    }

    @Test
    fun rechazarMedicionInvalida() {

        cargar()

        val galpon = vm.galpones.value.first().galpon

        vm.registrarMedicion(
            galpon,
            "39",
            "-5"
        ) { ok, mensaje ->

            assertFalse(ok)

            assertEquals(
                "Valores inválidos",
                mensaje
            )
        }

        assertNull(medicionApi.registrada)
    }

    @Test
    fun interpretarEstadoCriticoYAlerta() {

        api.galpon = api.galpon.copy(
            temperatura = 39.0,
            estadoGalpon = "CRITICO",
            alertasActivas = true
        )

        cargar()

        val galpon = vm.galpones.value.first().galpon

        assertEquals(
            EstadoGalpon.CRITICO,
            galpon.estadoGalpon
        )

        assertTrue(galpon.alertasActivas)
    }
}