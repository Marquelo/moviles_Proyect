package com.example.gestioneventos

import com.example.gestioneventos.data.local.OportunidadDao
import com.example.gestioneventos.data.local.OportunidadEntity
import com.example.gestioneventos.data.remote.OportunidadApi
import com.example.gestioneventos.data.repository.OportunidadRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class OportunidadRepositoryTest {

    private lateinit var dao: OportunidadDao
    private lateinit var api: OportunidadApi
    private lateinit var repo: OportunidadRepository

    @Before
    fun setup() {
        dao = mockk(relaxed = true)
        api = mockk(relaxed = true)
        every { dao.observarTodas() } returns flowOf(emptyList())
        repo = OportunidadRepository(dao, api)
    }

    @Test
    fun `oportunidades expone el flujo de la cache local`() = runTest {
        val lista = listOf(entidad(1), entidad(2))
        every { dao.observarTodas() } returns flowOf(lista)

        val repoConDatos = OportunidadRepository(dao, api)

        assertEquals(lista, repoConDatos.oportunidades.first())
    }

    @Test
    fun `obtenerPorId delega en el DAO`() = runTest {
        val existente = entidad(4)
        coEvery { dao.obtenerPorId(4) } returns existente
        coEvery { dao.obtenerPorId(99) } returns null

        assertEquals(existente, repo.obtenerPorId(4))
        assertNull(repo.obtenerPorId(99))
    }

    @Test
    fun `sincronizar reemplaza la cache local por la lista del servidor`() = runTest {
        val remotas = listOf(entidad(1), entidad(2))
        coEvery { api.listar() } returns remotas

        repo.sincronizar()

        coVerifyOrder {
            api.listar()
            dao.vaciar()
            dao.guardarTodas(remotas)
        }
    }

    @Test
    fun `sincronizar con servidor caido no borra la cache`() = runTest {
        coEvery { api.listar() } throws IOException("sin red")

        val resultado = runCatching { repo.sincronizar() }

        assertTrue(resultado.exceptionOrNull() is IOException)
        coVerify(exactly = 0) { dao.vaciar() }
        coVerify(exactly = 0) { dao.guardarTodas(any()) }
    }

    @Test
    fun `guardar con id 0 crea en el servidor y guarda en cache el id asignado`() = runTest {
        val nueva = entidad(0)
        val creada = nueva.copy(id = 7)
        coEvery { api.crear(nueva) } returns creada

        repo.guardar(nueva)

        coVerify(exactly = 1) { api.crear(nueva) }
        coVerify(exactly = 0) { api.actualizar(any(), any()) }
        coVerify(exactly = 1) { dao.guardar(creada) }
    }

    @Test
    fun `guardar con id existente actualiza en el servidor y en la cache`() = runTest {
        val existente = entidad(5)
        coEvery { api.actualizar(5, existente) } returns existente

        repo.guardar(existente)

        coVerify(exactly = 1) { api.actualizar(5, existente) }
        coVerify(exactly = 0) { api.crear(any()) }
        coVerify(exactly = 1) { dao.guardar(existente) }
    }

    @Test
    fun `guardar con error de red no modifica la cache`() = runTest {
        coEvery { api.crear(any()) } throws IOException("sin red")

        val resultado = runCatching { repo.guardar(entidad(0)) }

        assertTrue(resultado.exceptionOrNull() is IOException)
        coVerify(exactly = 0) { dao.guardar(any()) }
    }

    @Test
    fun `eliminar borra primero en el servidor y luego en la cache`() = runTest {
        val e = entidad(3)

        repo.eliminar(e)

        coVerifyOrder {
            api.eliminar(3)
            dao.eliminar(e)
        }
    }

    @Test
    fun `eliminar con error de red conserva la oportunidad en la cache`() = runTest {
        coEvery { api.eliminar(any()) } throws IOException("sin red")

        val resultado = runCatching { repo.eliminar(entidad(3)) }

        assertTrue(resultado.exceptionOrNull() is IOException)
        coVerify(exactly = 0) { dao.eliminar(any()) }
    }

    private fun entidad(id: Int) = OportunidadEntity(
        id = id,
        nombre = "Evento $id",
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
