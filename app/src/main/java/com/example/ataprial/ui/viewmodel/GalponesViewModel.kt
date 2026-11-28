package com.example.ataprial.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ataprial.data.dao.GalponDao
import com.example.ataprial.data.dao.MedicionGalponDao
import com.example.ataprial.data.model.*
import com.example.ataprial.data.remote.*
import com.example.ataprial.data.repository.GalponRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class GalponesViewModel(
    private val repository: GalponRepository =
        GalponRepository(),

    private val medicionApi: MedicionApi =
        RetrofitClient.medicion.create(MedicionApi::class.java)

) : ViewModel() {

    private var granjaActiva = ""
    private var carga: Job? = null

    private val _galpones =
        MutableStateFlow<List<GalponConMediciones>>(emptyList())

    val galpones = _galpones.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)

    val error = _error.asStateFlow()

    private val _ocupado = MutableStateFlow(false)

    val ocupado = _ocupado.asStateFlow()

    fun establecerGranjaActiva(granjaId: String) {

        granjaActiva = granjaId

        _galpones.value = emptyList()

        recargar()
    }

    private fun fecha(texto: String?): Date {

        if (texto == null) return Date(0)

        return try {

            val limpio =
                texto.replace(Regex("\\.\\d+Z$"), "Z")

            SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                Locale.US
            ).apply {

                timeZone = TimeZone.getTimeZone("UTC")

            }.parse(limpio) ?: Date(0)

        } catch (_: Exception) {

            Date(0)
        }
    }

    fun recargar() {

        carga?.cancel()

        val filtro = granjaActiva

        carga = viewModelScope.launch {

            try {

                _error.value = null

                val respuesta = repository.listarGalpones(
                    filtro.takeIf { it.isNotBlank() }
                )

                if (!respuesta.isSuccessful) {

                    _error.value =
                        "Error al listar: ${respuesta.code()}"

                    return@launch
                }

                val lista = respuesta.body().orEmpty().map { dto ->

                    GalponConMediciones(

                        Galpon(
                            dto.idGalpon,
                            dto.idGranja,
                            dto.nombreGalpon,
                            dto.temperatura,
                            dto.humedad,
                            EstadoGalpon.valueOf(dto.estadoGalpon),
                            fecha(dto.fechaActualizacion),
                            dto.alertasActivas
                        ),

                        emptyList()
                    )
                }

                _galpones.value = lista

                try {

                    val historial = medicionApi.listar()

                    if (!historial.isSuccessful) {

                        _error.value =
                            "Historial no disponible: ${historial.code()}"

                        return@launch
                    }

                    val porGalpon = historial.body()
                        .orEmpty()
                        .groupBy { it.idGalpon }

                    _galpones.value = lista.map { item ->

                        item.copy(

                            historialMediciones =
                                porGalpon[item.galpon.id]
                                    .orEmpty()
                                    .sortedBy { fecha(it.fechaHora) }
                                    .map {

                                        MedicionGalpon(
                                            it.idMedicion,
                                            it.idGalpon,
                                            it.temperatura,
                                            it.humedad,

                                            SimpleDateFormat(
                                                "dd/MM/yyyy HH:mm",
                                                Locale.getDefault()
                                            ).format(fecha(it.fechaHora))
                                        )
                                    }
                        )
                    }

                } catch (e: CancellationException) {

                    throw e

                } catch (_: Exception) {

                    _error.value = "Historial no disponible"
                }

            } catch (e: CancellationException) {

                throw e

            } catch (_: Exception) {

                _error.value =
                    "No se pudieron cargar los galpones"
            }
        }
    }

    private class MedicionInicialPendiente :
        RuntimeException()

    private fun operar(
        resultado: (Boolean, String) -> Unit,
        accion: suspend () -> retrofit2.Response<*>
    ) {

        if (_ocupado.value) return

        _ocupado.value = true

        viewModelScope.launch {

            try {

                val r = accion()

                if (r.isSuccessful) {

                    recargar()

                    resultado(
                        true,
                        "Operación realizada correctamente"
                    )

                } else {

                    resultado(
                        false,
                        "No se pudo guardar: HTTP ${r.code()}"
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (_: MedicionInicialPendiente) {

                recargar()

                resultado(
                    true,
                    "Galpón creado, pero falta registrar la medición inicial con Medir"
                )

            } catch (_: Exception) {

                resultado(
                    false,
                    "Error de conexión con el servidor"
                )

            } finally {

                _ocupado.value = false
            }
        }
    }

    fun agregarGalpon(
        nombre: String,
        tempStr: String,
        humidityStr: String,
        granjaId: String,
        resultado: (Boolean, String) -> Unit
    ) {

        guardarGalpon(
            null,
            nombre,
            tempStr,
            humidityStr,
            granjaId,
            resultado
        )
    }

    fun guardarGalpon(
        id: String?,
        nombre: String,
        tempStr: String,
        humidityStr: String,
        granjaId: String,
        resultado: (Boolean, String) -> Unit
    ) {

        val t = tempStr.replace(',', '.').toDoubleOrNull()

        val h = humidityStr.replace(',', '.').toDoubleOrNull()

        if (
            nombre.isBlank() ||
            nombre.length > 255 ||
            granjaId.isBlank() ||
            t == null ||
            !t.isFinite() ||
            h == null ||
            h !in 0.0..100.0
        ) {

            resultado(
                false,
                "Completa los campos; humedad entre 0 y 100"
            )

            return
        }

        operar(resultado) {

            if (id == null) {

                val creada = repository.crearGalpon(
                    granjaId,
                    nombre.trim(),
                    t,
                    h
                )

                if (creada.isSuccessful) {

                    val galpon = creada.body()

                    if (galpon == null) {

                        recargar()

                        throw IllegalStateException(
                            "Respuesta de creación vacía"
                        )
                    }

                    val inicial = try {

                        medicionApi.registrar(
                            MedicionRequest(
                                galpon.idGalpon,
                                t,
                                h
                            )
                        )

                    } catch (e: CancellationException) {

                        throw e

                    } catch (_: Exception) {

                        null
                    }

                    if (inicial?.isSuccessful != true) {

                        recargar()

                        throw MedicionInicialPendiente()
                    }
                }

                creada

            } else {

                val actual = repository.buscarGalpon(id)

                if (!actual.isSuccessful || actual.body() == null) {

                    actual

                } else {

                    val g = actual.body()!!

                    repository.actualizarGalpon(
                        id,
                        g.idGranja,
                        nombre.trim(),
                        g.temperatura,
                        g.humedad
                    )
                }
            }
        }
    }

    fun eliminarGalpon(
        id: String,
        resultado: (Boolean, String) -> Unit
    ) = operar(resultado) {

        repository.eliminarGalpon(id)
    }

    fun registrarMedicion(
        galpon: Galpon,
        nuevaTempStr: String,
        nuevaHumStr: String,
        resultado: (Boolean, String) -> Unit
    ) {

        val t = nuevaTempStr
            .replace(',', '.')
            .toDoubleOrNull()

        val h = nuevaHumStr
            .replace(',', '.')
            .toDoubleOrNull()

        if (
            t == null ||
            !t.isFinite() ||
            h == null ||
            h !in 0.0..100.0
        ) {

            resultado(false, "Valores inválidos")

            return
        }

        operar(resultado) {

            medicionApi.registrar(
                MedicionRequest(galpon.id, t, h)
            )
        }
    }
}

class GalponesViewModelFactory(
    galponDao: GalponDao,
    medicionGalponDao: MedicionGalponDao
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                GalponesViewModel::class.java
            )
        ) {

            @Suppress("UNCHECKED_CAST")
            return GalponesViewModel() as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}