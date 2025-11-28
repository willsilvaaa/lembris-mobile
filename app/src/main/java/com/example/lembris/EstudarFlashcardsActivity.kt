package com.example.lembris

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.lembris.api.FlashcardService
import com.example.lembris.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// Código para identificação do resultado de Edição
const val EDIT_REQUEST_CODE = 1

class EstudarFlashcardsActivity : AppCompatActivity() {

    private lateinit var textFrenteVerso: TextView
    private lateinit var textTitulo: TextView
    private lateinit var textContadorCards: TextView

    private var isFrente = true

    private var flashcards: List<Flashcard> = emptyList()
    private var currentIndex: Int = 0

    private var conjuntoId: Int = -1
    private var conjuntoNome: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_estudar_flashcards)

        // 1. Receber dados do Intent
        conjuntoId = intent.getIntExtra("CONJUNTO_ID", -1)
        conjuntoNome = intent.getStringExtra("CONJUNTO_NOME")

        // 2. Inicializar Views
        textFrenteVerso = findViewById(R.id.text_frente_verso)
        textTitulo = findViewById(R.id.text_titulo)
        textContadorCards = findViewById(R.id.text_contador_cards)
        val iconVirarCard = findViewById<ImageView>(R.id.icon_virar_card)
        val btnVoltar = findViewById<ImageView>(R.id.icon_voltar)

        // 3. Configurar Título e Voltar
        textTitulo.text = conjuntoNome ?: "Estudar Flashcards"
        btnVoltar.setOnClickListener { finish() }

        // 4. Iniciar Carregamento dos Cards
        textFrenteVerso.text = "Carregando Flashcards..."
        textContadorCards.text = "Buscando dados..."

        if (conjuntoId != -1) {
            carregarFlashcardsDoConjunto(conjuntoId)
        } else {
            Toast.makeText(this, "Erro: ID do conjunto não fornecido.", Toast.LENGTH_LONG).show()
            finish()
        }

        // 5. Configurar Listeners
        iconVirarCard.setOnClickListener { virarCard() }
        findViewById<Button>(R.id.btn_ruim).setOnClickListener { avaliarCard("Ruim") }
        findViewById<Button>(R.id.btn_ok).setOnClickListener { avaliarCard("Ok") }
        findViewById<Button>(R.id.btn_perfeito).setOnClickListener { avaliarCard("Perfeito") }
        configurarBotoesAcaoInferior()
    }

    // Sobrescreve para recarregar a lista quando retornar da edição
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == EDIT_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            // Se o card foi editado, recarregar a lista para refletir as mudanças
            Toast.makeText(this, "Recarregando cards...", Toast.LENGTH_SHORT).show()
            carregarFlashcardsDoConjunto(conjuntoId)
        }
    }


    private fun carregarFlashcardsDoConjunto(conjuntoId: Int) {
        val service = RetrofitClient.create(FlashcardService::class.java)

        // Reinicia o índice, pois a lista será recarregada
        currentIndex = 0

        service.listarFlashcardsPorConjunto(conjuntoId).enqueue(object : Callback<List<Flashcard>> {
            override fun onResponse(
                call: Call<List<Flashcard>>,
                response: Response<List<Flashcard>>
            ) {
                if (response.isSuccessful) {
                    val lista = response.body() ?: emptyList()
                    flashcards = lista

                    if (flashcards.isNotEmpty()) {
                        exibirCardAtual()
                    } else {
                        // Trata caso de conjunto VAZIO
                        textFrenteVerso.text = "Nenhum card neste conjunto. Crie um!"
                        textContadorCards.text = "0 flashcards disponíveis"
                    }
                } else {
                    // Trata erro de API
                    textFrenteVerso.text = "Falha ao carregar cards. Código: ${response.code()}"
                    textContadorCards.text = "Erro na conexão"
                    Toast.makeText(this@EstudarFlashcardsActivity,
                        "Erro (${response.code()}) ao carregar cards.", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<List<Flashcard>>, t: Throwable) {
                // Trata erro de rede/conexão
                textFrenteVerso.text = "Falha de rede. Verifique sua conexão."
                textContadorCards.text = "Erro de rede"
                Toast.makeText(this@EstudarFlashcardsActivity,
                    "Falha de rede ao carregar cards: ${t.message}",
                    Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun exibirCardAtual() {
        if (flashcards.isNotEmpty()) {
            val card = flashcards[currentIndex]
            // Sempre mostra a PERGUNTA (FRENTE)
            textFrenteVerso.text = card.pergunta
            textContadorCards.text = "${currentIndex + 1} de ${flashcards.size} flashcards disponíveis"
            isFrente = true
        } else {
            textFrenteVerso.text = "Conjunto Vazio"
            textContadorCards.text = "0 flashcards disponíveis"
        }
    }

    private fun virarCard() {
        if (flashcards.isEmpty()) {
            Toast.makeText(this, "Nenhum card para virar.", Toast.LENGTH_SHORT).show()
            return
        }

        val card = flashcards[currentIndex]

        if (isFrente) {
            textFrenteVerso.text = card.resposta // Muda para o VERSO (Resposta)
            // Não é necessário Toast, mas mantive para feedback rápido
        } else {
            textFrenteVerso.text = card.pergunta // Volta para a FRENTE (Pergunta)
        }
        isFrente = !isFrente // Inverte o estado
    }

    private fun avaliarCard(avaliacao: String) {
        if (flashcards.isEmpty()) return

        Toast.makeText(this, "Avaliação: $avaliacao. Próximo card!", Toast.LENGTH_SHORT).show()

        // Avança para o próximo card (ou termina o estudo)
        currentIndex++
        if (currentIndex < flashcards.size) {
            exibirCardAtual()
        } else {
            Toast.makeText(this, "Estudo do conjunto concluído!", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun configurarBotoesAcaoInferior() {
        val btnCriarLayout = findViewById<android.view.View>(R.id.btn_criar)
        val btnEditarLayout = findViewById<android.view.View>(R.id.btn_editar)
        val btnEliminarLayout = findViewById<android.view.View>(R.id.btn_eliminar)

        // 1. Ação CRIAR
        btnCriarLayout.setOnClickListener {
            mostrarDialogoCriarCard()
        }

        // 2. Ação EDITAR
        btnEditarLayout.setOnClickListener {
            if (flashcards.isEmpty()) {
                Toast.makeText(this, "Crie um card primeiro para poder editar.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            abrirEdicaoCard(flashcards[currentIndex])
        }

        // 3. Ação ELIMINAR
        btnEliminarLayout.setOnClickListener {
            if (flashcards.isEmpty()) {
                Toast.makeText(this, "Não há cards para eliminar.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            mostrarDialogoConfirmacaoExclusao(flashcards[currentIndex])
        }
    }

    // =================================================================
    // LÓGICA DE CRUD (Criar, Editar, Deletar)
    // =================================================================

    /**
     * Exibe um diálogo simples para que o usuário insira a Pergunta e a Resposta de um novo card.
     */
    private fun mostrarDialogoCriarCard() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_criar_flashcard, null)
        val editPergunta = dialogView.findViewById<EditText>(R.id.dialog_edit_pergunta)
        val editResposta = dialogView.findViewById<EditText>(R.id.dialog_edit_resposta)

        AlertDialog.Builder(this)
            .setTitle("Novo Flashcard em: ${conjuntoNome ?: "Conjunto Atual"}")
            .setView(dialogView)
            .setPositiveButton("Criar") { dialog, _ ->
                val pergunta = editPergunta.text.toString().trim()
                val resposta = editResposta.text.toString().trim()

                if (pergunta.isNotEmpty() && resposta.isNotEmpty()) {
                    criarCardAPI(pergunta, resposta)
                } else {
                    Toast.makeText(this, "Preencha Pergunta e Resposta.", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.cancel()
            }
            .show()
    }

    /**
     * Envia o novo card para a API.
     */
    private fun criarCardAPI(pergunta: String, resposta: String) {
        val request = FlashcardRequest(
            conjunto = conjuntoId,
            pergunta = pergunta,
            resposta = resposta
        )
        val service = RetrofitClient.create(FlashcardService::class.java)

        service.criarFlashcard(request).enqueue(object : Callback<Flashcard> {
            override fun onResponse(call: Call<Flashcard>, response: Response<Flashcard>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@EstudarFlashcardsActivity, "Card criado com sucesso!", Toast.LENGTH_SHORT).show()
                    // Recarrega a lista para incluir o novo card (o novo card aparecerá no final)
                    carregarFlashcardsDoConjunto(conjuntoId)
                } else {
                    Toast.makeText(this@EstudarFlashcardsActivity, "Falha ao criar card: ${response.code()}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<Flashcard>, t: Throwable) {
                Toast.makeText(this@EstudarFlashcardsActivity, "Erro de rede ao criar card.", Toast.LENGTH_LONG).show()
            }
        })
    }

    /**
     * Abre a Activity de Edição, passando os dados do card atual.
     */
    private fun abrirEdicaoCard(card: Flashcard) {
        val intent = Intent(this, EditarFlashcardActivity::class.java).apply {
            putExtra("FLASHCARD_ID", card.id)
            putExtra("CONJUNTO_ID", conjuntoId) // Necessário para a requisição PATCH
            putExtra("PERGUNTA", card.pergunta)
            putExtra("RESPOSTA", card.resposta)
        }
        // Usa startActivityForResult para saber quando a edição terminar
        startActivityForResult(intent, EDIT_REQUEST_CODE)
    }

    /**
     * Mostra o diálogo de confirmação para exclusão do card atual.
     */
    private fun mostrarDialogoConfirmacaoExclusao(card: Flashcard) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar Exclusão")
            .setMessage("Tem certeza que deseja excluir o card atual?\n\nPergunta: '${card.pergunta.take(30)}...'")
            .setPositiveButton("Excluir") { dialog, _ ->
                deletarCardAPI(card.id)
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.cancel()
            }
            .show()
    }

    /**
     * Deleta o card via API e atualiza a lista local.
     */
    private fun deletarCardAPI(cardId: Int) {
        val service = RetrofitClient.create(FlashcardService::class.java)
        service.deletarFlashcard(cardId).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful || response.code() == 204) { // 204 No Content é sucesso para DELETE
                    Toast.makeText(this@EstudarFlashcardsActivity, "Card excluído com sucesso!", Toast.LENGTH_SHORT).show()

                    // Recarrega a lista completa para garantir a sincronia e redefinir o currentIndex
                    carregarFlashcardsDoConjunto(conjuntoId)

                } else {
                    Toast.makeText(this@EstudarFlashcardsActivity, "Falha ao excluir card: ${response.code()}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@EstudarFlashcardsActivity, "Erro de rede ao excluir card.", Toast.LENGTH_LONG).show()
            }
        })
    }
}