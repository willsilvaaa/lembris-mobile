package com.example.lembris

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

/**
 * Activity responsável pela tela de "Esqueci a Senha".
 * Ação: Ambos os botões (Voltar e Enviar Link) fecham esta tela e retornam à LoginActivity.
 */
class EsqueciSenhaActivity : AppCompatActivity() {

    private lateinit var btnEnviarLink: Button
    private lateinit var homeIconLink: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_esqueci_senha)

        btnEnviarLink = findViewById(R.id.btnEnviarLink)
        homeIconLink = findViewById(R.id.home_icon_link)


        // Botão Voltar (Seta)
        homeIconLink.setOnClickListener {
            finish()
        }

        // Botão "Enviar Link"
        btnEnviarLink.setOnClickListener {
            finish()
        }
    }

}