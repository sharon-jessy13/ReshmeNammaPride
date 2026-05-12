package com.sericulture.reshmenammapride.ai

import com.google.ai.client.generativeai.GenerativeModel
import com.sericulture.reshmenammapride.BuildConfig
import com.sericulture.reshmenammapride.logic.InstarEngine

object GeminiHelper {

    private const val API_KEY = BuildConfig.GEMINI_API_KEY

    private val model = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = API_KEY
    )

    suspend fun getAdvice(
        instar: Int,
        temperature: Float,
        humidity: Float,
        session: String,
        language: String = "Kannada"
    ): String {
        val assessment = InstarEngine.assess(instar, temperature, humidity)
        val (tMin, tMax) = InstarEngine.getIdealTemp(instar)
        val (hMin, hMax) = InstarEngine.getIdealHumidity(instar)

        val prompt = """
            You are an expert sericulture advisor helping Karnataka silk farmers.
            
            Current situation:
            - Silkworm Instar stage: $instar (out of 5)
            - Recorded temperature: ${temperature}°C (ideal range: ${tMin}°C–${tMax}°C)
            - Recorded humidity: ${humidity}% (ideal range: ${hMin}%–${hMax}%)
            - Time of day: $session
            - Condition status: ${assessment.dialColor}
            
            Give practical, simple advice in $language language (max 3 sentences).
            Use everyday farmer language — say "ಕಿಟಕಿ ತೆರೆಯಿರಿ" not technical terms.
            If temperature is high, suggest cooling methods like wet gunny bags, opening windows.
            If humidity is low, suggest sprinkling water on the floor.
            If conditions are perfect (GREEN), give a positive reinforcement message.
            
            IMPORTANT: Respond ONLY in $language script. Be brief and actionable.
        """.trimIndent()

        return try {
            val response = model.generateContent(prompt)
            response.text ?: if (language == "Kannada")
                "ಸ್ಥಿತಿ ಉತ್ತಮವಾಗಿದೆ. ಮೇಲ್ವಿಚಾರಣೆ ಮುಂದುವರಿಸಿ."
            else
                "Conditions are being monitored. Continue regular observations."
        } catch (e: Exception) {
            // Show real error for debugging
            android.util.Log.e("GeminiError", "Error: ${e.javaClass.simpleName}: ${e.message}", e)
            val errorMsg = "${e.javaClass.simpleName}: ${e.message}"
            if (language == "Kannada")
                "Error: $errorMsg"
            else
                "Error: $errorMsg"
        }
    }
}