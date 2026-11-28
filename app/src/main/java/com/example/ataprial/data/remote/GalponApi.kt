package com.example.ataprial.data.remote

import com.example.ataprial.data.remote.dto.GalponRequest
import com.example.ataprial.data.remote.dto.GalponResponse
import retrofit2.Response
import retrofit2.http.*

interface GalponApi {

    @GET("api/v1/galpon")
    suspend fun listarGalpones(
        @Query("idGranja") idGranja: String? = null
    ): Response<List<GalponResponse>>

    @GET("api/v1/galpon/{idGalpon}")
    suspend fun buscarGalpon(
        @Path("idGalpon") id: String
    ): Response<GalponResponse>

    @POST("api/v1/galpon")
    suspend fun crearGalpon(
        @Body request: GalponRequest
    ): Response<GalponResponse>

    @PUT("api/v1/galpon/{idGalpon}")
    suspend fun actualizarGalpon(
        @Path("idGalpon") id: String,
        @Body request: GalponRequest
    ): Response<GalponResponse>

    @DELETE("api/v1/galpon/{idGalpon}")
    suspend fun eliminarGalpon(
        @Path("idGalpon") id: String
    ): Response<Unit>
}