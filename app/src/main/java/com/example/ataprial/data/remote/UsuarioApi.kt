package com.example.ataprial.data.remote

import com.example.ataprial.data.remote.dto.LoginRequest
import com.example.ataprial.data.remote.dto.LoginResponse
import com.example.ataprial.data.remote.dto.RegistroRequest
import com.example.ataprial.data.remote.dto.UsuarioRequest
import com.example.ataprial.data.remote.dto.UsuarioResponse

import retrofit2.Response
import retrofit2.http.*

interface UsuarioApi {

    @POST("api/usuarios/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("api/usuarios/registro")
    suspend fun registrar(
        @Body request: RegistroRequest
    ): Response<UsuarioResponse>

    @POST("api/usuarios")
    suspend fun crearUsuario(
        @Body request: UsuarioRequest
    ): Response<UsuarioResponse>

    @GET("api/usuarios")
    suspend fun listarUsuarios():
            Response<List<UsuarioResponse>>

    @GET("api/usuarios/{id}")
    suspend fun buscarUsuario(
        @Path("id") id: String
    ): Response<UsuarioResponse>

    @PUT("api/usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: String,
        @Body request: UsuarioRequest
    ): Response<UsuarioResponse>

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(
        @Path("id") id: String
    ): Response<Unit>
}