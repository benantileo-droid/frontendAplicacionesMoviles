package com.example.ataprial.ui.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ataprial.data.repository.CuentaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.Response

object ValidacionCuenta {
    fun correo(valor: String) = valor.trim().length <= 150 && Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(valor.trim())
    fun nombre(valor: String) = valor.isNotBlank() && valor.trim().length <= 100 && valor.none { it.isDigit() }
    fun clave(valor: String) = valor.length >= 8 && valor.toByteArray(Charsets.UTF_8).size <= 72 && valor.isNotBlank()
    fun codigo(valor: String) = Regex("[A-Za-z0-9_-]{43}").matches(valor.trim())
}
class CuentaViewModel(private val repository: CuentaRepository = CuentaRepository()) : ViewModel() {
    var ocupado by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set
    var codigoGenerado by mutableStateOf<String?>(null)
        private set
    fun limpiar() { mensaje = null; codigoGenerado = null }
    fun editar(nombre: String, correo: String, actual: String, exito: () -> Unit) {
        if (!ValidacionCuenta.nombre(nombre) || !ValidacionCuenta.correo(correo) || actual.isBlank() || actual.toByteArray().size > 72) {
            mensaje = "Revisa nombre, correo y contraseña actual"; return
        }
        ejecutar({ repository.perfil(nombre, correo, actual) }) { mensaje = "Perfil actualizado"; exito() }
    }
    fun generar(correo: String) {
        if (!ValidacionCuenta.correo(correo)) { mensaje = "Correo inválido"; return }
        codigoGenerado = null
        ejecutar({ repository.generar(correo) }) { respuesta -> codigoGenerado = respuesta.body()?.codigo; mensaje = if (codigoGenerado != null) "Entrega el código de forma privada tras verificar la identidad" else "No se recibió código" }
    }
    fun recuperar(correo: String, codigo: String, clave: String, repetir: String) {
        if (!ValidacionCuenta.correo(correo) || !ValidacionCuenta.codigo(codigo) || !ValidacionCuenta.clave(clave) || clave != repetir) {
            mensaje = "Revisa correo, código y contraseña (mínimo 8 caracteres; deben coincidir)"; return
        }
        ejecutar({ repository.restablecer(correo, codigo, clave) }) { mensaje = "Contraseña restablecida. Ya puedes iniciar sesión." }
    }
    private fun <T> ejecutar(operacion: suspend () -> Response<T>, exito: (Response<T>) -> Unit) {
        if (ocupado) return
        ocupado = true; mensaje = null
        viewModelScope.launch {
            try {
                val respuesta = operacion()
                if (respuesta.isSuccessful) exito(respuesta) else mensaje = when (respuesta.code()) {
                    400 -> "Datos inválidos o código vencido"
                    401 -> "Sesión inválida"
                    403 -> "Acceso denegado o contraseña actual incorrecta"
                    404 -> "Usuario no encontrado"
                    409 -> "Correo ocupado"
                    else -> "Error del servidor: ${respuesta.code()}"
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { mensaje = "No se pudo conectar con el servidor" }
            finally { ocupado = false }
        }
    }
}
