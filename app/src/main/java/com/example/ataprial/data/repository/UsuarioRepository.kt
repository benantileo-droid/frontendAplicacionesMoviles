package com.example.ataprial.data.repository

import com.example.ataprial.data.remote.RetrofitClient
import com.example.ataprial.data.remote.UsuarioApi
import com.example.ataprial.data.remote.dto.LoginRequest
import com.example.ataprial.data.remote.dto.UsuarioResponse
import com.example.ataprial.data.session.SessionManager

class UsuarioRepository {

    private val api = RetrofitClient.usuarios
        .create(UsuarioApi::class.java)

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
}