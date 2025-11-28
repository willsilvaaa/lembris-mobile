package com.example.lembris

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.lembris.api.RetrofitClient // Supondo que você usa AppApiService aqui
import com.example.lembris.models.Anotacao
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import com.example.lembris.api.AnotacaoApiService


class CriarAnotacaoActivity : AppCompatActivity() {

    private lateinit var editTitulo: EditText
    private lateinit var editConteudo: EditText
    private lateinit var btnSalvar: MaterialButton
    private val anotacaoApiService =
        RetrofitClient.create(AnotacaoApiService::class.java)

    // ID da anotação (será null se for uma nova criação)
    private var anotacaoId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_criar_anotacao)

        // Binding das Views
        editTitulo = findViewById(R.id.edit_titulo)
        editConteudo = findViewById(R.id.edit_conteudo)
        btnSalvar = findViewById(R.id.btn_salvar_anotacao)
        val iconHome = findViewById<ImageButton>(R.id.icon_home)

        // 1. Recebe o ID do Intent (Se for edição, será != -1)
        anotacaoId = intent.getIntExtra("ANOTACAO_ID", -1).takeIf { it != -1 }

        // 2. Se for EDIÇÃO (ID existe), carrega os dados
        anotacaoId?.let { id ->
            // Atualiza o texto do botão
            btnSalvar.text = "Atualizar Anotação"
            carregarDadosAnotacao(id)
        }

        iconHome.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        btnSalvar.setOnClickListener {
            salvarAnotacao()
        }
    }

    /**
     * @brief Busca a anotação na API e preenche os campos.
     */
    private fun carregarDadosAnotacao(id: Int) {
        lifecycleScope.launch {
            try {
                // Chama o endpoint GET /anotacoes/{id}/
                val anotacao = anotacaoApiService.getAnotacoesPorId(id)

                // Preenche os campos
                editTitulo.setText(anotacao.titulo)
                editConteudo.setText(anotacao.conteudo)

            } catch (e: Exception) {
                Toast.makeText(this@CriarAnotacaoActivity, "Erro ao carregar anotação para edição.", Toast.LENGTH_LONG).show()
                e.printStackTrace()
            }
        }
    }

    /**
     * @brief Salva ou Atualiza a anotação.
     */
    private fun salvarAnotacao() {
        // ... (resto do método permanece igual) ...
        val titulo = editTitulo.text.toString().trim()
        val conteudo = editConteudo.text.toString().trim()

        if (titulo.isEmpty() || conteudo.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show()
            return
        }

        val anotacao = Anotacao(
            id = anotacaoId,
            titulo = titulo,
            conteudo = conteudo
        )

        lifecycleScope.launch {
            try {
                if (anotacaoId == null) {
                    // CRIAR (POST)
                    anotacaoApiService.criarAnotacao(anotacao)
                    Toast.makeText(this@CriarAnotacaoActivity, "Anotação criada com sucesso!", Toast.LENGTH_SHORT).show()
                } else {
                    // ATUALIZAR (PUT)
                    // Garantimos que o ID está presente para a chamada PUT
                    anotacaoApiService.atualizarAnotacao(anotacaoId!!, anotacao)
                    Toast.makeText(this@CriarAnotacaoActivity, "Anotação atualizada com sucesso!", Toast.LENGTH_SHORT).show()
                }

                // REDIRECIONAMENTO APÓS SUCESSO:
                val intent = Intent(this@CriarAnotacaoActivity, UltimasAnotacoesActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish() // Fecha a tela de criação/edição
            } catch (e: HttpException) {
                // ... (tratamento de erro) ...
            } catch (e: IOException) {
                // ... (tratamento de erro) ...
            } catch (e: Exception) {
                // ... (tratamento de erro) ...
            }

        }
    }
}