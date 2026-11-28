package com.example.ataprial.data.remote.dto

data class GalponResponse(
    val idGalpon: String,
    val idGranja: String,
    val nombreGalpon: String,
    val temperatura: Double,
    val humedad: Double,
    val estadoGalpon: String,
    val fechaActualizacion: String?,
    val alertasActivas: Boolean
)