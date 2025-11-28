package com.example.lembris

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lembris.api.RetrofitClient
import com.example.lembris.api.ConjuntoService
import com.example.lembris.api.FavoritoRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// Adicione esta enum para gerenciar o estado do filtro
enum class FilterType {
    TODOS,
    RECENTES,
    FAVORITOS
}

// A Activity agora implementa o listener
class ConjuntoCardsActivity : AppCompatActivity(), ConjuntosAdapter.ConjuntoActionListener {

    private lateinit var adapter: ConjuntosAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnFilterAll: TextView
    private lateinit var btnFilterRecent: TextView
    private lateinit var btnFilterFavorites: TextView

    private var todosConjuntos: List<ConjuntoResponse> = emptyList() // Lista mestre
    private var currentFilter = FilterType.TODOS


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conjunto_cards)

        // 1. Inicializar Views de Filtro e Ação
        recyclerView = findViewById(R.id.recyclerFlashcards)
        btnFilterAll = findViewById(R.id.btn_filter_all)
        btnFilterRecent = findViewById(R.id.btn_filter_recent)
        btnFilterFavorites = findViewById(R.id.btn_filter_favorites)

        val iconHomeNav = findViewById<ImageView>(R.id.icon_home_nav)
        val btnCriarFlashcards = findViewById<AppCompatButton>(R.id.btn_criar_flashcards)

        // 2. Configurar Listeners de Filtro
        btnFilterAll.setOnClickListener { setFilter(FilterType.TODOS) }
        btnFilterRecent.setOnClickListener { setFilter(FilterType.RECENTES) }
        btnFilterFavorites.setOnClickListener { setFilter(FilterType.FAVORITOS) }

        // 3. Configurar Ações
        iconHomeNav.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        btnCriarFlashcards.setOnClickListener {
            val intent = Intent(this, CriarFlashcardsActivity::class.java)
            startActivity(intent)
        }

        // 4. Configurar RecyclerView e Adapter
        // Passa 'this' (a Activity) como listener para o Adapter
        adapter = ConjuntosAdapter(this)
        recyclerView.layoutManager = GridLayoutManager(this, 2)
        recyclerView.adapter = adapter

        // Aplica o estilo inicial ao botão 'Todos'
        updateFilterButtonUI(FilterType.TODOS)
    }

    override fun onResume() {
        super.onResume()
        carregarConjuntos()
    }

    // --- LÓGICA DE CARREGAMENTO E FILTRO ---

    private fun carregarConjuntos() {
        val service = RetrofitClient.create(ConjuntoService::class.java)

        service.listar().enqueue(object : Callback<List<ConjuntoResponse>> {
            override fun onResponse(
                call: Call<List<ConjuntoResponse>>,
                response: Response<List<ConjuntoResponse>>
            ) {
                if (response.isSuccessful) {
                    todosConjuntos = response.body() ?: emptyList()
                    // Aplica o filtro atual (inicia em TODOS)
                    setFilter(currentFilter)

                    if (todosConjuntos.isEmpty()) {
                        Toast.makeText(this@ConjuntoCardsActivity, "Nenhum conjunto encontrado. Crie seu primeiro flashcard!", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@ConjuntoCardsActivity,
                        "Erro (${response.code()}) ao carregar conjuntos. Tente novamente.",
                        Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<List<ConjuntoResponse>>, t: Throwable) {
                Toast.makeText(this@ConjuntoCardsActivity,
                    "Falha de rede: Não foi possível conectar ao servidor. ${t.message}",
                    Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun setFilter(type: FilterType) {
        // 1. Atualiza o estado visual dos botões
        updateFilterButtonUI(type)
        currentFilter = type

        // 2. Filtra e atualiza o RecyclerView
        val listaFiltrada = when (type) {
            FilterType.TODOS -> todosConjuntos
            // Referência 'favorito' corrigida pela definição correta em ConjuntoResponse
            FilterType.FAVORITOS -> todosConjuntos.filter { it.favorito }
            // Recentes = Todos, exceto Favoritos
            FilterType.RECENTES -> todosConjuntos.filter { !it.favorito }
        }
        adapter.atualizar(listaFiltrada)
    }

    private fun updateFilterButtonUI(selectedType: FilterType) {
        // Referência 'blue_primary' corrigida pela definição correta em colors.xml
        val colorActiveText = ContextCompat.getColor(this, android.R.color.white)
        val colorInactiveText = ContextCompat.getColor(this, R.color.blue_primary)

        val buttons = mapOf(
            FilterType.TODOS to btnFilterAll,
            FilterType.RECENTES to btnFilterRecent,
            FilterType.FAVORITOS to btnFilterFavorites
        )

        for ((type, button) in buttons) {
            val isActive = type == selectedType
            if (isActive) {
                button.setBackgroundResource(R.drawable.rounded_button_blue)
                button.setTextColor(colorActiveText)
            } else {
                button.setBackgroundResource(R.drawable.rounded_button_white_border)
                button.setTextColor(colorInactiveText)
            }
        }
    }

    // --- IMPLEMENTAÇÃO DA INTERFACE (Ações do Adapter) ---

    // Chamado quando o ícone de estrela é clicado
    override fun onFavoritarClick(conjunto: ConjuntoResponse, position: Int) {
        val novoEstado = !conjunto.favorito
        alternarFavoritoAPI(conjunto.id, novoEstado)
    }

    // Chamado quando o ícone de exclusão é clicado
    override fun onExcluirClick(conjunto: ConjuntoResponse, position: Int) {
        mostrarDialogoConfirmacaoExclusao(conjunto)
    }

    // --- FUNÇÕES DE API PARA AÇÕES ---

    private fun alternarFavoritoAPI(conjuntoId: Int, novoEstado: Boolean) {
        val service = RetrofitClient.create(ConjuntoService::class.java)
        // O corpo da requisição envia o novo estado do campo 'favorito'
        val request = FavoritoRequest(novoEstado)

        service.atualizarFavorito(conjuntoId, request).enqueue(object : Callback<ConjuntoResponse> {
            override fun onResponse(call: Call<ConjuntoResponse>, response: Response<ConjuntoResponse>) {
                if (response.isSuccessful) {
                    // 1. Atualiza o estado na lista mestre
                    todosConjuntos.find { it.id == conjuntoId }?.favorito = novoEstado

                    // 2. Re-aplica o filtro para atualizar a RecyclerView
                    setFilter(currentFilter)

                    val mensagem = if (novoEstado) "Adicionado aos Favoritos" else "Removido dos Favoritos"
                    Toast.makeText(this@ConjuntoCardsActivity, mensagem, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@ConjuntoCardsActivity, "Falha ao atualizar favorito: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ConjuntoResponse>, t: Throwable) {
                Toast.makeText(this@ConjuntoCardsActivity, "Erro de rede ao favoritar.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun excluirConjuntoAPI(conjuntoId: Int) {
        val service = RetrofitClient.create(ConjuntoService::class.java)
        service.deletarConjunto(conjuntoId).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful || response.code() == 204) { // 204 No Content é o sucesso para DELETE

                    // 1. Remove da lista mestre
                    todosConjuntos = todosConjuntos.filter { it.id != conjuntoId }

                    // 2. Re-aplica o filtro para atualizar a RecyclerView
                    setFilter(currentFilter)

                    Toast.makeText(this@ConjuntoCardsActivity, "Conjunto excluído com sucesso!", Toast.LENGTH_SHORT).show()

                } else {
                    Toast.makeText(this@ConjuntoCardsActivity, "Falha ao excluir conjunto: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@ConjuntoCardsActivity, "Erro de rede ao excluir.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun mostrarDialogoConfirmacaoExclusao(conjunto: ConjuntoResponse) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar Exclusão")
            .setMessage("Tem certeza que deseja excluir o conjunto '${conjunto.nome}' e todos os seus flashcards? Esta ação é irreversível.")
            .setPositiveButton("Excluir") { dialog, _ ->
                excluirConjuntoAPI(conjunto.id)
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.cancel()
            }
            .show()
    }
}