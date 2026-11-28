package com.example.ataprial.data.repository

import com.example.ataprial.data.remote.GalponApi
import com.example.ataprial.data.remote.RetrofitClient
import com.example.ataprial.data.remote.dto.GalponRequest

class GalponRepository(
    private val api: GalponApi =
        RetrofitClient.galpones.create(GalponApi::class.java)
) {

    suspend fun listarGalpones(
        idGranja: String? = null
    ) = api.listarGalpones(idGranja)

    suspend fun buscarGalpon(id: String) =
        api.buscarGalpon(id)

    suspend fun crearGalpon(
        idGranja: String,
        nombre: String,
        temperatura: Double,
        humedad: Double
    ) = api.crearGalpon(
        GalponRequest(
            idGranja,
            nombre,
            temperatura,
            humedad
        )
    )

    suspend fun actualizarGalpon(
        id: String,
        idGranja: String,
        nombre: String,
        temperatura: Double,
        humedad: Double
    ) = api.actualizarGalpon(
        id,
        GalponRequest(
            idGranja,
            nombre,
            temperatura,
            humedad
        )
    )

    suspend fun eliminarGalpon(id: String) =
        api.eliminarGalpon(id)
}