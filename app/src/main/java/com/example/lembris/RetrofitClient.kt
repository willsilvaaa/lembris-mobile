package com.example.lembris.api

import com.example.lembris.TokenManager // Importa o TokenManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// CLASSE INTERCEPTOR: Adiciona o cabeçalho Authorization
class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = TokenManager.getToken() // Pega o token salvo

        // Se o token existir, adiciona o cabeçalho
        val newRequest = if (token != null) {
            // Adiciona o cabeçalho Authorization no formato 'Token <seu_token>'
            originalRequest.newBuilder()
                .header("Authorization", "Token $token")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(newRequest)
    }
}


object RetrofitClient {

    private const val BASE_URL = "http://10.0.2.2:8000/api/"

    // CLIENTE COM INTERCEPTOR
    private val client = OkHttpClient.Builder()
        // Adiciona o nosso interceptor de autenticação
        .addInterceptor(AuthInterceptor())
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client) // Usa o cliente OkHttp configurado
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    fun <T> create(service: Class<T>): T {
        return retrofit.create(service)
    }
}