package com.example.ataprial.data.repository

import com.example.ataprial.data.remote.ClimaRetrofitClient

class ClimaRepository {

    private val api = ClimaRetrofitClient.api

    suspend fun obtenerClima() =
        api.obtenerClima()
}