package com.example.ataprial.data.repository

import com.example.ataprial.data.local.NotaDao
import com.example.ataprial.data.local.NotaLocal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NotaRepository(private val dao: NotaDao) {
    suspend fun obtener(id: String) = withContext(Dispatchers.IO) { dao.obtener(id)?.texto.orEmpty() }
    suspend fun guardar(id: String, texto: String) = withContext(Dispatchers.IO) { dao.guardar(NotaLocal(id, texto)) }
    suspend fun eliminar(id: String) = withContext(Dispatchers.IO) { dao.eliminar(id) }
}
