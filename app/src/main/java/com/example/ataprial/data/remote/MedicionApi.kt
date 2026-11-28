package com.example.ataprial.data.remote

import retrofit2.Response
import retrofit2.http.*

data class MedicionRequest(val idGalpon: String, val temperatura: Double, val humedad: Double)
data class MedicionResponse(val idMedicion: String, val idGalpon: String, val temperatura: Double, val humedad: Double, val fechaHora: String)

interface MedicionApi {
    @GET("api/v1/medicion")
    suspend fun listar(@Query("idGalpon") id: String? = null): Response<List<MedicionResponse>>
    @POST("api/v1/medicion")
    suspend fun registrar(@Body request: MedicionRequest): Response<MedicionResponse>
}
