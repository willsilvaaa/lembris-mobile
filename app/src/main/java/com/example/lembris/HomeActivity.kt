package com.example.lembris

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class HomeActivity : AppCompatActivity() {

    private lateinit var iconLogout: ImageView
    private lateinit var textSaudacao: TextView
    private lateinit var blocoFoco: CardView
    private lateinit var blocoAnotacoes: CardView
    private lateinit var blocoUltimasAnotacoes: CardView
    private lateinit var blocoFlashcards: CardView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // --- Inicialização dos elementos ---
        iconLogout = findViewById(R.id.icon_logout)
        textSaudacao = findViewById(R.id.text_saudacao)
        blocoFoco = findViewById(R.id.bloco_foco)
        blocoAnotacoes = findViewById(R.id.bloco_anotacoes)
        blocoUltimasAnotacoes = findViewById(R.id.bloco_ultimas_anotacoes)
        blocoFlashcards = findViewById(R.id.bloco_flashcards)

        // --- Saudação personalizada (caso queira puxar o nome do usuário futuramente) ---
        val nomeUsuario = intent.getStringExtra("nomeUsuario") ?: "Usuário"
        textSaudacao.text = "Olá, $nomeUsuario!"

        // --- Botão de Logout ---
        iconLogout.setOnClickListener {
            Toast.makeText(this, "Saindo da conta...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        // --- Bloco: Foco ---
        blocoFoco.setOnClickListener {
            val intent = Intent(this, FocoActivity::class.java)
            startActivity(intent)
        }

        // --- Bloco: Criar Anotações ---
        blocoAnotacoes.setOnClickListener {
            val intent = Intent(this, CriarAnotacaoActivity::class.java)
            startActivity(intent)
        }

        // --- Bloco: Últimas Anotações ---
        blocoUltimasAnotacoes.setOnClickListener {
            val intent = Intent(this, UltimasAnotacoesActivity::class.java)
            startActivity(intent)
        }

        // --- Bloco: Flashcards ---
        blocoFlashcards.setOnClickListener {
            val intent = Intent(this, ConjuntoCardsActivity::class.java)
            startActivity(intent)
        }
    }
}
