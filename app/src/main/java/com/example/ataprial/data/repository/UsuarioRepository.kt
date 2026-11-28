package com.example.ataprial.data.repository

import com.example.ataprial.data.remote.RetrofitClient
import com.example.ataprial.data.remote.UsuarioApi
import com.example.ataprial.data.remote.dto.LoginRequest
import com.example.ataprial.data.remote.dto.RegistroRequest
import com.example.ataprial.data.remote.dto.UsuarioRequest
import com.example.ataprial.data.remote.dto.UsuarioResponse
import com.example.ataprial.data.session.SessionManager

class UsuarioRepository(
    private val api: UsuarioApi = RetrofitClient.usuarios.create(UsuarioApi::class.java)
) {

    // INICIAR SESION

    suspend fun login(
        correo: String,
        clave: String
    ): UsuarioResponse? {

        val response = api.login(
            LoginRequest(correo, clave)
        )

        if (response.isSuccessful) {

            val datos = response.body()

            if (datos != null && datos.token.isNotBlank()) {

                SessionManager.guardarToken(datos.token)

                return datos.usuario
            }
        }

        return null
    }

    // REGISTRO PUBLICO

    suspend fun registrar(
        nombre: String,
        correo: String,
        clave: String
    ) = api.registrar(
        RegistroRequest(nombre, correo, clave)
    )

    // CREAR USUARIO COMO JEFATURA

    suspend fun crearUsuario(
        nombre: String,
        correo: String,
        clave: String,
        rol: String
    ) = api.crearUsuario(
        UsuarioRequest(nombre, correo, clave, rol)
    )

    // LISTAR USUARIOS

    suspend fun listarUsuarios() =
        api.listarUsuarios()

    // BUSCAR USUARIO

    suspend fun buscarUsuario(id: String) =
        api.buscarUsuario(id)

    // ACTUALIZAR USUARIO

    suspend fun actualizarUsuario(
        id: String,
        nombre: String,
        correo: String,
        clave: String,
        rol: String
    ) = api.actualizarUsuario(
        id,
        UsuarioRequest(nombre, correo, clave, rol)
    )

    // ELIMINAR USUARIO

    suspend fun eliminarUsuario(id: String) =
        api.eliminarUsuario(id)
}