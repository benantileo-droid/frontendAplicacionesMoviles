package com.example.ataprial.data.repository

import com.example.ataprial.data.remote.GranjaApi
import com.example.ataprial.data.remote.RetrofitClient
import com.example.ataprial.data.remote.dto.GranjaRequest

class GranjaRepository(
    private val api: GranjaApi = RetrofitClient.granjas.create(GranjaApi::class.java)
) {

    suspend fun listarGranjas() =
        api.listarGranjas()

    suspend fun buscarGranja(id: String) =
        api.buscarGranja(id)

    suspend fun crearGranja(
        nombre: String,
        ubicacion: String
    ) = api.crearGranja(
        GranjaRequest(nombre, ubicacion)
    )

    suspend fun actualizarGranja(
        id: String,
        nombre: String,
        ubicacion: String
    ) = api.actualizarGranja(
        id,
        GranjaRequest(nombre, ubicacion)
    )

    suspend fun eliminarGranja(id: String) =
        api.eliminarGranja(id)
}