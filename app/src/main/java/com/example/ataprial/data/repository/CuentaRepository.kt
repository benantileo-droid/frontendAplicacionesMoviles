package com.example.ataprial.data.repository

import com.example.ataprial.data.remote.*

class CuentaRepository(private val api: CuentaApi = RetrofitClient.usuarios.create(CuentaApi::class.java)) {
    suspend fun perfil(nombre: String, correo: String, clave: String) = api.perfil(PerfilRequest(nombre.trim(), correo.trim(), clave))
    suspend fun generar(correo: String) = api.generar(SolicitarRecuperacionRequest(correo.trim()))
    suspend fun restablecer(correo: String, codigo: String, clave: String) = api.restablecer(RestablecerRequest(correo.trim(), codigo.trim(), clave))
}
