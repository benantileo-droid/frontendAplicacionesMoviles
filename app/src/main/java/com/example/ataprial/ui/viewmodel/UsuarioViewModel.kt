package com.example.ataprial.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ataprial.data.database.AppDatabase
import com.example.ataprial.data.model.TipoUsuario
import com.example.ataprial.data.model.Usuario
import com.example.ataprial.data.model.UsuarioErrores
import com.example.ataprial.data.model.UsuarioUiState
import com.example.ataprial.data.repository.UsuarioRepository
import com.example.ataprial.data.session.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.UUID

class UsuarioViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = UsuarioRepository()

    private val usuarioDao =
        AppDatabase.getDatabase(application).usuarioDao()

    private val _usuarioLogueado =
        MutableStateFlow<Usuario?>(null)

    val usuarioLogueado: StateFlow<Usuario?> =
        _usuarioLogueado.asStateFlow()

    var loginCorreo by mutableStateOf("")
    var loginClave by mutableStateOf("")
    var loginError by mutableStateOf<String?>(null)
    var cargandoLogin by mutableStateOf(false)
        private set

    private val _estado = MutableStateFlow(UsuarioUiState())

    val estado: StateFlow<UsuarioUiState> =
        _estado.asStateFlow()

    val listaUsuarios: StateFlow<List<Usuario>> =
        usuarioDao.obtenerTodosLosUsuarios()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun onNombreChange(valor: String) {
        val textoSinNumeros = valor.filter { !it.isDigit() }

        _estado.update {
            it.copy(
                nombre = textoSinNumeros,
                errores = it.errores.copy(nombre = null)
            )
        }
    }

    fun onCorreoChange(valor: String) {
        _estado.update {
            it.copy(
                correo = valor,
                errores = it.errores.copy(correo = null)
            )
        }
    }

    fun onClaveChange(valor: String) {
        _estado.update {
            it.copy(
                clave = valor,
                errores = it.errores.copy(clave = null)
            )
        }
    }

    fun onRolChange(valor: String) {
        _estado.update {
            it.copy(
                rol = valor,
                errores = it.errores.copy(rol = null)
            )
        }
    }

    fun validarFormulario(): Boolean {

        val estadoActual = _estado.value

        val errores = UsuarioErrores(
            nombre = when {
                estadoActual.nombre.isBlank() ->
                    "Campo obligatorio"

                estadoActual.nombre.any { it.isDigit() } ->
                    "El nombre no puede contener números"

                else -> null
            },

            correo = if (!estadoActual.correo.contains("@"))
                "Correo inválido" else null,

            clave = if (estadoActual.clave.length < 6)
                "Contraseña de al menos 6 caracteres" else null,

            rol = if (estadoActual.rol.isBlank())
                "Debe seleccionar un rol" else null
        )

        _estado.update { it.copy(errores = errores) }

        return listOfNotNull(
            errores.nombre,
            errores.correo,
            errores.clave,
            errores.rol
        ).isEmpty()
    }

    // LOGIN CON MICROSERVICIO

    fun iniciarSesion(onSuccess: (Usuario) -> Unit) {

        if (cargandoLogin) return

        if (loginCorreo.isBlank() || loginClave.isBlank()) {
            loginError = "Por favor, completa todos los campos"
            return
        }

        cargandoLogin = true
        loginError = null
        SessionManager.cerrarSesion()

        viewModelScope.launch {

            try {

                val respuesta = repository.login(
                    loginCorreo.trim(),
                    loginClave
                )

                if (respuesta != null) {

                    val usuario = Usuario(
                        id = respuesta.id,
                        nombre = respuesta.nombre,
                        correo = respuesta.correo,
                        clave = "",
                        rol = TipoUsuario.valueOf(respuesta.rol)
                    )

                    _usuarioLogueado.value = usuario

                    loginCorreo = ""
                    loginClave = ""
                    loginError = null

                    onSuccess(usuario)

                } else {

                    loginError =
                        "No se pudo iniciar sesión. Revisa tus credenciales"

                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                SessionManager.cerrarSesion()

                loginError = "No se pudo conectar con el servidor"

            } catch (e: Exception) {

                SessionManager.cerrarSesion()

                loginError =
                    "Error al iniciar sesión"

            } finally {

                cargandoLogin = false
            }
        }
    }

    // CERRAR SESION

    fun cerrarSesion(onNavigateOut: () -> Unit) {

        SessionManager.cerrarSesion()

        _usuarioLogueado.value = null

        loginCorreo = ""
        loginClave = ""
        loginError = null

        onNavigateOut()
    }

    // REGISTRO LOCAL TEMPORAL

    fun registrarUsuario(): Boolean {

        if (!validarFormulario()) return false

        val actualUsuario = _usuarioLogueado.value

        val esAutoregistro = actualUsuario == null

        val esJefe =
            actualUsuario?.rol == TipoUsuario.JEFATURA

        if (!esAutoregistro && !esJefe) {
            return false
        }

        val estadoActual = _estado.value

        val tipoUsuario = runCatching {
            TipoUsuario.valueOf(estadoActual.rol)
        }.getOrDefault(TipoUsuario.OPERARIO)

        val nuevoUsuario = Usuario(
            id = UUID.randomUUID().toString(),
            nombre = estadoActual.nombre,
            correo = estadoActual.correo,
            clave = estadoActual.clave,
            rol = tipoUsuario
        )

        viewModelScope.launch {
            usuarioDao.insertarUsuario(nuevoUsuario)
        }

        _estado.update { UsuarioUiState() }

        return true
    }

    // ELIMINACION LOCAL TEMPORAL

    fun eliminarUsuario(
        usuario: Usuario,
        rolDelEjecutor: TipoUsuario
    ) {

        if (rolDelEjecutor == TipoUsuario.JEFATURA) {

            viewModelScope.launch {
                usuarioDao.eliminarUsuario(usuario)
            }
        }
    }
}