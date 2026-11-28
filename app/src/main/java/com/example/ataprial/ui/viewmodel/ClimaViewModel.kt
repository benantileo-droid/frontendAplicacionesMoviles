package com.example.ataprial.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ataprial.data.remote.dto.ClimaActual
import com.example.ataprial.data.repository.ClimaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ClimaViewModel : ViewModel() {

    private val repository = ClimaRepository()

    var clima by mutableStateOf<ClimaActual?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    init {
        cargarClima()
    }

    fun cargarClima() {

        if (cargando) return

        cargando = true
        error = null

        viewModelScope.launch {

            try {

                val response = repository.obtenerClima()

                val datos = response.body()?.current

                if (response.isSuccessful && datos != null) {

                    clima = datos

                } else {

                    error = "No se pudo obtener el clima"
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                error = "No se pudo conectar con Open-Meteo"

            } finally {

                cargando = false
            }
        }
    }

    fun describirClima(codigo: Int): String {

        return when (codigo) {

            0 -> "Despejado"

            1 -> "Mayormente despejado"

            2 -> "Parcialmente nublado"

            3 -> "Nublado"

            45, 48 -> "Niebla"

            51, 53, 55, 56, 57 -> "Llovizna"

            61, 63, 65, 66, 67 -> "Lluvia"

            71, 73, 75, 77 -> "Nieve"

            80, 81, 82 -> "Chubascos"

            85, 86 -> "Chubascos de nieve"

            95, 96, 99 -> "Tormenta"

            else -> "Condición desconocida"
        }
    }
}