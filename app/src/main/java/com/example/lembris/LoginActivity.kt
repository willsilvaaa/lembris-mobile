package com.example.lembris

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class LoginActivity : AppCompatActivity() {

    private val BASE_URL = "http://10.0.2.2:8000/api/login_usuario/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val emailInput = findViewById<EditText>(R.id.input_email)
        val senhaInput = findViewById<EditText>(R.id.input_senha)
        val buttonAcessar = findViewById<Button>(R.id.button_acessar)
        val textCadastro = findViewById<TextView>(R.id.text_cadastro)
        val linkEsqueceuSenha = findViewById<TextView>(R.id.link_esqueceu_senha)

        // Clique em "Cadastrar-se"
        textCadastro.setOnClickListener {
            startActivity(Intent(this, CadastroActivity::class.java))
        }

        // Clique em "Esqueceu a senha?"
        linkEsqueceuSenha.setOnClickListener {
            startActivity(Intent(this, EsqueciSenhaActivity::class.java))
        }

        // Clique em "Acessar"
        buttonAcessar.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val senha = senhaInput.text.toString().trim()

            if (email.isEmpty() || senha.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            fazerLogin(email, senha)
        }
    }

    private fun fazerLogin(email: String, senha: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val url = URL(BASE_URL)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true

                val json = JSONObject()
                json.put("username_or_email", email)
                json.put("password", senha)

                val writer = OutputStreamWriter(conn.outputStream)
                writer.write(json.toString())
                writer.flush()

                val responseCode = conn.responseCode
                // Lendo a resposta do servidor (sucesso ou erro)
                val responseStream = if (responseCode == HttpURLConnection.HTTP_OK) conn.inputStream else conn.errorStream
                val responseText = responseStream.bufferedReader().use { it.readText() }

                runOnUiThread {
                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        try {
                            val jsonResponse = JSONObject(responseText)
                            // 🛑 AQUI: Captura e salva o token
                            val token = jsonResponse.getString("token")
                            TokenManager.saveToken(token)

                            Toast.makeText(this@LoginActivity, "Login realizado com sucesso!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                            finish() // Fecha a Activity de Login
                        } catch (e: Exception) {
                            Toast.makeText(this@LoginActivity, "Erro ao processar resposta do servidor.", Toast.LENGTH_LONG).show()
                            e.printStackTrace()
                        }
                    } else {
                        // Trata erros (ex: usuário ou senha incorretos)
                        val errorMessage = try {
                            JSONObject(responseText).getString("detail")
                        } catch (e: Exception) {
                            "Usuário ou senha incorretos."
                        }
                        Toast.makeText(this@LoginActivity, "$errorMessage ($responseCode)", Toast.LENGTH_LONG).show()
                    }
                }

                conn.disconnect()
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(this@LoginActivity, "Erro ao conectar-se ao servidor: Verifique sua conexão e o endereço $BASE_URL", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}