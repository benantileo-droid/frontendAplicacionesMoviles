package com.example.ataprial

import com.example.ataprial.data.remote.GranjaApi
import com.example.ataprial.data.remote.dto.GranjaRequest
import com.example.ataprial.data.remote.dto.GranjaResponse
import com.example.ataprial.data.repository.GranjaRepository
import com.example.ataprial.ui.viewmodel.GranjasViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.*
import org.junit.Assert.*
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class GranjasViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var api: FakeApi
    private lateinit var vm: GranjasViewModel

    private class FakeApi : GranjaApi {
        val datos = mutableListOf(GranjaResponse("g1", "Norte", null))
        var codigo = 200
        var fallo = false
        var ultimaSolicitud: GranjaRequest? = null
        var llamadas = 0

        private fun <T> respuesta(valor: T): Response<T> {
            llamadas++
            if (fallo) throw IOException("Sin conexión")
            return if (codigo in 200..299) Response.success(codigo, valor)
            else Response.error(codigo, "{}".toResponseBody())
        }
        override suspend fun listarGranjas() = respuesta(datos.toList())
        override suspend fun buscarGranja(id: String) = respuesta(datos.first { it.idGranja == id })
        override suspend fun crearGranja(request: GranjaRequest): Response<GranjaResponse> {
            ultimaSolicitud = request
            return respuesta(GranjaResponse("g2", request.nombreGranja, request.ubicacion))
        }
        override suspend fun actualizarGranja(id: String, request: GranjaRequest): Response<GranjaResponse> {
            ultimaSolicitud = request
            return respuesta(GranjaResponse(id, request.nombreGranja, request.ubicacion))
        }
        override suspend fun eliminarGranja(id: String): Response<Unit> = respuesta(Unit)
    }

    @Before fun preparar() {
        Dispatchers.setMain(dispatcher)
        api = FakeApi()
        vm = GranjasViewModel(GranjaRepository(api))
    }
    @After fun finalizar() { Dispatchers.resetMain() }
    private fun avanzar() = dispatcher.scheduler.advanceUntilIdle()
    private fun cargar() { vm.cargarGranjas(); avanzar() }

    @Test fun listaYConvierteUbicacionNula() {
        cargar()
        assertEquals("g1", vm.granjas.value.single().id)
        assertEquals("Norte", vm.granjas.value.single().nombreGranja)
        assertEquals("", vm.granjas.value.single().ubicacion)
        assertFalse(vm.cargando)
        assertNull(vm.mensajeError)
    }
    @Test fun listaVacia() { api.datos.clear(); cargar(); assertTrue(vm.granjas.value.isEmpty()) }
    @Test fun cargaNoSeDuplica() {
        vm.cargarGranjas(); assertTrue(vm.cargando); vm.cargarGranjas(); avanzar()
        assertEquals(1, api.llamadas)
    }
    @Test fun erroresHttpAlListar() {
        val casos = mapOf(400 to "Datos inválidos", 401 to "Sesión inválida o expirada", 403 to "No tienes permisos", 404 to "Granja no encontrada", 409 to "No se puede realizar la operación por un conflicto de datos", 500 to "Error del servidor: 500")
        casos.forEach { (codigo, mensaje) ->
            api.codigo = codigo; cargar(); assertEquals(mensaje, vm.mensajeError); assertFalse(vm.cargando)
        }
    }
    @Test fun falloDeConexionAlListar() {
        api.fallo = true; cargar(); assertEquals("No se pudieron cargar las granjas", vm.mensajeError); assertFalse(vm.cargando)
    }
    @Test fun validaCamposAntesDeEnviar() {
        listOf("" to "", "a".repeat(101) to "", "Norte" to "a".repeat(256)).forEach { (nombre, ubicacion) ->
            var resultado: Boolean? = null
            vm.guardarGranja(null, nombre, ubicacion) { ok, _ -> resultado = ok }
            assertEquals(false, resultado)
        }
        assertEquals(0, api.llamadas)
    }
    @Test fun creaGranjaYActualizaLista() {
        var resultado: Boolean? = null
        vm.guardarGranja(null, "  Sur  ", "  Santiago  ") { ok, _ -> resultado = ok }
        avanzar()
        assertEquals(true, resultado)
        assertEquals("Sur", api.ultimaSolicitud?.nombreGranja)
        assertEquals("Santiago", api.ultimaSolicitud?.ubicacion)
        assertEquals("g2", vm.granjas.value.single().id)
    }
    @Test fun editarReemplazaSinDuplicar() {
        cargar()
        vm.guardarGranja("g1", "Editada", "Melipilla") { ok, _ -> assertTrue(ok) }
        avanzar()
        assertEquals("Editada", vm.granjas.value.single().nombreGranja)
    }
    @Test fun eliminarQuitaDeLista() {
        cargar(); vm.eliminarGranja("g1") { ok, _ -> assertTrue(ok) }; avanzar()
        assertTrue(vm.granjas.value.isEmpty())
    }
    @Test fun eliminarRechazadoConservaLista() {
        cargar(); api.codigo = 403
        var mensaje = ""
        vm.eliminarGranja("g1") { ok, texto -> assertFalse(ok); mensaje = texto }; avanzar()
        assertEquals("No tienes permisos", mensaje)
        assertEquals(1, vm.granjas.value.size)
    }
    @Test fun falloAlGuardar() {
        api.fallo = true; var mensaje = ""
        vm.guardarGranja(null, "Sur", "") { ok, texto -> assertFalse(ok); mensaje = texto }; avanzar()
        assertEquals("No se pudo completar la operación", mensaje)
        assertFalse(vm.cargando)
    }
}
