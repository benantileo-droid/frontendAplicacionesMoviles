package com.example.ataprial

import com.example.ataprial.data.model.TipoUsuario
import com.example.ataprial.data.remote.*
import com.example.ataprial.ui.viewmodel.ValidacionCuenta
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.*
import org.junit.Assert.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CuentaTest {
    @Test fun validaNombre() {
        assertTrue(ValidacionCuenta.nombre("Ana María")); assertFalse(ValidacionCuenta.nombre("Ana2")); assertFalse(ValidacionCuenta.nombre(" "))
        assertFalse(ValidacionCuenta.nombre("a".repeat(101)))
    }
    @Test fun validaCorreo() {
        assertTrue(ValidacionCuenta.correo("ana@example.cl")); assertFalse(ValidacionCuenta.correo("sin-arroba")); assertFalse(ValidacionCuenta.correo("a@b"))
    }
    @Test fun validaClave() {
        assertTrue(ValidacionCuenta.clave("Prueba123")); assertFalse(ValidacionCuenta.clave("corta")); assertFalse(ValidacionCuenta.clave("á".repeat(40))); assertFalse(ValidacionCuenta.clave("        "))
    }
    @Test fun validaCodigo() {
        assertTrue(ValidacionCuenta.codigo("A".repeat(43))); assertFalse(ValidacionCuenta.codigo("123")); assertFalse(ValidacionCuenta.codigo("!".repeat(43)))
    }
    @Test fun reconoceVisor() { assertEquals(TipoUsuario.VISOR, TipoUsuario.valueOf("VISOR")); assertEquals(4, TipoUsuario.entries.size) }
    @Test fun perfilUsaRutaPropiaSinRol() = runBlocking {
        MockWebServer().use { server ->
            server.start()
            val api = Retrofit.Builder().baseUrl(server.url("/")).addConverterFactory(GsonConverterFactory.create()).build().create(CuentaApi::class.java)
            server.enqueue(MockResponse().setResponseCode(200).setBody("""{"id":"u1","nombre":"Ana","correo":"ana@example.cl","rol":"VISOR"}"""))
            assertEquals("VISOR", api.perfil(PerfilRequest("Ana", "ana@example.cl", "actual")).body()?.rol)
            val peticion = server.takeRequest()
            assertEquals("PUT", peticion.method); assertEquals("/api/usuarios/perfil", peticion.path); assertFalse(peticion.body.readUtf8().contains("rol"))
        }
    }
    @Test fun recuperacionUsaCodigoYEndpoint() = runBlocking {
        MockWebServer().use { server ->
            server.start()
            val api = Retrofit.Builder().baseUrl(server.url("/")).addConverterFactory(GsonConverterFactory.create()).build().create(CuentaApi::class.java)
            server.enqueue(MockResponse().setResponseCode(204))
            assertTrue(api.restablecer(RestablecerRequest("ana@example.cl", "A".repeat(43), "NuevaClave123")).isSuccessful)
            val peticion = server.takeRequest()
            assertEquals("POST", peticion.method); assertEquals("/api/usuarios/recuperacion/restablecer", peticion.path); assertTrue(peticion.body.readUtf8().contains("codigo"))
        }
    }
    @Test fun jefaturaSolicitaCodigo() = runBlocking {
        MockWebServer().use { server ->
            server.start()
            val api = Retrofit.Builder().baseUrl(server.url("/")).addConverterFactory(GsonConverterFactory.create()).build().create(CuentaApi::class.java)
            server.enqueue(MockResponse().setResponseCode(200).setBody("""{"codigo":"token"}"""))
            assertEquals("token", api.generar(SolicitarRecuperacionRequest("ana@example.cl")).body()?.codigo)
            val peticion = server.takeRequest()
            assertEquals("POST", peticion.method); assertEquals("/api/usuarios/recuperacion/codigo", peticion.path)
        }
    }
}
