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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClimateEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        batchId = intent.getIntExtra("BATCH_ID", -1)
        instar = intent.getIntExtra("INSTAR", 1)
        repo = Repository(this)

        val session = getCurrentSession()
        binding.tvSession.text = "Session: $session"

        binding.btnSubmit.setOnClickListener { submitClimate(session) }
    }

    // ADD THIS FUNCTION ↓
    private fun getSelectedLanguage(): String {
        return getSharedPreferences("app_prefs", MODE_PRIVATE)
            .getString("language", "Kannada") ?: "Kannada"
    }

    private fun getCurrentSession(): String {
        return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "morning"
            in 12..16 -> "afternoon"
            else -> "evening"
        }
    }

    private fun submitClimate(session: String) {
        val tempText = binding.etTemperature.text.toString()
        val humText = binding.etHumidity.text.toString()

        if (tempText.isEmpty() || humText.isEmpty()) {
            Toast.makeText(this, "Please enter both values", Toast.LENGTH_SHORT).show()
            return
        }
        val temp = tempText.toFloatOrNull()
        val hum = humText.toFloatOrNull()

        if (temp == null || temp < 10f || temp > 45f) {
            binding.etTemperature.error = "Temperature must be 10°C–45°C"
            return
        }
        if (hum == null || hum < 50f || hum > 95f) {
            binding.etHumidity.error = "Humidity must be 50%–95%"
            return
        }

        val assessment = InstarEngine.assess(instar, temp, hum)
        val dialColor = when (assessment.dialColor) {
            InstarEngine.DialColor.GREEN -> Color.parseColor("#22C55E")
            InstarEngine.DialColor.ORANGE -> Color.parseColor("#F97316")
            InstarEngine.DialColor.RED -> Color.parseColor("#EF4444")
        }
        binding.climateDial.setBackgroundColor(dialColor)
        binding.tvDialStatus.text = assessment.dialColor.name

        lifecycleScope.launch {
            repo.insertLog(ClimateLog(batchId = batchId, temperature = temp, humidity = hum, session = session))
        }

        // UPDATED: pass language ↓
        val language = getSelectedLanguage()
        val loadingMsg = if (language == "Kannada")
            "ಸಲಹೆ ಲೋಡ್ ಆಗುತ್ತಿದೆ..."
        else
            "Loading advice..."
        binding.tvAdvice.text = loadingMsg
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            val advice = GeminiHelper.getAdvice(instar, temp, hum, session, language)
            binding.tvAdvice.text = advice
            binding.progressBar.visibility = View.GONE
        }
    }
}