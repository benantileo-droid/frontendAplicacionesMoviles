package com.example.ataprial.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ataprial.data.dao.GranjaDao
import com.example.ataprial.data.model.Granja
import com.example.ataprial.data.remote.dto.GranjaResponse
import com.example.ataprial.data.repository.GranjaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Response

class GranjasViewModel(
    private val repository: GranjaRepository = GranjaRepository()
) : ViewModel() {
    private val _granjas = MutableStateFlow<List<Granja>>(emptyList())
    val granjas = _granjas.asStateFlow()

    var cargando by mutableStateOf(false)
        private set
    var mensajeError by mutableStateOf<String?>(null)
        private set

    private fun convertir(dto: GranjaResponse) = Granja(
        id = dto.idGranja,
        nombreGranja = dto.nombreGranja,
        ubicacion = dto.ubicacion.orEmpty()
    )

    private fun errorHttp(codigo: Int): String = when (codigo) {
        400 -> "Datos inválidos"
        401 -> "Sesión inválida o expirada"
        403 -> "No tienes permisos"
        404 -> "Granja no encontrada"
        409 -> "No se puede realizar la operación por un conflicto de datos"
        else -> "Error del servidor: $codigo"
    }

    fun cargarGranjas() {
        if (cargando) return
        cargando = true
        mensajeError = null
        _granjas.value = emptyList()
        viewModelScope.launch {
            try {
                val respuesta = repository.listarGranjas()
                if (respuesta.isSuccessful) {
                    _granjas.value = respuesta.body().orEmpty().map(::convertir)
                } else {
                    mensajeError = errorHttp(respuesta.code())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensajeError = "No se pudieron cargar las granjas"
            } finally {
                cargando = false
            }
        }
    }

    fun guardarGranja(id: String?, nombre: String, ubicacion: String,
                      onResultado: (Boolean, String) -> Unit) {
        if (nombre.isBlank() || nombre.trim().length > 100 || ubicacion.trim().length > 255) {
            onResultado(false, "Revisa el nombre y la ubicación")
            return
        }
        ejecutar(onResultado) {
            val respuesta = if (id == null) repository.crearGranja(nombre.trim(), ubicacion.trim())
            else repository.actualizarGranja(id, nombre.trim(), ubicacion.trim())
            if (respuesta.isSuccessful) {
                respuesta.body()?.let { dto ->
                    val granja = convertir(dto)
                    _granjas.value = _granjas.value.filterNot { it.id == granja.id } + granja
                }
            }
            respuesta
        }
    }

    fun eliminarGranja(id: String, onResultado: (Boolean, String) -> Unit) {
        ejecutar(onResultado) {
            val respuesta = repository.eliminarGranja(id)
            if (respuesta.isSuccessful) {
                _granjas.value = _granjas.value.filterNot { it.id == id }
            }
            respuesta
        }
    }

    private fun ejecutar(onResultado: (Boolean, String) -> Unit,
                         operacion: suspend () -> Response<*>) {
        if (cargando) return
        cargando = true
        mensajeError = null
        viewModelScope.launch {
            try {
                val respuesta = operacion()
                if (respuesta.isSuccessful) onResultado(true, "Operación realizada correctamente")
                else onResultado(false, errorHttp(respuesta.code()))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onResultado(false, "No se pudo completar la operación")
            } finally {
                cargando = false
            }
        }
    }
}

// Compatibilidad temporal con AppNavigation: ya no se usa el DAO.
class GranjasViewModelFactory(@Suppress("UNUSED_PARAMETER") granjaDao: GranjaDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GranjasViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GranjasViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
