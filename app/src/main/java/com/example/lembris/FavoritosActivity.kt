package com.example.lembris

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class FavoritosActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favoritos)




        val btnCriar = findViewById<Button>(R.id.btn_criar_flashcards)
        btnCriar.setOnClickListener {
            Toast.makeText(this, "Criar Flashcards a partir da tela de Favoritos!", Toast.LENGTH_SHORT).show()
        }

        val nomesFavoritos = listOf(
            "Regras de Três",          // 1
            "Terminologia Técnica",    // 2
            "Fórmulas de Física",      // 3
            "Verbos Irregulares"       // 4
        )

        val idsTextViews = listOf(
            R.id.text_resumo_1,
            R.id.text_resumo_2,
            R.id.text_resumo_3,
            R.id.text_resumo_4
        )

        for (i in idsTextViews.indices) {
            if (i < nomesFavoritos.size) {
                val textoView = findViewById<TextView>(idsTextViews[i])
                // Adiciona um emoji de estrela para diferenciar que são favoritos
                textoView.text = "⭐ Resumo - ${nomesFavoritos[i]}"
            }
        }
    }
}