package com.example.gestioneventos.data.repository

import com.example.gestioneventos.data.local.OportunidadDao
import com.example.gestioneventos.data.local.OportunidadEntity
import com.example.gestioneventos.data.remote.OportunidadApi
import kotlinx.coroutines.flow.Flow

class OportunidadRepository(
    private val dao: OportunidadDao,
    private val api: OportunidadApi
) {

    // La UI sigue leyendo de Room (caché); el microservicio es la fuente de verdad
    val oportunidades: Flow<List<OportunidadEntity>> = dao.observarTodas()

    suspend fun obtenerPorId(id: Int): OportunidadEntity? = dao.obtenerPorId(id)

    /** Trae todo desde el microservicio y reemplaza la caché local. */
    suspend fun sincronizar() {
        val remotas = api.listar()
        dao.vaciar()
        dao.guardarTodas(remotas)
    }

    /** id == 0 -> POST (crear); id > 0 -> PUT (editar). Luego actualiza la caché. */
    suspend fun guardar(oportunidad: OportunidadEntity) {
        val guardada = if (oportunidad.id == 0) {
            api.crear(oportunidad)
        } else {
            api.actualizar(oportunidad.id, oportunidad)
        }
        dao.guardar(guardada)
    }

    suspend fun eliminar(oportunidad: OportunidadEntity) {
        api.eliminar(oportunidad.id)
        dao.eliminar(oportunidad)
    }
}