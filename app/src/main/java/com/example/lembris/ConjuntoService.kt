package com.example.lembris.api

import com.example.lembris.ConjuntoRequest
import com.example.lembris.ConjuntoResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

// NOVO: Classe para o corpo da requisição PATCH de favorito
data class FavoritoRequest(val favorito: Boolean)

interface ConjuntoService {
    @GET("conjuntos/")
    fun listar(): Call<List<ConjuntoResponse>>

    // Método para criar um conjunto (POST /api/conjuntos/)
    @POST("conjuntos/")
    fun criar(@Body request: ConjuntoRequest): Call<ConjuntoResponse>

    // NOVO: Método para deletar um conjunto (DELETE /api/conjuntos/{id}/)
    @DELETE("conjuntos/{id}/")
    fun deletarConjunto(@Path("id") id: Int): Call<Void>

    // NOVO: Método para atualizar o status de favorito (PATCH /api/conjuntos/{id}/)
    @PATCH("conjuntos/{id}/")
    fun atualizarFavorito(
        @Path("id") id: Int,
        @Body request: FavoritoRequest
    ): Call<ConjuntoResponse>
}