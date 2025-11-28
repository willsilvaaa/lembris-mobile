// TokenManager.kt
package com.example.lembris

import android.content.Context
import android.content.SharedPreferences

// Nome do arquivo de SharedPreferences
private const val PREFS_NAME = "lembris_prefs"
// Chave para o token
private const val TOKEN_KEY = "auth_token"

object TokenManager {
    private lateinit var prefs: SharedPreferences

    fun initialize(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // Salva o token
    fun saveToken(token: String) {
        prefs.edit().putString(TOKEN_KEY, token).apply()
    }

    // Obtém o token (pode retornar null se não houver)
    fun getToken(): String? {
        return prefs.getString(TOKEN_KEY, null)
    }

    // Remove o token (logout)
    fun clearToken() {
        prefs.edit().remove(TOKEN_KEY).apply()
    }
}