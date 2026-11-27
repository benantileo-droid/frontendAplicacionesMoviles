package com.example.ataprial.data.repository

import com.example.ataprial.data.remote.RetrofitClient
import com.example.ataprial.data.remote.UsuarioApi
import com.example.ataprial.data.remote.dto.LoginRequest
import com.example.ataprial.data.session.SessionManager

class UsuarioRepository {

    private val api = RetrofitClient.usuarios
        .create(UsuarioApi::class.java)

    suspend fun login(
        correo: String,
        clave: String
    ): Boolean {

        val response = api.login(
            LoginRequest(correo, clave)
        )

        if (response.isSuccessful) {

            val token = response.body()?.token

            if (!token.isNullOrBlank()) {
                SessionManager.guardarToken(token)
                return true
            }
        }

        return false
    }
}