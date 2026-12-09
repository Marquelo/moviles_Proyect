package com.example.gestioneventos.data.remote

import com.example.gestioneventos.data.local.OportunidadEntity
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface OportunidadApi {

    @GET("api/oportunidades")
    suspend fun listar(): List<OportunidadEntity>

    @POST("api/oportunidades")
    suspend fun crear(@Body oportunidad: OportunidadEntity): OportunidadEntity

    @PUT("api/oportunidades/{id}")
    suspend fun actualizar(
        @Path("id") id: Int,
        @Body oportunidad: OportunidadEntity
    ): OportunidadEntity

    @DELETE("api/oportunidades/{id}")
    suspend fun eliminar(@Path("id") id: Int)
}