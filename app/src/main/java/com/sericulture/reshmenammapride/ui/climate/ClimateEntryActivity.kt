package com.sericulture.reshmenammapride.ui.climate

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.sericulture.reshmenammapride.ai.GeminiHelper
import com.sericulture.reshmenammapride.data.Repository
import com.sericulture.reshmenammapride.data.model.ClimateLog
import com.sericulture.reshmenammapride.databinding.ActivityClimateEntryBinding
import com.sericulture.reshmenammapride.logic.InstarEngine
import kotlinx.coroutines.launch
import java.util.Calendar

class ClimateEntryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityClimateEntryBinding
    private lateinit var repo: Repository
    private var batchId: Int = -1
    private var instar: Int = 1
    private var language: String = "Kannada"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClimateEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        batchId = intent.getIntExtra("BATCH_ID", -1)
        instar = intent.getIntExtra("INSTAR", 1)
        language = intent.getStringExtra("LANGUAGE") ?: "Kannada"
        repo = Repository(this)

        val session = getCurrentSession()
        val isKannada = language == "Kannada"

        // Update all text based on language
        if (isKannada) {
            binding.tvPageTitle.text = "ಹವಾಮಾನ ದಾಖಲಿಸಿ"
            binding.tvSession.text = "Session: $session · Instar $instar"
            binding.btnSubmit.text = "ದಾಖಲಿಸಿ / SUBMIT"
        } else {
            binding.tvPageTitle.text = "Log Climate"
            binding.tvSession.text = "Session: $session · Instar $instar"
            binding.btnSubmit.text = "SUBMIT"
        }

        binding.btnSubmit.setOnClickListener {
            submitClimate(session, isKannada)
        }
    }

    private fun getCurrentSession(): String {
        return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Morning"
            in 12..16 -> "Afternoon"
            else -> "Evening"
        }
    }

    private fun submitClimate(session: String, isKannada: Boolean) {
        val tempText = binding.etTemperature.text.toString()
        val humText = binding.etHumidity.text.toString()

        if (tempText.isEmpty() || humText.isEmpty()) {
            Toast.makeText(this,
                if (isKannada) "ದಯವಿಟ್ಟು ಎರಡೂ ಮೌಲ್ಯಗಳನ್ನು ನಮೂದಿಸಿ"
                else "Please enter both values",
                Toast.LENGTH_SHORT).show()
            return
        }

        val temp = tempText.toFloatOrNull()
        val hum = humText.toFloatOrNull()

        // Validation SC-02
        if (temp == null || temp < 10f || temp > 45f) {
            binding.etTemperature.error =
                if (isKannada) "ತಾಪಮಾನ 10°C–45°C ಇರಬೇಕು"
                else "Temperature must be 10°C–45°C"
            return
        }
        if (hum == null || hum < 50f || hum > 95f) {
            binding.etHumidity.error =
                if (isKannada) "ಆರ್ದ್ರತೆ 50%–95% ಇರಬೇಕು"
                else "Humidity must be 50%–95%"
            return
        }

        // Assess climate
        val assessment = InstarEngine.assess(instar, temp, hum)
        val dialColor = when (assessment.dialColor) {
            InstarEngine.DialColor.GREEN -> Color.parseColor("#22C55E")
            InstarEngine.DialColor.ORANGE -> Color.parseColor("#F97316")
            InstarEngine.DialColor.RED -> Color.parseColor("#EF4444")
        }
        binding.climateDial.setBackgroundColor(dialColor)
        binding.tvDialStatus.text = when (assessment.dialColor) {
            InstarEngine.DialColor.GREEN ->
                if (isKannada) "ಹಸಿರು — ಸುರಕ್ಷಿತ" else "GREEN — Safe"
            InstarEngine.DialColor.ORANGE ->
                if (isKannada) "ಕಿತ್ತಳೆ — ಎಚ್ಚರಿಕೆ" else "ORANGE — Warning"
            InstarEngine.DialColor.RED ->
                if (isKannada) "ಕೆಂಪು — ಅಪಾಯ" else "RED — Danger"
        }

        // Save to Room DB
        lifecycleScope.launch {
            repo.insertLog(ClimateLog(
                batchId = batchId,
                temperature = temp,
                humidity = hum,
                session = session
            ))
        }

        // Get Gemini AI advice
        binding.tvAdvice.text =
            if (isKannada) "ಸಲಹೆ ಲೋಡ್ ಆಗುತ್ತಿದೆ..."
            else "Loading advice..."
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            val advice = GeminiHelper.getAdvice(
                instar, temp, hum, session, language
            )
            binding.tvAdvice.text = advice
            binding.progressBar.visibility = View.GONE
        }
    }
}