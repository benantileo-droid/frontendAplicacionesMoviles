package com.example.ataprial.data.model

import java.util.Date

enum class EstadoGalpon {
    NORMAL,
    ADVERTENCIA,
    CRITICO
}

data class Galpon(
    val id: String,
    val granjaId: String,
    val nombreGalpon: String,
    val temperatura: Double,
    val humedad: Double,
    val estadoGalpon: EstadoGalpon,
    val fechaActualizacion: Date,
    val alertasActivas: Boolean
)

data class MedicionGalpon(
    val id: String = java.util.UUID.randomUUID().toString(),
    val galponId: String,
    val temperatura: Double,
    val humedad: Double,
    val fechaHora: String =
        android.text.format.DateFormat.format(
            "dd/MM/yyyy HH:mm",
            java.util.Date()
        ).toString()
)

data class GalponConMediciones(
    val galpon: Galpon,
    val historialMediciones: List<MedicionGalpon>
)