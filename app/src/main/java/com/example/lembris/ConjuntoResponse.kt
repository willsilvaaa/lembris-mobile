package com.example.lembris

import com.google.gson.annotations.SerializedName

// =======================
// Conjuntos
// =======================

/**
 * Requisição para criar um novo Conjunto de Flashcards (Enviado para a API).
 */
data class ConjuntoRequest(
    val nome: String
)

/**
 * Resposta de um Conjunto (Recebido da API).
 * Contém o estado de 'favorito' que é crucial para a Activity.
 */
data class ConjuntoResponse(
    val id: Int,
    val nome: String,

    // Número de cards no conjunto (usado no adapter para exibir as informações)
    @SerializedName("num_cards")
    val num_cards: Int = 0,

    // O status de favorito deve ser 'var' para permitir a atualização local na Activity
    @SerializedName("favorito")
    var favorito: Boolean
)


// =======================
// Flashcards
// =======================

/**
 * Requisição para criar ou atualizar um Flashcard.
 */
data class FlashcardRequest(
    // ID do conjunto ao qual o flashcard pertence
    val conjunto: Int,
    val pergunta: String,
    val resposta: String
)

/**
 * Resposta de um Flashcard (completo, usado para exibição/listagem).
 */
data class Flashcard(
    val id: Int,
    val pergunta: String,
    val resposta: String,

    // ID do conjunto ao qual pertence
    @SerializedName("conjunto_id")
    val conjuntoId: Int,

    // O estado 'favorito' do Flashcard
    val isFavorito: Boolean = false
)