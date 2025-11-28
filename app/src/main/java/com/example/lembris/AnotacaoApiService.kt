package com.example.lembris.api

import com.example.lembris.models.Anotacao
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AnotacaoApiService {

    // Lista todas as anotações
    @GET("anotacoes/")
    suspend fun getAnotacoes(): List<Anotacao>

    // Cria uma nova anotação
    @POST("anotacoes/")
    suspend fun criarAnotacao(@Body anotacao: Anotacao): Anotacao

    // Atualiza uma anotação existente
    @PUT("anotacoes/{id}/")
    suspend fun atualizarAnotacao(@Path("id") id: Int, @Body anotacao: Anotacao): Anotacao

    // ** CORREÇÃO: Método DELETE Adicionado (linha faltante) **
    @DELETE("anotacoes/{id}/")
    suspend fun deletarAnotacao(@Path("id") id: Int): Response<Unit>

    // Busca por ID
    @GET("anotacoes/{id}/")
    suspend fun getAnotacoesPorId(@Path("id") id: Int): Anotacao
}