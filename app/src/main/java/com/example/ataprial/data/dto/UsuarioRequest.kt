package com.example.ataprial.data.remote.dto

data class UsuarioRequest(
    val nombre: String,
    val correo: String,
    val clave: String,
    val rol: String
)