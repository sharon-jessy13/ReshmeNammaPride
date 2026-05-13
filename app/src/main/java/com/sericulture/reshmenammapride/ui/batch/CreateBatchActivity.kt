package com.sericulture.reshmenammapride.ui.batch

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.sericulture.reshmenammapride.data.Repository
import com.sericulture.reshmenammapride.data.model.Batch
import com.sericulture.reshmenammapride.databinding.ActivityCreateBatchBinding
import com.sericulture.reshmenammapride.notification.NotificationHelper
import kotlinx.coroutines.launch

class CreateBatchActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreateBatchBinding
    private lateinit var repo: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateBatchBinding.inflate(layoutInflater)
        setContentView(binding.root)
        repo = Repository(this)

        // Set up instar spinner
        val instarOptions = listOf(
            "Instar 1 (Days 1-3)",
            "Instar 2 (Days 4-6)",
            "Instar 3 (Days 7-10)",
            "Instar 4 (Days 11-14)",
            "Instar 5 (Days 15-24)"
        )
        val adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_item, instarOptions)
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerInstar.adapter = adapter

        binding.btnSave.setOnClickListener {
            val breed = if (binding.rbBivoltine.isChecked) "Bivoltine"
            else "Multivoltine"
            val instar = binding.spinnerInstar.selectedItemPosition + 1
            val startDate = System.currentTimeMillis()

            lifecycleScope.launch {
                // Save batch to Room DB
                repo.insertBatch(Batch(
                    breed = breed,
                    currentInstar = instar,
                    startDate = startDate
                ))

                // SC-05: Schedule harvest notification for day 28
                NotificationHelper.scheduleHarvestReminder(
                    this@CreateBatchActivity,
                    startDate
                )

                // FR-06: Schedule Instar progression reminder for 3 days
                NotificationHelper.scheduleInstarReminder(
                    this@CreateBatchActivity,
                    instar
                )

                Toast.makeText(
                    this@CreateBatchActivity,
                    "✅ Batch created! Harvest reminder set for day 28.",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
        }
    }
}