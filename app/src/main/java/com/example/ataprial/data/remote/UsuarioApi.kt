package com.example.ataprial.data.remote

import com.example.ataprial.data.remote.dto.LoginRequest
import com.example.ataprial.data.remote.dto.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface UsuarioApi {

    @POST("api/usuarios/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>
}