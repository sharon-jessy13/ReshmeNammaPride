package com.sericulture.reshmenammapride.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.sericulture.reshmenammapride.data.Repository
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        repo = Repository(this)

        // Set initial language display
        updateLanguage()

        // Language toggle button
        binding.btnLanguage.setOnClickListener {
            isKannada = !isKannada
            updateLanguage()
        }

        // New Batch button
        binding.btnCreateBatch.setOnClickListener {
            startActivity(Intent(this, CreateBatchActivity::class.java))
        }

        // History button — single tap opens history
        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        // Long press History = test notification for presentation demo
        binding.btnHistory.setOnLongClickListener {
            NotificationHelper.showNotification(
                this,
                if (isKannada) "ಕೊಯ್ಲು ಸಮಯ! Harvest Time!"
                else "Harvest Time!",
                if (isKannada) "ನಿಮ್ಮ ರೇಷ್ಮೆ ಬ್ಯಾಚ್ ಸಿದ್ಧವಾಗಿದೆ — ನೂಲು ತಯಾರಿ ಮಾಡಿ!"
                else "Your silkworm batch is ready — prepare the spinning trays now!"
            )
            true
        }

        // Observe active batches from Room DB
        repo.getActiveBatches().observe(this) { batches ->
            if (batches.isEmpty()) {
                binding.emptyState.visibility = View.VISIBLE
                binding.activeBatchCard.visibility = View.GONE
            } else {
                binding.emptyState.visibility = View.GONE
                binding.activeBatchCard.visibility = View.VISIBLE

                val batch = batches.first()
                binding.tvBatchBreed.text = batch.breed
                binding.tvInstar.text = if (isKannada)
                    "ಇನ್ಸ್ಟಾರ್ ${batch.currentInstar}"
                else
                    "Instar ${batch.currentInstar}"
                val days = InstarEngine.getDaysPassed(batch.startDate)
                binding.tvDays.text = if (isKannada)
                    "ದಿನ $days / 30"
                else
                    "Day $days of 30"

                binding.btnLogClimate.setOnClickListener {
                    startActivity(
                        Intent(this, ClimateEntryActivity::class.java).apply {
                            putExtra("BATCH_ID", batch.id)
                            putExtra("INSTAR", batch.currentInstar)
                            putExtra("LANGUAGE", if (isKannada) "Kannada" else "English")
                        }
                    )
                }

                if (InstarEngine.isHarvestTime(batch.startDate)) {
                    binding.tvHarvestAlert.visibility = View.VISIBLE
                    binding.tvHarvestAlert.text = if (isKannada)
                        "ಕೊಯ್ಲು ಸಮಯ! ನೂಲು ತಟ್ಟೆ ತಯಾರಿ ಮಾಡಿ!"
                    else
                        "Harvest Time! Prepare the spinning trays!"
                }
            }
        }
    }

    private fun updateLanguage() {
        if (isKannada) {
            binding.tvAppTitle.text = "ರೇಷ್ಮೆ ನಮ್ಮ ಪ್ರೈಡ್"
            binding.btnLanguage.text = "ಕನ್ನಡ"
            binding.btnCreateBatch.text = "+ ಹೊಸ ಬ್ಯಾಚ್ / NEW BATCH"
            binding.btnHistory.text = "ಇತಿಹಾಸ / HISTORY"
            binding.btnLogClimate.text = "ಹವಾಮಾನ ದಾಖಲಿಸಿ / LOG CLIMATE"
            binding.tvEmptyTitle.text = "ಮೊದಲ ಬ್ಯಾಚ್ ಪ್ರಾರಂಭಿಸಿ!"
            binding.tvEmptySub.text = "Start your first batch!"
        } else {
            binding.tvAppTitle.text = "Reshme Namma Pride"
            binding.btnLanguage.text = "English"
            binding.btnCreateBatch.text = "+ NEW BATCH"
            binding.btnHistory.text = "HISTORY"
            binding.btnLogClimate.text = "LOG CLIMATE"
            binding.tvEmptyTitle.text = "Start your first batch!"
            binding.tvEmptySub.text = "ಮೊದಲ ಬ್ಯಾಚ್ ಪ್ರಾರಂಭಿಸಿ!"
        }
    }
}