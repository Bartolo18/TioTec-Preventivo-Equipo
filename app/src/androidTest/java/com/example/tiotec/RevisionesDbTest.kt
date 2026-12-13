package com.example.tiotec

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.tiotec.data.Revision
import com.example.tiotec.data.RevisionesDb
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class RevisionesDbTest {
    private val context: Context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private fun revision(nombre: String = "Luffy", fecha: Long = 100) = Revision(
        fecha = fecha, nombre = nombre, dispositivo = "Notebook", sistema = "Windows",
        experiencia = "Básico", foto = "/foto/prueba.jpg", respaldo = "No",
        actualizacion = "Sí", autenticacion = "No sé", recuperacion = "Sí")

    @Test fun insertaActualizaObservaMarcaAccionesYEliminaConRoomReal() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, RevisionesDb::class.java).build()
        try {
            val dao = db.dao()
            val id = dao.insertar(revision())
            val otra = dao.insertar(revision("Nami", 200))
            assertTrue(id > 0)
            assertEquals(listOf(otra, id), dao.observar().first().map { it.id })
            val guardada = requireNotNull(dao.buscar(id))
            assertEquals(listOf("No", "Sí", "No sé", "Sí"), guardada.respuestas)
            dao.actualizar(guardada.copy(nombre = "Zoro", diasRevision = 7))
            assertEquals("Zoro", dao.buscar(id)?.nombre)
            assertEquals(7, dao.buscar(id)?.diasRevision)
            dao.marcarAccion(id, 1, true)
            dao.marcarAccion(id, 4, true)
            assertEquals(5, dao.buscar(id)?.accionesHechas)
            dao.marcarAccion(id, 1, false)
            assertEquals(4, dao.buscar(id)?.accionesHechas)
            dao.eliminar(requireNotNull(dao.buscar(id)))
            assertNull(dao.buscar(id))
            assertEquals(listOf(otra), dao.observar().first().map { it.id })
        } finally { db.close() }
    }

    @Test fun conservaDatosAlCerrarYReabrirLaBase() = runBlocking {
        val nombre = "tiotec-prueba-${UUID.randomUUID()}.db"
        var db: RevisionesDb? = null
        try {
            val primera = Room.databaseBuilder(context, RevisionesDb::class.java, nombre).build()
            db = primera
            val id = primera.dao().insertar(revision())
            primera.close()
            val segunda = Room.databaseBuilder(context, RevisionesDb::class.java, nombre).build()
            db = segunda
            assertEquals("Luffy", segunda.dao().buscar(id)?.nombre)
        } finally {
            db?.close()
            context.deleteDatabase(nombre)
        }
    }
}
