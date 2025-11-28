package com.example.lembris

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.example.lembris.api.FlashcardService
import com.example.lembris.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditarFlashcardActivity : AppCompatActivity() {

    private lateinit var editPergunta: EditText
    private lateinit var editResposta: EditText
    private lateinit var btnSalvar: AppCompatButton
    private lateinit var iconVoltar: ImageView

    private var flashcardId: Int = -1
    private var conjuntoId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_flashcard)

        // 1. Receber dados do Intent
        flashcardId = intent.getIntExtra("FLASHCARD_ID", -1)
        conjuntoId = intent.getIntExtra("CONJUNTO_ID", -1)
        val pergunta = intent.getStringExtra("PERGUNTA")
        val resposta = intent.getStringExtra("RESPOSTA")

        if (flashcardId == -1 || conjuntoId == -1) {
            Toast.makeText(this, "Erro: Dados do card incompletos para edição.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // 2. Inicializar Views
        editPergunta = findViewById(R.id.edit_pergunta)
        editResposta = findViewById(R.id.edit_resposta)
        btnSalvar = findViewById(R.id.btn_salvar_edicao)
        iconVoltar = findViewById(R.id.icon_voltar_edicao)

        // 3. Preencher campos com dados atuais
        editPergunta.setText(pergunta)
        editResposta.setText(resposta)

        // 4. Configurar Listeners
        iconVoltar.setOnClickListener { finish() }
        btnSalvar.setOnClickListener { salvarEdicao() }
    }

    private fun salvarEdicao() {
        val novaPergunta = editPergunta.text.toString().trim()
        val novaResposta = editResposta.text.toString().trim()

        if (novaPergunta.isEmpty() || novaResposta.isEmpty()) {
            Toast.makeText(this, "Pergunta e Resposta não podem estar vazias.", Toast.LENGTH_SHORT).show()
            return
        }

        val request = FlashcardRequest(
            conjunto = conjuntoId,
            pergunta = novaPergunta,
            resposta = novaResposta
        )

        val service = RetrofitClient.create(FlashcardService::class.java)
        service.atualizarFlashcard(flashcardId, request).enqueue(object : Callback<Flashcard> {
            override fun onResponse(call: Call<Flashcard>, response: Response<Flashcard>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@EditarFlashcardActivity, "Card atualizado com sucesso!", Toast.LENGTH_SHORT).show()
                    // Indica que a Activity principal deve recarregar os dados
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(this@EditarFlashcardActivity, "Falha ao salvar. Código: ${response.code()}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<Flashcard>, t: Throwable) {
                Toast.makeText(this@EditarFlashcardActivity, "Erro de rede ao salvar: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}