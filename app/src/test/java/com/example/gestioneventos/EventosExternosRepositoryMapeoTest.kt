package com.example.gestioneventos

import com.example.gestioneventos.data.remote.EventosExternosApi
import com.example.gestioneventos.data.remote.PostExternoDto
import com.example.gestioneventos.data.repository.EventosExternosRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EventosExternosRepositoryMapeoTest {

    private fun posts(cantidad: Int, titulo: String = "titulo de prueba") =
        (1..cantidad).map { PostExternoDto(id = it, userId = 1, title = titulo, body = "detalle") }

    @Test
    fun `limita el catalogo a 12 eventos`() = runTest {
        val api = mockk<EventosExternosApi>()
        coEvery { api.obtenerEventosPublicos() } returns posts(15)

        val eventos = EventosExternosRepository(api).obtenerCatalogoEventos().getOrThrow()

        assertEquals(12, eventos.size)
    }

    @Test
    fun `genera id fecha comuna y organizacion a partir de la posicion`() = runTest {
        val api = mockk<EventosExternosApi>()
        coEvery { api.obtenerEventosPublicos() } returns posts(10)

        val eventos = EventosExternosRepository(api).obtenerCatalogoEventos().getOrThrow()

        val primero = eventos[0]
        assertEquals("EXT-101", primero.idEvento)
        assertEquals("2026-12-05", primero.fecha)
        assertEquals("Santiago Centro", primero.comunaUbicacion)
        assertEquals("Cámara de Comercio Local", primero.organizacion)

        // Las listas de referencia rotan: comunas cada 7, organizaciones cada 5
        val octavo = eventos[7]
        assertEquals("EXT-108", octavo.idEvento)
        assertEquals("2026-12-12", octavo.fecha)
        assertEquals("Santiago Centro", octavo.comunaUbicacion)
        assertEquals("Asociación Gremial PyME", octavo.organizacion)
    }

    @Test
    fun `el nombre se capitaliza y se recorta a 48 caracteres`() = runTest {
        val api = mockk<EventosExternosApi>()
        coEvery { api.obtenerEventosPublicos() } returns posts(1, titulo = "a".repeat(60))

        val evento = EventosExternosRepository(api).obtenerCatalogoEventos().getOrThrow().first()

        assertEquals(48, evento.nombreEvento.length)
        assertTrue(evento.nombreEvento.startsWith("A"))
    }

    @Test
    fun `una respuesta vacia entrega una lista vacia sin error`() = runTest {
        val api = mockk<EventosExternosApi>()
        coEvery { api.obtenerEventosPublicos() } returns emptyList()

        val resultado = EventosExternosRepository(api).obtenerCatalogoEventos()

        assertTrue(resultado.isSuccess)
        assertTrue(resultado.getOrThrow().isEmpty())
    }
}
