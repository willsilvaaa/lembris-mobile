// LembrisApplication.kt
package com.example.lembris

import android.app.Application

class LembrisApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Inicializa o gerenciador de tokens
        TokenManager.initialize(this)
    }
}