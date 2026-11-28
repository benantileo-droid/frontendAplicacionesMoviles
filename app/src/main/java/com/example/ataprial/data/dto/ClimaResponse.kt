package com.example.ataprial.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ClimaResponse(
    val current: ClimaActual
)

data class ClimaActual(

    val time: String,

    @SerializedName("temperature_2m")
    val temperatura: Double,

    @SerializedName("relative_humidity_2m")
    val humedad: Int,

    @SerializedName("wind_speed_10m")
    val velocidadViento: Double,

    @SerializedName("weather_code")
    val codigoClima: Int
)