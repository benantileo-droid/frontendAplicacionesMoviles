package com.example.ataprial.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.ataprial.data.model.TipoUsuario
import com.example.ataprial.data.model.Usuario
import com.example.ataprial.data.model.UsuarioErrores
import com.example.ataprial.data.model.UsuarioUiState
import com.example.ataprial.data.remote.dto.UsuarioResponse
import com.example.ataprial.data.repository.UsuarioRepository
import com.example.ataprial.data.session.SessionManager

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import java.io.IOException

class UsuarioViewModel(
    private val repository: UsuarioRepository = UsuarioRepository(),
    private val correoValido: (String) -> Boolean = {
        android.util.Patterns.EMAIL_ADDRESS.matcher(it).matches()
    }
) : ViewModel() {

    private val _usuarioLogueado =
        MutableStateFlow<Usuario?>(null)

    val usuarioLogueado: StateFlow<Usuario?> =
        _usuarioLogueado.asStateFlow()

    private val _listaUsuarios =
        MutableStateFlow<List<Usuario>>(emptyList())

    val listaUsuarios: StateFlow<List<Usuario>> =
        _listaUsuarios.asStateFlow()

    private val _estado = MutableStateFlow(UsuarioUiState())

    val estado: StateFlow<UsuarioUiState> =
        _estado.asStateFlow()

    var loginCorreo by mutableStateOf("")
    var loginClave by mutableStateOf("")
    var loginError by mutableStateOf<String?>(null)

    var cargandoLogin by mutableStateOf(false)
        private set

    var cargandoOperacion by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    // FORMULARIO

    fun onNombreChange(valor: String) {
        _estado.update {
            it.copy(
                nombre = valor.filter { c -> !c.isDigit() },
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

        val actual = _estado.value

        val errores = UsuarioErrores(

            nombre = when {
                actual.nombre.isBlank() ->
                    "Campo obligatorio"

                actual.nombre.any { it.isDigit() } ->
                    "El nombre no puede contener números"

                actual.nombre.length > 100 ->
                    "Nombre demasiado largo"

                else -> null
            },

            correo = if (
                !correoValido(actual.correo.trim())
                || actual.correo.length > 150
            ) "Correo inválido" else null,

            clave = if (actual.clave.length !in 6..72)
                "La contraseña debe tener entre 6 y 72 caracteres"
            else null,

            rol = if (
                _usuarioLogueado.value != null &&
                actual.rol.isBlank()
            ) "Debe seleccionar un rol" else null
        )

        _estado.update {
            it.copy(errores = errores)
        }

        return listOfNotNull(
            errores.nombre,
            errores.correo,
            errores.clave,
            errores.rol
        ).isEmpty()
    }

    // CONVERTIR RESPUESTA DEL BACKEND

    private fun convertirUsuario(
        respuesta: UsuarioResponse
    ): Usuario {

        return Usuario(
            id = respuesta.id,
            nombre = respuesta.nombre,
            correo = respuesta.correo,
            clave = "",
            rol = TipoUsuario.valueOf(respuesta.rol)
        )
    }

    // INICIAR SESION

    fun iniciarSesion(onSuccess: (Usuario) -> Unit) {

        if (cargandoLogin) return

        if (loginCorreo.isBlank() || loginClave.isBlank()) {

            loginError = "Completa todos los campos"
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

                    val usuario = convertirUsuario(respuesta)

                    _usuarioLogueado.value = usuario

                    loginCorreo = ""
                    loginClave = ""

                    if (usuario.rol == TipoUsuario.JEFATURA) {
                        cargarUsuarios()
                    }

                    onSuccess(usuario)

                } else {

                    loginError = "Credenciales incorrectas"
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                SessionManager.cerrarSesion()

                loginError = "No se pudo conectar con el servidor"

            } catch (e: Exception) {

                SessionManager.cerrarSesion()

                loginError = "Error al iniciar sesión"

            } finally {

                cargandoLogin = false
            }
        }
    }

    // LISTAR USUARIOS

    fun cargarUsuarios() {

        if (_usuarioLogueado.value?.rol != TipoUsuario.JEFATURA) {

            _listaUsuarios.value = emptyList()
            return
        }

        viewModelScope.launch {

            try {

                val response = repository.listarUsuarios()

                if (response.isSuccessful) {

                    _listaUsuarios.value =
                        response.body().orEmpty().map {
                            convertirUsuario(it)
                        }

                } else {

                    mensajeError =
                        "Error al listar usuarios: ${response.code()}"
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                mensajeError = "No se pudieron cargar los usuarios"
            }
        }
    }

    // REGISTRAR USUARIOS

    fun registrarUsuario(
        onResultado: (Boolean, String) -> Unit
    ) {

        if (cargandoOperacion) return

        if (!validarFormulario()) {

            onResultado(false, "Revisa los campos")
            return
        }

        val usuarioActual = _usuarioLogueado.value

        if (
            usuarioActual != null &&
            usuarioActual.rol != TipoUsuario.JEFATURA
        ) {

            onResultado(false, "No tienes permisos")
            return
        }

        val actual = _estado.value

        cargandoOperacion = true

        viewModelScope.launch {

            try {

                val response = if (usuarioActual == null) {

                    repository.registrar(
                        actual.nombre.trim(),
                        actual.correo.trim(),
                        actual.clave
                    )

                } else {

                    repository.crearUsuario(
                        actual.nombre.trim(),
                        actual.correo.trim(),
                        actual.clave,
                        actual.rol
                    )
                }

                if (response.isSuccessful) {

                    _estado.value = UsuarioUiState()

                    cargarUsuarios()

                    onResultado(
                        true,
                        "Usuario registrado correctamente"
                    )

                } else {

                    val mensaje = when (response.code()) {

                        400 -> "Datos inválidos"

                        401 -> "Sesión inválida o expirada"

                        403 -> "No tienes permisos"

                        409 -> "El correo ya está registrado"

                        else -> "Error: ${response.code()}"
                    }

                    onResultado(false, mensaje)
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                onResultado(
                    false,
                    "No se pudo registrar el usuario"
                )

            } finally {

                cargandoOperacion = false
            }
        }
    }

    // ELIMINAR USUARIO

    fun eliminarUsuario(
        usuario: Usuario,
        rolDelEjecutor: TipoUsuario,
        onResultado: (Boolean, String) -> Unit
    ) {

        if (cargandoOperacion) return

        if (
            rolDelEjecutor != TipoUsuario.JEFATURA ||
            _usuarioLogueado.value?.rol != TipoUsuario.JEFATURA
        ) {

            onResultado(false, "No tienes permisos")
            return
        }

        if (usuario.id == _usuarioLogueado.value?.id) {

            onResultado(
                false,
                "No puedes eliminar tu propia cuenta"
            )

            return
        }

        cargandoOperacion = true

        viewModelScope.launch {

            try {

                val response =
                    repository.eliminarUsuario(usuario.id)

                if (response.isSuccessful) {

                    cargarUsuarios()

                    onResultado(
                        true,
                        "Usuario eliminado correctamente"
                    )

                } else {

                    onResultado(
                        false,
                        "No se pudo eliminar: ${response.code()}"
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                onResultado(
                    false,
                    "Error de conexión con el servidor"
                )

            } finally {

                cargandoOperacion = false
            }
        }
    }

    // CERRAR SESION

    fun cerrarSesion(onNavigateOut: () -> Unit) {

        SessionManager.cerrarSesion()

        _usuarioLogueado.value = null
        _listaUsuarios.value = emptyList()
        _estado.value = UsuarioUiState()

        loginCorreo = ""
        loginClave = ""
        loginError = null
        mensajeError = null

        onNavigateOut()
    }
}