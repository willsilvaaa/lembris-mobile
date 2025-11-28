package com.example.lembris

import android.app.AlertDialog
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.util.concurrent.TimeUnit

class FocoActivity : AppCompatActivity() {

    private lateinit var timerDisplay: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var startButton: Button
    private lateinit var resetButton: Button
    private lateinit var bottomNav: BottomNavigationView
    private lateinit var sessionStatus: TextView

    // Variáveis do timer
    private var countDownTimer: CountDownTimer? = null
    private var isPaused = true
    private var totalSeconds = 25 * 60
    private var defaultFocoTime = 25 * 60
    private var defaultBreakTime = 5 * 60
    private var currentSession = "foco"
    private var sessionCount = 1
    private val maxSessions = 4

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_foco)

        // Ligações
        timerDisplay = findViewById(R.id.timer_display)
        progressBar = findViewById(R.id.timer_progress_ring)
        startButton = findViewById(R.id.start_btn)
        resetButton = findViewById(R.id.reset_btn)
        bottomNav = findViewById(R.id.bottom_nav)

        sessionStatus = findViewById(R.id.session_status)

        val btnVoltar: ImageView = findViewById(R.id.icon_voltar)
        btnVoltar.setOnClickListener { finish() }


        updateDisplay()

        // 🔘 Botão Iniciar/Pausar
        startButton.setOnClickListener {
            if (isPaused) startTimer() else pauseTimer()
        }

        // 🔘 Botão Reiniciar
        resetButton.setOnClickListener {
            resetTimer()
        }

        // ⚙️ Bottom Navigation
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_break -> {
                    loadTime(defaultBreakTime, "descanso")
                    Toast.makeText(this, "Descanso selecionado", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_foco -> {
                    loadTime(defaultFocoTime, "foco")
                    Toast.makeText(this, "Foco selecionado", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_settings -> {
                    showPersonalizarDialog()
                    true
                }
                else -> false
            }
        }
    }

    //  Lógica do Cronômetro


    private fun startTimer() {
        isPaused = false
        startButton.text = "Pausar"

        countDownTimer = object : CountDownTimer(totalSeconds * 1000L, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                totalSeconds = (millisUntilFinished / 1000).toInt()
                updateDisplay()
            }

            override fun onFinish() {
                isPaused = true
                startButton.text = "Iniciar"
                handleSessionEnd()
            }
        }.start()
    }

    private fun pauseTimer() {
        countDownTimer?.cancel()
        isPaused = true
        startButton.text = "Continuar"
    }

    private fun resetTimer() {
        countDownTimer?.cancel()
        val resetTime = if (currentSession == "foco") defaultFocoTime else defaultBreakTime
        totalSeconds = resetTime
        updateDisplay()
        isPaused = true
        startButton.text = "Iniciar"
    }

    private fun handleSessionEnd() {
        if (currentSession == "foco") {
            Toast.makeText(this, "⏰ Tempo de foco concluído! Hora do descanso.", Toast.LENGTH_LONG).show()
            sessionCount++
            loadTime(defaultBreakTime, "descanso")
        } else {
            Toast.makeText(this, "💪 Descanso concluído! Hora de focar novamente.", Toast.LENGTH_LONG).show()
            loadTime(defaultFocoTime, "foco")
        }
    }

    private fun loadTime(time: Int, sessionType: String) {
        countDownTimer?.cancel()
        currentSession = sessionType
        totalSeconds = time
        isPaused = true
        startButton.text = "Iniciar"
        updateDisplay()
        updateSessionStatus()
    }


    //  Atualizações de UI

    private fun updateDisplay() {
        val minutes = TimeUnit.SECONDS.toMinutes(totalSeconds.toLong())
        val seconds = totalSeconds % 60
        timerDisplay.text = String.format("%02d:%02d", minutes, seconds)

        val total = if (currentSession == "foco") defaultFocoTime else defaultBreakTime
        val percent = ((total - totalSeconds).toFloat() / total * 100).toInt()
        progressBar.progress = percent

        updateSessionStatus()
    }

    private fun updateSessionStatus() {
        sessionStatus.text = ""
    }


    // ======================
    // ⚙️ Personalizar Foco
    // ======================

    private fun showPersonalizarDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_personalizar_foco, null)

        val inputFoco = dialogView.findViewById<EditText>(R.id.input_foco)
        val inputDescanso = dialogView.findViewById<EditText>(R.id.input_descanso)

        AlertDialog.Builder(this)
            .setTitle("Personalizar Foco")
            .setView(dialogView)
            .setPositiveButton("Salvar") { dialog, _ ->
                val focoTempo = inputFoco.text.toString().toIntOrNull()
                val descansoTempo = inputDescanso.text.toString().toIntOrNull()

                if (focoTempo != null && descansoTempo != null &&
                    focoTempo > 0 && descansoTempo > 0) {

                    defaultFocoTime = focoTempo * 60
                    defaultBreakTime = descansoTempo * 60
                    loadTime(defaultFocoTime, "foco")
                    Toast.makeText(this, "✅ Tempos atualizados!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "⚠️ Insira valores válidos!", Toast.LENGTH_SHORT).show()
                }

                dialog.dismiss()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}
