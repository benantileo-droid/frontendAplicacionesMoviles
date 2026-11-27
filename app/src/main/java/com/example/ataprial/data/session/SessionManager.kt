package com.example.ataprial.data.session

object SessionManager {

    var token: String? = null
        private set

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