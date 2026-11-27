package com.example.ataprial.data.session

object SessionManager {

    private var token: String? = null

    fun guardarToken(nuevoToken: String) {
        token = nuevoToken
    }

    fun obtenerToken(): String? {
        return token
    }

    fun cerrarSesion() {
        token = null
    }

    fun tieneSesion(): Boolean {
        return !token.isNullOrBlank()
    }
}