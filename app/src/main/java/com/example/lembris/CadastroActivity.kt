package com.example.lembris

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class CadastroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cadastro)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_criar_conta)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 🔹 Campos de entrada
        val inputNome = findViewById<EditText>(R.id.input_nome)
        val inputEmail = findViewById<EditText>(R.id.input_email)
        val inputSenha = findViewById<EditText>(R.id.input_senha)
        val textMensagem = findViewById<TextView>(R.id.text_mensagem)

        // 🔹 Botão "Voltar"
        val btnVoltarLogin = findViewById<ImageButton>(R.id.btn_voltar_login)
        btnVoltarLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        // 🔹 Botão "Cadastrar"
        val btnCadastrar = findViewById<Button>(R.id.btn_cadastrar)
        btnCadastrar.setOnClickListener {
            val nome = inputNome.text.toString().trim()
            val email = inputEmail.text.toString().trim()
            val senha = inputSenha.text.toString().trim()

            if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {
                textMensagem.text = "Preencha todos os campos!"
                textMensagem.setTextColor(resources.getColor(android.R.color.holo_red_dark))
                textMensagem.visibility = TextView.VISIBLE
                return@setOnClickListener
            }

            cadastrarUsuario(nome, email, senha, textMensagem, inputNome, inputEmail, inputSenha)
        }
    }

    private fun cadastrarUsuario(
        nome: String,
        email: String,
        senha: String,
        textMensagem: TextView,
        inputNome: EditText,
        inputEmail: EditText,
        inputSenha: EditText
    ) {
        val json = JSONObject()
        json.put("nome", nome)
        json.put("email", email)
        json.put("password", senha)

        val requestBody = json.toString().toRequestBody("application/json".toMediaType())
        val client = OkHttpClient()

        // ⚠️ IMPORTANTE: 10.0.2.2 = IP do localhost quando estiver usando o emulador Android
        val request = Request.Builder()
            .url("http://10.0.2.2:8000/api/cadastro/")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                val resposta = response.body?.string() ?: ""
                runOnUiThread {
                    if (response.isSuccessful) {
                        textMensagem.text = "Usuário cadastrado com sucesso!"
                        textMensagem.setTextColor(resources.getColor(android.R.color.holo_green_dark))
                        textMensagem.visibility = TextView.VISIBLE

                        // Limpa os campos
                        inputNome.text.clear()
                        inputEmail.text.clear()
                        inputSenha.text.clear()

                        // Redireciona para a tela de login após 2 segundos
                        textMensagem.postDelayed({
                            val intent = Intent(this@CadastroActivity, LoginActivity::class.java)
                            startActivity(intent)
                            finish()
                        }, 2000)
                    } else {
                        try {
                            val erro = JSONObject(resposta)
                            textMensagem.text = erro.toString()
                        } catch (e: Exception) {
                            textMensagem.text = "Erro ao cadastrar. Verifique os dados."
                        }
                        textMensagem.setTextColor(resources.getColor(android.R.color.holo_red_dark))
                        textMensagem.visibility = TextView.VISIBLE
                    }
                }
            }

            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    textMensagem.text = "Erro de conexão com o servidor."
                    textMensagem.setTextColor(resources.getColor(android.R.color.holo_red_dark))
                    textMensagem.visibility = TextView.VISIBLE
                }
            }
        })
    }
}
