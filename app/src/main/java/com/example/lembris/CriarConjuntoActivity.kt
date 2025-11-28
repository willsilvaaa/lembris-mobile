package com.example.lembris

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lembris.R
import com.example.lembris.api.ConjuntoService
import com.example.lembris.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CriarConjuntoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_criar_conjunto)

        val btnSalvar = findViewById<Button>(R.id.btnSalvar)
        val edtNome = findViewById<EditText>(R.id.edtNome)

        btnSalvar.setOnClickListener {

            val nomeConjunto = edtNome.text.toString()

            val service = RetrofitClient.create(ConjuntoService::class.java)

            val novo = ConjuntoRequest(nomeConjunto)

            service.criar(novo).enqueue(object : Callback<ConjuntoResponse> {

                override fun onResponse(
                    call: Call<ConjuntoResponse>,
                    response: Response<ConjuntoResponse>
                ) {
                    if (response.isSuccessful) {

                        setResult(RESULT_OK)
                        finish()
                    } else {
                        Toast.makeText(this@CriarConjuntoActivity, "Erro ao salvar", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<ConjuntoResponse>, t: Throwable) {
                    Toast.makeText(this@CriarConjuntoActivity, "Erro: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
        }
    }
}
