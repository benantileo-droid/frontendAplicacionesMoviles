package com.example.ataprial.data.remote.dto

data class LoginResponse(
    val token: String,
    val usuario: UsuarioResponse
)