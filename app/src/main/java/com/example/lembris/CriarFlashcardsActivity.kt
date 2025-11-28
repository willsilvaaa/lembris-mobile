package com.example.lembris

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.example.lembris.api.ConjuntoService
import com.example.lembris.api.FlashcardService
import com.example.lembris.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CriarFlashcardsActivity : AppCompatActivity() {

    private lateinit var editNomeConjunto: EditText
    private lateinit var editPergunta: EditText
    private lateinit var editResposta: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_criar_flashcards)

        val btnVoltar = findViewById<ImageView>(R.id.icon_voltar)
        val btnAdicionar = findViewById<AppCompatButton>(R.id.btn_adicionar_flashcard)
        editNomeConjunto = findViewById(R.id.edit_nome_conjunto)
        editPergunta = findViewById(R.id.edit_pergunta)
        editResposta = findViewById(R.id.edit_resposta)

        btnVoltar.setOnClickListener {
            onBackPressed()
        }

        // LÓGICA PRINCIPAL: CRIA CONJUNTO E FLASHCARD
        btnAdicionar.setOnClickListener {
            criarConjuntoEFlashcard()
        }
    }

    private fun criarConjuntoEFlashcard() {
        val nomeConjunto = editNomeConjunto.text.toString().trim()
        val pergunta = editPergunta.text.toString().trim()
        val resposta = editResposta.text.toString().trim()

        if (nomeConjunto.isEmpty() || pergunta.isEmpty() || resposta.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos para criar o conjunto e o primeiro card.", Toast.LENGTH_LONG).show()
            return
        }

        // 1. Criar o Conjunto (Set)
        val conjuntoService = RetrofitClient.create(ConjuntoService::class.java)
        val conjuntoRequest = ConjuntoRequest(nome = nomeConjunto)

        conjuntoService.criar(conjuntoRequest).enqueue(object : Callback<ConjuntoResponse> {
            override fun onResponse(call: Call<ConjuntoResponse>, response: Response<ConjuntoResponse>) {
                if (response.isSuccessful) {
                    val novoConjunto = response.body()
                    if (novoConjunto != null) {
                        // 2. Se o Conjunto foi criado, cria o Flashcard usando o ID
                        criarFlashcard(novoConjunto.id, pergunta, resposta)
                    }
                } else {
                    // Trata erros como nome duplicado ou problema de validação no Django
                    Toast.makeText(this@CriarFlashcardsActivity, "Erro (${response.code()}): Não foi possível criar o conjunto. Verifique se o nome já existe.", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<ConjuntoResponse>, t: Throwable) {
                Toast.makeText(this@CriarFlashcardsActivity, "Falha de rede ao criar conjunto: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun criarFlashcard(conjuntoId: Int, pergunta: String, resposta: String) {
        val flashcardService = RetrofitClient.create(FlashcardService::class.java)
        val flashcardRequest = FlashcardRequest(
            conjunto = conjuntoId,
            pergunta = pergunta,
            resposta = resposta
        )

        flashcardService.criarFlashcard(flashcardRequest).enqueue(object : Callback<Flashcard> {
            override fun onResponse(call: Call<Flashcard>, response: Response<Flashcard>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@CriarFlashcardsActivity, "Conjunto e Flashcard criados com sucesso!", Toast.LENGTH_LONG).show()
                    // Fecha a tela para voltar para ConjuntoCardsActivity
                    finish()
                } else {
                    Toast.makeText(this@CriarFlashcardsActivity, "Erro ao criar flashcard. ${response.code()}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<Flashcard>, t: Throwable) {
                Toast.makeText(this@CriarFlashcardsActivity, "Falha de rede ao criar flashcard: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}