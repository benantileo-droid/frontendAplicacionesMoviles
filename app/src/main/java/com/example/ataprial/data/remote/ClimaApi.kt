package com.example.ataprial.data.remote

import com.example.ataprial.data.remote.dto.ClimaResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ClimaApi {

    @GET("v1/forecast")
    suspend fun obtenerClima(

        @Query("latitude")
        latitud: Double = -33.69,

        @Query("longitude")
        longitud: Double = -71.21,

        @Query("current")
        variables: String =
            "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code",

        @Query("timezone")
        zonaHoraria: String = "America/Santiago"

    ): Response<ClimaResponse>
}