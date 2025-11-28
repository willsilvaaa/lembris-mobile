package com.example.lembris

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.lembris.api.RetrofitClient
import com.example.lembris.models.Anotacao
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import com.example.lembris.api.AnotacaoApiService

class UltimasAnotacoesActivity : AppCompatActivity() {

    private lateinit var containerAnotacoes: LinearLayout
    private val anotacaoApiService =
        RetrofitClient.create(AnotacaoApiService::class.java)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ultimas_anotacoes)

        containerAnotacoes = findViewById(R.id.container_anotacoes)

        // --- Voltar para Home ---
        val iconVoltar = findViewById<ImageView>(R.id.icon_home)
        iconVoltar.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // --- FAB: Nova Anotação ---
        val fabNovaAnotacao = findViewById<FloatingActionButton>(R.id.fab_add_anotacao)
        fabNovaAnotacao.setOnClickListener {
            val intent = Intent(this, CriarAnotacaoActivity::class.java)
            startActivity(intent)
        }

        // Carrega todas as anotações
        carregarAnotacoes()
    }

    private fun carregarAnotacoes() {
        containerAnotacoes.removeAllViews() // Limpa os views de exemplo

        lifecycleScope.launch {
            try {
                val listaAnotacoes = anotacaoApiService.getAnotacoes()
                if (listaAnotacoes.isEmpty()) {
                    val noNotes = TextView(this@UltimasAnotacoesActivity).apply {
                        text = "Nenhuma anotação ainda."
                        textSize = 18f
                        setPadding(16, 32, 16, 16)
                    }
                    containerAnotacoes.addView(noNotes)
                } else {
                    listaAnotacoes.forEach { anotacao ->
                        adicionarCardAnotacao(anotacao)
                    }
                }
            } catch (e: HttpException) {
                Toast.makeText(this@UltimasAnotacoesActivity, "Erro HTTP ao carregar: ${e.code()}", Toast.LENGTH_LONG).show()
            } catch (e: IOException) {
                Toast.makeText(this@UltimasAnotacoesActivity, "Erro de Conexão. O servidor está rodando?", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun adicionarCardAnotacao(anotacao: Anotacao) {
        // Agora, R.layout.card_anotacao_item deve ser reconhecido
        val cardView = LayoutInflater.from(this).inflate(R.layout.card_anotacao_item, containerAnotacoes, false)

        // O findViewById deve ser chamado no cardView inflado:
        val tituloView = cardView.findViewById<TextView>(R.id.titulo_anotacao)
        val resumoView = cardView.findViewById<TextView>(R.id.resumo_anotacao)
        val dataView = cardView.findViewById<TextView>(R.id.data_anotacao)
        val btnEditar = cardView.findViewById<ImageButton>(R.id.btn_editar)
        val btnExcluir = cardView.findViewById<ImageButton>(R.id.btn_excluir)

        tituloView.text = anotacao.titulo
        resumoView.text = anotacao.conteudo.take(100) + if (anotacao.conteudo.length > 100) "..." else ""

        // Formata a data (assumindo que o campo data_criacao existe e vem no formato ISO 8601)
        anotacao.dataCriacao?.let {
            dataView.text = try {
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())
                    .parse(it)?.let { date ->
                        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date)
                    } ?: "Data inválida"
            } catch (e: Exception) {
                "Data indisponível"
            }
        }


        // Lógica de EDIÇÃO
        btnEditar.setOnClickListener {
            val intent = Intent(this, CriarAnotacaoActivity::class.java)
            intent.putExtra("ANOTACAO_ID", anotacao.id)
            startActivity(intent)
        }

        // Lógica de EXCLUSÃO
        btnExcluir.setOnClickListener {
            anotacao.id?.let { id ->
                confirmarDelecao(id, anotacao.titulo)
            }
        }

        containerAnotacoes.addView(cardView)
    }

    // Função de Confirmação e Deleção
    private fun confirmarDelecao(id: Int, titulo: String) {
        AlertDialog.Builder(this)
            .setTitle("Excluir Anotação")
            .setMessage("Tem certeza que deseja excluir '$titulo'? Esta ação é irreversível.")
            .setPositiveButton("Excluir") { dialog, _ ->
                this@UltimasAnotacoesActivity.deletarAnotacao(id)
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun deletarAnotacao(id: Int) {
        lifecycleScope.launch {
            try {
                anotacaoApiService.deletarAnotacao(id)
                Toast.makeText(this@UltimasAnotacoesActivity, "Anotação excluída!", Toast.LENGTH_SHORT).show()
                // Recarrega a lista para remover o item deletado
                carregarAnotacoes()
            } catch (e: HttpException) {
                Toast.makeText(this@UltimasAnotacoesActivity, "Erro ao deletar: ${e.code()}", Toast.LENGTH_LONG).show()
            } catch (e: IOException) {
                Toast.makeText(this@UltimasAnotacoesActivity, "Erro de conexão ao deletar.", Toast.LENGTH_LONG).show()
            }
        }
    }
}