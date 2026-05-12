package com.sericulture.reshmenammapride.ui.history

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.sericulture.reshmenammapride.data.Repository
import com.sericulture.reshmenammapride.databinding.ActivityHistoryBinding
import java.text.SimpleDateFormat
import java.util.*

class HistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHistoryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val repo = Repository(this)
        val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        repo.getAllBatches().observe(this) { batches ->
            binding.container.removeAllViews()
            batches.forEach { batch ->
                val tv = TextView(this).apply {
                    text = "🪱 ${batch.breed} | Instar ${batch.currentInstar} | Started: ${fmt.format(Date(batch.startDate))} | ${if (batch.isArchived) "Archived ✓" else "Active"}"
                    textSize = 15f
                    setPadding(16, 16, 16, 16)
                    setBackgroundColor(if (batch.isArchived) 0xFFE1F5EE.toInt() else 0xFFFFFFFF.toInt())
                }
                binding.container.addView(tv)
            }
        }
    }
}