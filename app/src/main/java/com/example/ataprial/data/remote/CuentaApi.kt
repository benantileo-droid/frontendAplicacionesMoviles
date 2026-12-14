package com.example.ataprial.data.remote

import com.example.ataprial.data.remote.dto.UsuarioResponse
import retrofit2.Response
import retrofit2.http.*

data class PerfilRequest(val nombre: String, val correo: String, val claveActual: String)
data class SolicitarRecuperacionRequest(val correo: String)
data class RecuperacionResponse(val codigo: String)
data class RestablecerRequest(val correo: String, val codigo: String, val nuevaClave: String)

interface CuentaApi {
    @PUT("api/usuarios/perfil")
    suspend fun perfil(@Body request: PerfilRequest): Response<UsuarioResponse>
    @POST("api/usuarios/recuperacion/codigo")
    suspend fun generar(@Body request: SolicitarRecuperacionRequest): Response<RecuperacionResponse>
    @POST("api/usuarios/recuperacion/restablecer")
    suspend fun restablecer(@Body request: RestablecerRequest): Response<Unit>
}
