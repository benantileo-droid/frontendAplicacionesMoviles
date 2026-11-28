package com.example.ataprial

import com.example.ataprial.data.model.TipoUsuario
import com.example.ataprial.data.remote.UsuarioApi
import com.example.ataprial.data.remote.dto.*
import com.example.ataprial.data.repository.UsuarioRepository
import com.example.ataprial.data.session.SessionManager
import com.example.ataprial.ui.viewmodel.UsuarioViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.*
import org.junit.Assert.*
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private lateinit var api: FakeApi
    private lateinit var vm: UsuarioViewModel

    private class FakeApi : UsuarioApi {

        var usuario = UsuarioResponse(
            "u1",
            "Admin",
            "admin@example.cl",
            "JEFATURA"
        )

        val otro = UsuarioResponse(
            "u2",
            "Operario",
            "otro@example.cl",
            "OPERARIO"
        )

        var codigo = 200
        var fallo = false
        var token = "jwt-prueba"
        var llamadas = 0

        var registro: RegistroRequest? = null
        var creacion: UsuarioRequest? = null
        var eliminado: String? = null

        private fun <T> respuesta(valor: T): Response<T> {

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

        override suspend fun login(
            request: LoginRequest
        ) = respuesta(
            LoginResponse(token, usuario)
        )

        override suspend fun registrar(
            request: RegistroRequest
        ): Response<UsuarioResponse> {

            registro = request

            return respuesta(otro)
        }

        override suspend fun crearUsuario(
            request: UsuarioRequest
        ): Response<UsuarioResponse> {

            creacion = request

            return respuesta(otro)
        }

        override suspend fun listarUsuarios() =
            respuesta(listOf(usuario, otro))

        override suspend fun buscarUsuario(
            id: String
        ) = respuesta(otro)

        override suspend fun actualizarUsuario(
            id: String,
            request: UsuarioRequest
        ) = respuesta(otro)

        override suspend fun eliminarUsuario(
            id: String
        ): Response<Unit> {

            eliminado = id

            return respuesta(Unit)
        }
    }

    @Before
    fun preparar() {

        Dispatchers.setMain(dispatcher)

        SessionManager.cerrarSesion()

        api = FakeApi()

        vm = UsuarioViewModel(
            UsuarioRepository(api)
        ) {
            it.matches(
                Regex("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")
            )
        }
    }

    @After
    fun finalizar() {

        SessionManager.cerrarSesion()

        Dispatchers.resetMain()
    }

    private fun avanzar() =
        dispatcher.scheduler.advanceUntilIdle()

    private fun login(
        rol: String = "JEFATURA"
    ) {

        api.usuario = api.usuario.copy(rol = rol)

        vm.loginCorreo = "admin@example.cl"

        vm.loginClave = "Prueba123"

        vm.iniciarSesion { }

        avanzar()
    }

    private fun formulario() {

        vm.onNombreChange("Operario")

        vm.onCorreoChange("otro@example.cl")

        vm.onClaveChange("Prueba123")

        vm.onRolChange("OPERARIO")
    }

    @Test
    fun formularioVacio() {

        assertFalse(vm.validarFormulario())

        assertNotNull(vm.estado.value.errores.nombre)

        assertNotNull(vm.estado.value.errores.correo)

        assertNotNull(vm.estado.value.errores.clave)
    }

    @Test
    fun formularioValidoYNombreSinNumeros() {

        formulario()

        vm.onNombreChange("Operario123")

        assertEquals(
            "Operario",
            vm.estado.value.nombre
        )

        assertTrue(vm.validarFormulario())

        vm.onNombreChange("a".repeat(101))

        assertFalse(vm.validarFormulario())
    }

    @Test
    fun loginVacioNoConsulta() {

        vm.iniciarSesion {
            fail("No debe iniciar sesión")
        }

        assertEquals(
            "Completa todos los campos",
            vm.loginError
        )

        assertEquals(0, api.llamadas)
    }

    @Test
    fun loginJefaturaCargaUsuarios() {

        login()

        assertEquals(
            TipoUsuario.JEFATURA,
            vm.usuarioLogueado.value?.rol
        )

        assertEquals(
            "jwt-prueba",
            SessionManager.obtenerToken()
        )

        assertEquals(
            2,
            vm.listaUsuarios.value.size
        )

        assertEquals(
            "",
            vm.usuarioLogueado.value?.clave
        )

        assertFalse(vm.cargandoLogin)
    }

    @Test
    fun loginOperarioNoCargaLista() {

        login("OPERARIO")

        vm.cargarUsuarios()

        assertTrue(
            vm.listaUsuarios.value.isEmpty()
        )

        assertEquals(1, api.llamadas)
    }

    @Test
    fun loginRechazado() {

        api.codigo = 401

        login()

        assertEquals(
            "Credenciales incorrectas",
            vm.loginError
        )

        assertNull(vm.usuarioLogueado.value)

        assertFalse(SessionManager.tieneSesion())
    }

    @Test
    fun loginSinConexion() {

        api.fallo = true

        login()

        assertEquals(
            "No se pudo conectar con el servidor",
            vm.loginError
        )

        assertFalse(vm.cargandoLogin)
    }

    @Test
    fun loginTokenVacio() {

        api.token = ""

        login()

        assertNull(vm.usuarioLogueado.value)

        assertFalse(SessionManager.tieneSesion())
    }

    @Test
    fun cerrarSesionLimpiaDatos() {

        login()

        var navego = false

        vm.cerrarSesion {
            navego = true
        }

        assertTrue(navego)

        assertFalse(SessionManager.tieneSesion())

        assertNull(vm.usuarioLogueado.value)

        assertTrue(
            vm.listaUsuarios.value.isEmpty()
        )
    }

    @Test
    fun registroPublicoExitoso() {

        formulario()

        var ok: Boolean? = null

        vm.registrarUsuario { exito, _ ->
            ok = exito
        }

        avanzar()

        assertEquals(true, ok)

        assertEquals(
            "otro@example.cl",
            api.registro?.correo
        )

        assertNull(api.creacion)

        assertEquals(
            "",
            vm.estado.value.clave
        )
    }

    @Test
    fun registroInvalidoNoConsulta() {

        vm.registrarUsuario { ok, _ ->
            assertFalse(ok)
        }

        assertEquals(0, api.llamadas)
    }

    @Test
    fun jefaturaCreaUsuario() {

        login()

        formulario()

        vm.registrarUsuario { ok, _ ->
            assertTrue(ok)
        }

        avanzar()

        assertEquals(
            "OPERARIO",
            api.creacion?.rol
        )

        assertNull(api.registro)
    }

    @Test
    fun operarioNoCreaUsuarios() {

        login("OPERARIO")

        formulario()

        vm.registrarUsuario { ok, mensaje ->

            assertFalse(ok)

            assertEquals(
                "No tienes permisos",
                mensaje
            )
        }

        assertNull(api.creacion)
    }

    @Test
    fun registroManejaErroresHttp() {

        formulario()

        mapOf(
            400 to "Datos inválidos",
            401 to "Sesión inválida o expirada",
            403 to "No tienes permisos",
            409 to "El correo ya está registrado",
            500 to "Error: 500"
        ).forEach { (codigo, esperado) ->

            api.codigo = codigo

            var mensaje = ""

            vm.registrarUsuario { ok, texto ->

                assertFalse(ok)

                mensaje = texto
            }

            avanzar()

            assertEquals(
                esperado,
                mensaje
            )

            assertFalse(vm.cargandoOperacion)
        }
    }

    @Test
    fun jefaturaEliminaOtroUsuario() {

        login()

        vm.eliminarUsuario(
            vm.listaUsuarios.value.last(),
            TipoUsuario.JEFATURA
        ) { ok, _ ->

            assertTrue(ok)
        }

        avanzar()

        assertEquals(
            "u2",
            api.eliminado
        )
    }

    @Test
    fun noEliminaSuPropiaCuenta() {

        login()

        vm.eliminarUsuario(
            vm.usuarioLogueado.value!!,
            TipoUsuario.JEFATURA
        ) { ok, mensaje ->

            assertFalse(ok)

            assertEquals(
                "No puedes eliminar tu propia cuenta",
                mensaje
            )
        }

        assertNull(api.eliminado)
    }

    @Test
    fun eliminacionRechazadaPorServidor() {

        login()

        api.codigo = 403

        vm.eliminarUsuario(
            vm.listaUsuarios.value.last(),
            TipoUsuario.JEFATURA
        ) { ok, mensaje ->

            assertFalse(ok)

            assertEquals(
                "No se pudo eliminar: 403",
                mensaje
            )
        }

        avanzar()

        assertFalse(vm.cargandoOperacion)
    }

    @Test
    fun listadoRechazadoPorServidor() {

        login()

        api.codigo = 500

        vm.cargarUsuarios()

        avanzar()

        assertEquals(
            "Error al listar usuarios: 500",
            vm.mensajeError
        )
    }
}