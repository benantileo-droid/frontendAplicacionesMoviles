package com.example.ataprial.data.remote

import com.example.ataprial.data.remote.dto.GranjaRequest
import com.example.ataprial.data.remote.dto.GranjaResponse

import retrofit2.Response
import retrofit2.http.*

interface GranjaApi {

    @GET("api/granjas")
    suspend fun listarGranjas():
            Response<List<GranjaResponse>>

    @GET("api/granjas/{idGranja}")
    suspend fun buscarGranja(
        @Path("idGranja") id: String
    ): Response<GranjaResponse>

    @POST("api/granjas")
    suspend fun crearGranja(
        @Body request: GranjaRequest
    ): Response<GranjaResponse>

    @PUT("api/granjas/{idGranja}")
    suspend fun actualizarGranja(
        @Path("idGranja") id: String,
        @Body request: GranjaRequest
    ): Response<GranjaResponse>

    @DELETE("api/granjas/{idGranja}")
    suspend fun eliminarGranja(
        @Path("idGranja") id: String
    ): Response<Unit>
}