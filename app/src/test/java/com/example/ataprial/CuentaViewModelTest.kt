package com.example.ataprial

import com.example.ataprial.data.remote.*
import com.example.ataprial.data.remote.dto.UsuarioResponse
import com.example.ataprial.data.repository.CuentaRepository
import com.example.ataprial.ui.viewmodel.CuentaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.*
import org.junit.Assert.*
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CuentaViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var api: FakeApi
    private lateinit var vm: CuentaViewModel
    private class FakeApi : CuentaApi {
        var codigo = 200
        var fallo = false
        var llamadas = 0
        var perfil: PerfilRequest? = null
        var restablecer: RestablecerRequest? = null
        var correo: String? = null
        var token: String? = "A".repeat(43)
        private fun <T> respuesta(valor: T): Response<T> {
            llamadas++
            if (fallo) throw IOException("Sin conexión")
            return if (codigo in 200..299) Response.success(valor) else Response.error(codigo, "{}".toResponseBody())
        }
        override suspend fun perfil(request: PerfilRequest): Response<UsuarioResponse> {
            perfil = request
            return respuesta(UsuarioResponse("u1", request.nombre, request.correo, "VISOR"))
        }
        override suspend fun generar(request: SolicitarRecuperacionRequest): Response<RecuperacionResponse> {
            correo = request.correo
            return if (token == null && codigo == 200 && !fallo) { llamadas++; Response.success<RecuperacionResponse>(null) }
            else respuesta(RecuperacionResponse(token.orEmpty()))
        }
        override suspend fun restablecer(request: RestablecerRequest): Response<Unit> {
            restablecer = request
            return respuesta(Unit)
        }
    }
    @Before fun preparar() { Dispatchers.setMain(dispatcher); api = FakeApi(); vm = CuentaViewModel(CuentaRepository(api)) }
    @After fun finalizar() { Dispatchers.resetMain() }
    private fun avanzar() = dispatcher.scheduler.advanceUntilIdle()
    @Test fun actualizaPerfilYNormalizaCampos() {
        var exito = false
        vm.editar(" Ana ", " ana@example.cl ", "actual") { exito = true }
        assertTrue(vm.ocupado); avanzar(); assertTrue(exito); assertFalse(vm.ocupado)
        assertEquals(PerfilRequest("Ana", "ana@example.cl", "actual"), api.perfil)
    }
    @Test fun perfilInvalidoNoLlamaApi() {
        vm.editar("Ana2", "mal", "") { fail() }; avanzar(); assertEquals(0, api.llamadas); assertNotNull(vm.mensaje)
    }
    @Test fun generaCodigoYLoLimpia() {
        vm.generar(" ana@example.cl "); avanzar(); assertEquals("ana@example.cl", api.correo)
        assertEquals("A".repeat(43), vm.codigoGenerado); vm.limpiar(); assertNull(vm.codigoGenerado); assertNull(vm.mensaje)
    }
    @Test fun correoInvalidoNoGeneraCodigo() { vm.generar("mal"); avanzar(); assertEquals(0, api.llamadas); assertNotNull(vm.mensaje) }
    @Test fun respuestaSinCodigo() { api.token = null; vm.generar("ana@example.cl"); avanzar(); assertNull(vm.codigoGenerado); assertEquals("No se recibió código", vm.mensaje) }
    @Test fun restableceClave() {
        vm.recuperar("ana@example.cl", "A".repeat(43), "NuevaClave123", "NuevaClave123"); avanzar()
        assertEquals("NuevaClave123", api.restablecer?.nuevaClave); assertTrue(vm.mensaje.orEmpty().contains("restablecida"))
    }
    @Test fun clavesDistintasNoLlamanApi() {
        vm.recuperar("ana@example.cl", "A".repeat(43), "NuevaClave123", "distinta"); avanzar(); assertEquals(0, api.llamadas)
    }
    @Test fun erroresHttp() {
        listOf(400,401,403,404,409,500).forEach { codigo ->
            api.codigo = codigo; vm.generar("ana@example.cl"); avanzar(); assertNotNull(vm.mensaje); assertNull(vm.codigoGenerado); assertFalse(vm.ocupado)
        }
    }
    @Test fun errorConexion() { api.fallo = true; vm.generar("ana@example.cl"); avanzar(); assertEquals("No se pudo conectar con el servidor", vm.mensaje); assertFalse(vm.ocupado) }
    @Test fun noDuplicaOperacion() { vm.generar("ana@example.cl"); vm.generar("ana@example.cl"); avanzar(); assertEquals(1, api.llamadas) }
}
