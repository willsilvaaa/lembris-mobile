package com.example.lembris.api

import com.example.lembris.Flashcard
import com.example.lembris.FlashcardRequest
import retrofit2.Call
import retrofit2.http.*

/**
 * Interface Retrofit para operações de CRUD e listagem personalizada de Flashcards.
 */
interface FlashcardService {

    // =============================================================
    // 1. LISTAR FLASHCARDS DE UM CONJUNTO (ROTA PADRÃO)
    // =============================================================
    @GET("conjuntos/{conjuntoId}/flashcards/")
    fun listarFlashcardsPorConjunto(@Path("conjuntoId") conjuntoId: Int): Call<List<Flashcard>>

    // =============================================================
    // 2. LISTAR FLASHCARDS PARA ESTUDAR (CUSTOM ACTION do Django)
    // =============================================================
    @GET("conjuntos/{conjuntoId}/cards_para_estudar/")
    fun listarFlashcardsParaEstudar(@Path("conjuntoId") conjuntoId: Int): Call<List<Flashcard>>

    // =============================================================
    // 3. CRIAR FLASHCARD
    // =============================================================
    @POST("flashcards/")
    fun criarFlashcard(@Body request: FlashcardRequest): Call<Flashcard>

    // =============================================================
    // 4. ATUALIZAR FLASHCARD
    // =============================================================
    @PATCH("flashcards/{id}/")
    fun atualizarFlashcard(
        @Path("id") id: Int,
        @Body request: FlashcardRequest
    ): Call<Flashcard>

    // =============================================================
    // 5. DELETAR FLASHCARD
    // =============================================================
    @DELETE("flashcards/{id}/")
    fun deletarFlashcard(@Path("id") id: Int): Call<Void>
}
