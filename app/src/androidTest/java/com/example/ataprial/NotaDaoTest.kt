package com.example.ataprial

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ataprial.data.local.NotaDao
import com.example.ataprial.data.local.NotaLocal
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class NotaDaoTest {
    @Test fun guardaActualizaRecuperaYElimina() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val id = UUID.randomUUID().toString()
        val otro = UUID.randomUUID().toString()
        val dao = NotaDao(context)
        try {
            assertNull(dao.obtener(id))
            dao.guardar(NotaLocal(id, "Primera"))
            dao.close()
            assertEquals("Primera", dao.obtener(id)?.texto)
            dao.guardar(NotaLocal(id, "Actualizada"))
            assertEquals("Actualizada", dao.obtener(id)?.texto)
            assertNull(dao.obtener(otro))
            dao.eliminar(id)
            assertNull(dao.obtener(id))
        } finally { dao.eliminar(id); dao.close() }
    }
}
