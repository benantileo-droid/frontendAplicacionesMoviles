package com.example.ataprial.data.remote.dto

data class GalponRequest(
    val idGranja: String,
    val nombreGalpon: String,
    val temperatura: Double,
    val humedad: Double
)