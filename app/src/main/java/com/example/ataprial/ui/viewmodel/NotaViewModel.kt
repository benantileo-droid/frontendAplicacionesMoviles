package com.example.ataprial.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ataprial.data.local.NotaDao
import com.example.ataprial.data.repository.NotaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class NotaViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = NotaDao(application)
    private val repository = NotaRepository(dao)
    var texto by mutableStateOf("")
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set
    var ocupado by mutableStateOf(false)
        private set
    fun cambiar(valor: String) { texto = valor; mensaje = null }
    fun cargar(id: String) = ejecutar { texto = repository.obtener(id) }
    fun guardar(id: String) {
        if (texto.isBlank() || texto.length > 500) { mensaje = "Escribe una nota de 1 a 500 caracteres"; return }
        val valor = texto.trim()
        ejecutar { repository.guardar(id, valor); texto = valor; mensaje = "Nota guardada en este dispositivo" }
    }
    fun eliminar(id: String) = ejecutar { repository.eliminar(id); texto = ""; mensaje = "Nota eliminada" }
    private fun ejecutar(accion: suspend () -> Unit) {
        if (ocupado) return
        ocupado = true; mensaje = null
        viewModelScope.launch {
            try { accion() } catch (e: CancellationException) { throw e }
            catch (e: Exception) { mensaje = "No se pudo acceder a los datos locales" }
            finally { ocupado = false }
        }
    }
    override fun onCleared() { super.onCleared(); dao.close() }
}
