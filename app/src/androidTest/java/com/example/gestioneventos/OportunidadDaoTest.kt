package com.example.gestioneventos

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gestioneventos.data.local.AppDatabase
import com.example.gestioneventos.data.local.OportunidadDao
import com.example.gestioneventos.data.local.OportunidadEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Prueba instrumentada: usa Room de verdad (en memoria) dentro del emulador.
 * No necesita el backend ni conexión a internet.
 */
@RunWith(AndroidJUnit4::class)
class OportunidadDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: OportunidadDao

    @Before
    fun crearBaseEnMemoria() {
        val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.oportunidadDao()
    }

    @After
    fun cerrarBase() {
        db.close()
    }

    @Test
    fun guardarAsignaIdYPermiteObtenerPorId() = runBlocking {
        val id = dao.guardar(entidad(nombre = "Feria Pyme")).toInt()

        val leida = dao.obtenerPorId(id)

        assertNotNull(leida)
        assertEquals("Feria Pyme", leida!!.nombre)
        assertEquals("Santiago", leida.comuna)
    }

    @Test
    fun observarTodasDevuelveLasMasNuevasPrimero() = runBlocking {
        dao.guardar(entidad(nombre = "Primera"))
        dao.guardar(entidad(nombre = "Segunda"))

        val lista = dao.observarTodas().first()

        assertEquals(2, lista.size)
        assertEquals("Segunda", lista[0].nombre)
        assertEquals("Primera", lista[1].nombre)
    }

    @Test
    fun guardarConIdExistenteActualizaEnVezDeDuplicar() = runBlocking {
        val id = dao.guardar(entidad(nombre = "Original")).toInt()
        val original = dao.obtenerPorId(id)!!

        dao.guardar(original.copy(nombre = "Editada", estado = "Contacto realizado"))

        val lista = dao.observarTodas().first()
        assertEquals(1, lista.size)
        assertEquals("Editada", lista[0].nombre)
        assertEquals("Contacto realizado", lista[0].estado)
    }

    @Test
    fun eliminarQuitaSoloLaOportunidadIndicada() = runBlocking {
        val id1 = dao.guardar(entidad(nombre = "A")).toInt()
        dao.guardar(entidad(nombre = "B"))

        dao.eliminar(dao.obtenerPorId(id1)!!)

        val lista = dao.observarTodas().first()
        assertEquals(1, lista.size)
        assertEquals("B", lista[0].nombre)
        assertNull(dao.obtenerPorId(id1))
    }

    @Test
    fun guardarTodasYVaciarReemplazanLaCache() = runBlocking {
        dao.guardar(entidad(nombre = "Vieja"))

        dao.vaciar()
        assertTrue(dao.observarTodas().first().isEmpty())

        dao.guardarTodas(
            listOf(
                entidad(id = 10, nombre = "Del servidor 1"),
                entidad(id = 11, nombre = "Del servidor 2")
            )
        )

        val lista = dao.observarTodas().first()
        assertEquals(listOf(11, 10), lista.map { it.id })
    }

    private fun entidad(id: Int = 0, nombre: String = "Evento") = OportunidadEntity(
        id = id,
        nombre = nombre,
        tipo = "Feria empresarial",
        descripcion = "Desc",
        fuente = "Web",
        prioridad = "Alta",
        potencial = "Alto",
        estado = "Evento identificado",
        observaciones = "",
        fechaEvento = "2026-12-01",
        comuna = "Santiago",
        organizacion = "Org Test"
    )
}
