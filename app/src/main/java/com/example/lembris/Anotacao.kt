package com.example.lembris.models

import com.google.gson.annotations.SerializedName

data class Anotacao(
    @SerializedName("id")
    val id: Int? = null, // Pode ser nulo ao criar

    @SerializedName("titulo")
    val titulo: String,

    @SerializedName("conteudo")
    val conteudo: String,

    // A data pode ser opcional ou formatada pela API
    @SerializedName("data_criacao")
    val dataCriacao: String? = null
)