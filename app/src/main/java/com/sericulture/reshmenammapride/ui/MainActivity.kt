package com.sericulture.reshmenammapride.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.sericulture.reshmenammapride.data.Repository
import com.sericulture.reshmenammapride.data.model.Batch
import com.sericulture.reshmenammapride.databinding.ActivityMainBinding
import com.sericulture.reshmenammapride.logic.InstarEngine
import com.sericulture.reshmenammapride.notification.NotificationHelper
import com.sericulture.reshmenammapride.ui.batch.CreateBatchActivity
import com.sericulture.reshmenammapride.ui.climate.ClimateEntryActivity
import com.sericulture.reshmenammapride.ui.history.HistoryActivity

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var repo: Repository
    private var isKannada = true

    // Store current batch so we can refresh UI on language toggle
    private var currentBatch: Batch? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        repo = Repository(this)

        applyLanguage()

        // Language toggle
        binding.btnLanguage.setOnClickListener {
            isKannada = !isKannada
            applyLanguage()
            // Refresh batch card in new language immediately
            currentBatch?.let { batch ->
                updateBatchCard(batch)
            }
        }

        binding.btnCreateBatch.setOnClickListener {
            startActivity(Intent(this, CreateBatchActivity::class.java))
        }

        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        binding.btnHistory.setOnLongClickListener {
            NotificationHelper.showNotification(
                this,
                if (isKannada) "ಕೊಯ್ಲು ಸಮಯ! Harvest Time!"
                else "Harvest Time!",
                if (isKannada) "ನಿಮ್ಮ ರೇಷ್ಮೆ ಬ್ಯಾಚ್ ಸಿದ್ಧವಾಗಿದೆ — ನೂಲು ತಯಾರಿ ಮಾಡಿ!"
                else "Your silkworm batch is ready — prepare the spinning trays!"
            )
            true
        }

        // Observe active batches
        repo.getActiveBatches().observe(this) { batches ->
            if (batches.isEmpty()) {
                binding.emptyState.visibility = View.VISIBLE
                binding.activeBatchCard.visibility = View.GONE
                currentBatch = null
            } else {
                binding.emptyState.visibility = View.GONE
                binding.activeBatchCard.visibility = View.VISIBLE
                currentBatch = batches.first()
                updateBatchCard(batches.first())
            }
        }
    }

    private fun updateBatchCard(batch: Batch) {
        val daysPassed = InstarEngine.getDaysPassed(batch.startDate)
        val daysRemaining = (28 - daysPassed).coerceAtLeast(0)

        binding.tvBatchBreed.text = batch.breed
        binding.tvInstar.text = if (isKannada)
            "ಇನ್ಸ್ಟಾರ್ ${batch.currentInstar}"
        else "Instar ${batch.currentInstar}"
        binding.tvDays.text = if (isKannada)
            "ದಿನ $daysPassed / 30"
        else "Day $daysPassed of 30"

        // Countdown label
        binding.tvCountdownLabel.text = if (isKannada)
            "ಕೊಯ್ಲು ಸಮಯ ಎಷ್ಟು ದಿನ ಬಾಕಿ?"
        else "Days remaining to harvest"

        // Days remaining text
        binding.tvDaysRemaining.text = when {
            daysRemaining == 0 ->
                if (isKannada) "🎉 ಕೊಯ್ಲು ಸಮಯ!" else "🎉 Harvest Time!"
            daysRemaining <= 3 ->
                if (isKannada) "⚠ $daysRemaining ದಿನ ಮಾತ್ರ ಬಾಕಿ!"
                else "⚠ Only $daysRemaining days to harvest!"
            else ->
                if (isKannada) "$daysRemaining ದಿನ ಬಾಕಿ"
                else "$daysRemaining days to harvest"
        }

        binding.tvDaysRemaining.setTextColor(
            when {
                daysRemaining == 0 -> android.graphics.Color.parseColor("#0F6E56")
                daysRemaining <= 3 -> android.graphics.Color.parseColor("#EF4444")
                else -> android.graphics.Color.parseColor("#B45309")
            }
        )

        // Progress bar
        binding.harvestProgressBar.max = 28
        binding.harvestProgressBar.progress = daysPassed.coerceAtMost(28)

        // Log Climate button
        binding.btnLogClimate.text = if (isKannada)
            "ಹವಾಮಾನ ದಾಖಲಿಸಿ / LOG CLIMATE"
        else "LOG CLIMATE"

        binding.btnLogClimate.setOnClickListener {
            startActivity(
                Intent(this, ClimateEntryActivity::class.java).apply {
                    putExtra("BATCH_ID", batch.id)
                    putExtra("INSTAR", batch.currentInstar)
                    putExtra("LANGUAGE", if (isKannada) "Kannada" else "English")
                }
            )
        }

        // Harvest banner
        if (daysRemaining == 0) {
            binding.tvHarvestAlert.visibility = View.VISIBLE
            binding.tvHarvestAlert.text =
                if (isKannada) "🎉 ಕೊಯ್ಲು ಸಮಯ! ನೂಲು ತಟ್ಟೆ ತಯಾರಿ ಮಾಡಿ!"
                else "🎉 Harvest Time! Prepare the spinning trays!"
        }
    }

    private fun applyLanguage() {
        if (isKannada) {
            binding.tvAppTitle.text = "ರೇಷ್ಮೆ ನಮ್ಮ ಪ್ರೈಡ್"
            binding.btnLanguage.text = "English"
            binding.btnCreateBatch.text = "+ ಹೊಸ ಬ್ಯಾಚ್ / NEW BATCH"
            binding.btnHistory.text = "ಇತಿಹಾಸ / HISTORY"
            binding.tvEmptyTitle.text = "ಮೊದಲ ಬ್ಯಾಚ್ ಪ್ರಾರಂಭಿಸಿ!"
            binding.tvEmptySub.text = "Start your first batch!"
        } else {
            binding.tvAppTitle.text = "Reshme Namma Pride"
            binding.btnLanguage.text = "ಕನ್ನಡ"
            binding.btnCreateBatch.text = "+ NEW BATCH"
            binding.btnHistory.text = "HISTORY"
            binding.tvEmptyTitle.text = "Start your first batch!"
            binding.tvEmptySub.text = "ಮೊದಲ ಬ್ಯಾಚ್ ಪ್ರಾರಂಭಿಸಿ!"
        }
    }
}