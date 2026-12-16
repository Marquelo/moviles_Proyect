package com.example.gestioneventos

import com.example.gestioneventos.data.local.OportunidadEntity
import com.example.gestioneventos.data.remote.EventoExterno
import com.example.gestioneventos.data.repository.EventosExternosRepository
import com.example.gestioneventos.data.repository.OportunidadRepository
import com.example.gestioneventos.ui.oportunidad.OportunidadOpciones
import com.example.gestioneventos.ui.oportunidad.OportunidadViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class OportunidadViewModelExtraTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: OportunidadRepository
    private lateinit var externosRepository: EventosExternosRepository
    private lateinit var flujoOportunidades: MutableStateFlow<List<OportunidadEntity>>
    private lateinit var viewModel: OportunidadViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        flujoOportunidades = MutableStateFlow(emptyList())
        repository = mockk(relaxed = true)
        externosRepository = mockk()
        every { repository.oportunidades } returns flujoOportunidades
        viewModel = OportunidadViewModel(repository, externosRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ---------- Sincronización ----------

    @Test
    fun `al crearse sincroniza una vez con el servidor`() = runTest {
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.sincronizar() }
    }

    @Test
    fun `sincronizar con el servidor caido no propaga la excepcion`() = runTest {
        coEvery { repository.sincronizar() } throws IOException("sin red")

        viewModel.sincronizar()
        advanceUntilIdle()

        // Llegar aquí sin excepción prueba que el error se captura y la UI sigue operativa
        assertFalse(viewModel.uiState.value.guardando)
    }

    // ---------- Carga del formulario ----------

    @Test
    fun `cargar con id 0 limpia el formulario`() = runTest {
        viewModel.onNombreChange("Borrador")

        viewModel.cargar(0)

        assertEquals("", viewModel.uiState.value.nombre)
        assertEquals(0, viewModel.uiState.value.id)
    }

    @Test
    fun `cargar con id -1 conserva los datos precargados desde la API`() = runTest {
        viewModel.prepararImportacionDesdeApi(
            EventoExterno("EXT-101", "Expo Innovación", "2026-12-05", "Providencia", "Corfo")
        )

        viewModel.cargar(-1)

        assertEquals("Expo Innovación", viewModel.uiState.value.nombre)
    }

    @Test
    fun `cargar con un id existente rellena el formulario para editar`() = runTest {
        coEvery { repository.obtenerPorId(5) } returns entidad(5, nombre = "Expo Salud")

        viewModel.cargar(5)
        advanceUntilIdle()

        assertEquals(5, viewModel.uiState.value.id)
        assertEquals("Expo Salud", viewModel.uiState.value.nombre)
        assertEquals("Santiago", viewModel.uiState.value.comuna)
    }

    @Test
    fun `cargar con un id inexistente deja el formulario vacio`() = runTest {
        coEvery { repository.obtenerPorId(77) } returns null

        viewModel.cargar(77)
        advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.id)
        assertEquals("", viewModel.uiState.value.nombre)
    }

    // ---------- Guardar ----------

    @Test
    fun `guardar una edicion registra Actualizada en el historial`() = runTest {
        coEvery { repository.obtenerPorId(5) } returns entidad(5)
        viewModel.cargar(5)
        advanceUntilIdle()

        viewModel.guardar()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.guardar(match { it.id == 5 && it.historialCambios.contains("Actualizada") })
        }
        assertTrue(viewModel.uiState.value.guardadoExitosamente)
    }

    @Test
    fun `guardar con error de red informa el fallo y no marca exito`() = runTest {
        coEvery { repository.guardar(any()) } throws IOException("sin red")
        llenarFormularioValido()

        viewModel.guardar()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.guardadoExitosamente)
        assertFalse(state.guardando)
        assertTrue(state.mensajeRecurso!!.contains("No se pudo guardar"))
    }

    @Test
    fun `guardadoConsumido reinicia la bandera de guardado exitoso`() = runTest {
        llenarFormularioValido()
        viewModel.guardar()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.guardadoExitosamente)

        viewModel.guardadoConsumido()

        assertFalse(viewModel.uiState.value.guardadoExitosamente)
    }

    // ---------- Validaciones ----------

    @Test
    fun `opciones fuera de las listas generan error de opcion invalida`() = runTest {
        llenarFormularioValido()
        viewModel.onTipoChange("Inventado")
        viewModel.onPrioridadChange("Urgente")
        viewModel.onPotencialChange("Enorme")
        viewModel.onEstadoChange("Otro estado")

        viewModel.guardar()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        val esperado = "Seleccione una opción válida"
        assertEquals(esperado, state.tipoError)
        assertEquals(esperado, state.prioridadError)
        assertEquals(esperado, state.potencialError)
        assertEquals(esperado, state.estadoError)
        coVerify(exactly = 0) { repository.guardar(any()) }
    }

    @Test
    fun `editar un campo limpia solo el error de ese campo`() = runTest {
        viewModel.guardar()
        assertNotNull(viewModel.uiState.value.nombreError)
        assertNotNull(viewModel.uiState.value.tipoError)

        viewModel.onNombreChange("Feria")

        assertNull(viewModel.uiState.value.nombreError)
        assertNotNull(viewModel.uiState.value.tipoError)
    }

    @Test
    fun `los campos opcionales se actualizan en el estado del formulario`() {
        viewModel.onObservacionesChange("obs")
        viewModel.onContactoNombreChange("Ana Pérez")
        viewModel.onContactoMedioChange("Correo")
        viewModel.onPublicoEsperadoChange("200 personas")
        viewModel.onResponsableChange("María Ventas")
        viewModel.onProximaAccionChange("Llamar el lunes")
        viewModel.onCondicionesActivacionChange("Stand 3x3")
        viewModel.onResultadoActivacionChange("Exitoso")

        val state = viewModel.uiState.value
        assertEquals("obs", state.observaciones)
        assertEquals("Ana Pérez", state.contactoNombre)
        assertEquals("Correo", state.contactoMedio)
        assertEquals("200 personas", state.publicoEsperado)
        assertEquals("María Ventas", state.responsable)
        assertEquals("Llamar el lunes", state.proximaAccion)
        assertEquals("Stand 3x3", state.condicionesActivacion)
        assertEquals("Exitoso", state.resultadoActivacion)
    }

    // ---------- Recursos nativos ----------

    @Test
    fun `los recursos nativos actualizan foto ubicacion y mensajes`() {
        viewModel.onFotoCapturada("/storage/foto.jpg")
        assertEquals("/storage/foto.jpg", viewModel.uiState.value.fotoPath)
        viewModel.onQuitarFoto()
        assertNull(viewModel.uiState.value.fotoPath)

        viewModel.onUbicacionObteniendose()
        assertTrue(viewModel.uiState.value.obteniendoUbicacion)

        viewModel.onUbicacionObtenida(-33.45, -70.66)
        assertEquals(-33.45, viewModel.uiState.value.latitud!!, 0.0001)
        assertEquals(-70.66, viewModel.uiState.value.longitud!!, 0.0001)
        assertFalse(viewModel.uiState.value.obteniendoUbicacion)

        viewModel.onUbicacionError("Sin permiso")
        assertEquals("Sin permiso", viewModel.uiState.value.mensajeRecurso)
        assertFalse(viewModel.uiState.value.obteniendoUbicacion)

        viewModel.onQuitarUbicacion()
        assertNull(viewModel.uiState.value.latitud)
        assertNull(viewModel.uiState.value.longitud)

        viewModel.onMensajeRecurso("hola")
        assertEquals("hola", viewModel.uiState.value.mensajeRecurso)
        viewModel.onMensajeRecurso(null)
        assertNull(viewModel.uiState.value.mensajeRecurso)
    }

    // ---------- Acciones rápidas ----------

    @Test
    fun `eliminar delega en el repositorio`() = runTest {
        val e = entidad(1)

        viewModel.eliminar(e)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.eliminar(e) }
    }

    @Test
    fun `reasignar y cambiar prioridad agregan una linea al historial`() = runTest {
        val e = entidad(3).copy(historialCambios = "• Creada")

        viewModel.reasignarResponsable(e, "Carlos Terreno")
        viewModel.cambiarPrioridad(e, "Baja")
        advanceUntilIdle()

        coVerify {
            repository.guardar(match {
                it.responsable == "Carlos Terreno" &&
                        it.historialCambios.contains("Reasignada a 'Carlos Terreno'")
            })
        }
        coVerify {
            repository.guardar(match {
                it.prioridad == "Baja" &&
                        it.historialCambios.contains("Prioridad ajustada a 'Baja'")
            })
        }
    }

    @Test
    fun `las acciones rapidas con error de red no propagan la excepcion`() = runTest {
        coEvery { repository.eliminar(any()) } throws IOException("sin red")
        coEvery { repository.guardar(any()) } throws IOException("sin red")
        val e = entidad(1)

        viewModel.eliminar(e)
        viewModel.cambiarEstado(e, OportunidadOpciones.ESTADO_DESCARTADA)
        viewModel.reasignarResponsable(e, "Ana Activaciones")
        viewModel.cambiarPrioridad(e, "Baja")
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.eliminar(e) }
        coVerify(exactly = 3) { repository.guardar(any()) }
    }

    // ---------- Búsqueda, filtros y resumen ----------

    @Test
    fun `cada filtro de estado devuelve solo las oportunidades correspondientes`() = runTest {
        val job = backgroundScope.launch { viewModel.oportunidadesFiltradas.collect {} }
        flujoOportunidades.value = listOf(
            entidad(1, estado = "Evento identificado"),
            entidad(2, estado = "Contacto pendiente"),
            entidad(3, estado = "Propuesta enviada"),
            entidad(4, estado = OportunidadOpciones.ESTADO_CONFIRMADA),
            entidad(5, estado = OportunidadOpciones.ESTADO_CERRADA),
            entidad(6, estado = OportunidadOpciones.ESTADO_DESCARTADA)
        )
        advanceUntilIdle()

        fun idsCon(filtro: String): List<Int> {
            viewModel.onFiltroEstadoChange(filtro)
            advanceUntilIdle()
            return viewModel.oportunidadesFiltradas.value.map { it.id }
        }

        assertEquals(6, idsCon("TODAS").size)
        assertEquals(listOf(1, 2), idsCon("SIN_CONTACTO"))
        assertEquals(listOf(3), idsCon("EN_SEGUIMIENTO"))
        assertEquals(listOf(4, 5), idsCon("CONFIRMADAS"))
        assertEquals(listOf(6), idsCon("DESCARTADAS"))
        assertEquals("DESCARTADAS", viewModel.filtroEstado.value)
        job.cancel()
    }

    @Test
    fun `la busqueda ignora mayusculas y no devuelve nada si no hay coincidencias`() = runTest {
        val job = backgroundScope.launch { viewModel.oportunidadesFiltradas.collect {} }
        flujoOportunidades.value = listOf(entidad(1), entidad(2))
        advanceUntilIdle()

        viewModel.onBusquedaChange("org test")
        advanceUntilIdle()
        assertEquals(2, viewModel.oportunidadesFiltradas.value.size)
        assertEquals("org test", viewModel.textoBusqueda.value)

        viewModel.onBusquedaChange("zzz")
        advanceUntilIdle()
        assertTrue(viewModel.oportunidadesFiltradas.value.isEmpty())
        job.cancel()
    }

    @Test
    fun `el resumen cuenta cerradas y oportunidades en proceso`() = runTest {
        val job = backgroundScope.launch { viewModel.resumen.collect {} }
        flujoOportunidades.value = listOf(
            entidad(1, estado = OportunidadOpciones.ESTADO_CERRADA),
            entidad(2, estado = OportunidadOpciones.ESTADO_CONFIRMADA),
            entidad(3, estado = OportunidadOpciones.ESTADO_DESCARTADA),
            entidad(4, estado = "Contacto realizado")
        )
        advanceUntilIdle()

        val res = viewModel.resumen.value
        assertEquals(4, res.total)
        assertEquals(1, res.cerradas)
        assertEquals(1, res.enProceso)
        job.cancel()
    }

    // ---------- API externa ----------

    @Test
    fun `cargarCatalogoExterno con error informa el fallo`() = runTest {
        coEvery { externosRepository.obtenerCatalogoEventos() } returns
                Result.failure(IOException("Sin conexión"))

        viewModel.cargarCatalogoExterno()
        assertTrue(viewModel.catalogoExterno.value.cargando)
        advanceUntilIdle()

        val catalogo = viewModel.catalogoExterno.value
        assertFalse(catalogo.cargando)
        assertTrue(catalogo.error!!.contains("No se pudo consultar el catálogo externo"))
        assertTrue(catalogo.eventos.isEmpty())
    }

    @Test
    fun `cargarCatalogoExterno sin mensaje de error usa un texto por defecto`() = runTest {
        coEvery { externosRepository.obtenerCatalogoEventos() } returns
                Result.failure(IOException())

        viewModel.cargarCatalogoExterno()
        advanceUntilIdle()

        assertTrue(viewModel.catalogoExterno.value.error!!.contains("Error de red"))
    }

    // ---------- Factory ----------

    @Test
    fun `la Factory crea un OportunidadViewModel`() {
        val factory = OportunidadViewModel.Factory(repository, externosRepository)

        val creado = factory.create(OportunidadViewModel::class.java)

        assertNotNull(creado)
    }

    // ---------- Utilidades ----------

    private fun llenarFormularioValido() {
        viewModel.onNombreChange("Feria PyME Santiago")
        viewModel.onTipoChange("Feria empresarial")
        viewModel.onFechaEventoChange("2026-12-10")
        viewModel.onComunaChange("Santiago Centro")
        viewModel.onOrganizacionChange("Cámara PyME")
        viewModel.onDescripcionChange("Stand corporativo")
        viewModel.onFuenteChange("Portal Municipal")
        viewModel.onPrioridadChange("Alta")
        viewModel.onPotencialChange("Alto")
        viewModel.onEstadoChange("Evento identificado")
    }

    private fun entidad(
        id: Int,
        estado: String = "Evento identificado",
        nombre: String = "Evento $id"
    ) = OportunidadEntity(
        id = id,
        nombre = nombre,
        tipo = "Feria empresarial",
        descripcion = "Desc",
        fuente = "Web",
        prioridad = "Alta",
        potencial = "Alto",
        estado = estado,
        observaciones = "",
        fechaEvento = "2026-12-01",
        comuna = "Santiago",
        organizacion = "Org Test"
    )
}
