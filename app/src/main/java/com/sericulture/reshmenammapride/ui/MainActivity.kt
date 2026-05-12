package com.sericulture.reshmenammapride.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.sericulture.reshmenammapride.data.Repository
import com.sericulture.reshmenammapride.databinding.ActivityMainBinding
import com.sericulture.reshmenammapride.logic.InstarEngine
import com.sericulture.reshmenammapride.ui.batch.CreateBatchActivity
import com.sericulture.reshmenammapride.ui.climate.ClimateEntryActivity
import com.sericulture.reshmenammapride.ui.history.HistoryActivity
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var repo: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        repo = Repository(this)

        // Load saved language preference
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        var isKannada = prefs.getString("language", "Kannada") == "Kannada"

        // Set initial button text
        binding.btnLanguage.text = if (isKannada) "ಕನ್ನಡ" else "English"

        // Language toggle — saves to SharedPreferences ✅
        binding.btnLanguage.setOnClickListener {
            isKannada = !isKannada
            val language = if (isKannada) "Kannada" else "English"
            binding.btnLanguage.text = if (isKannada) "ಕನ್ನಡ" else "English"

            // Save language preference
            prefs.edit().putString("language", language).apply()
        }

        binding.btnCreateBatch.setOnClickListener {
            startActivity(Intent(this, CreateBatchActivity::class.java))
        }
        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        repo.getActiveBatches().observe(this) { batches ->
            if (batches.isEmpty()) {
                binding.emptyState.visibility = View.VISIBLE
                binding.activeBatchCard.visibility = View.GONE
            } else {
                binding.emptyState.visibility = View.GONE
                binding.activeBatchCard.visibility = View.VISIBLE
                val batch = batches.first()
                binding.tvBatchBreed.text = batch.breed
                binding.tvInstar.text = "Instar ${batch.currentInstar}"
                val days = InstarEngine.getDaysPassed(batch.startDate)
                binding.tvDays.text = "Day $days of 30"

                binding.btnLogClimate.setOnClickListener {
                    startActivity(Intent(this, ClimateEntryActivity::class.java).apply {
                        putExtra("BATCH_ID", batch.id)
                        putExtra("INSTAR", batch.currentInstar)
                    })
                }

                if (InstarEngine.isHarvestTime(batch.startDate)) {
                    binding.tvHarvestAlert.visibility = View.VISIBLE
                }
            }
        }
    }
}