package com.sericulture.reshmenammapride.ui.history

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.sericulture.reshmenammapride.data.Repository
import com.sericulture.reshmenammapride.databinding.ActivityHistoryBinding
import com.sericulture.reshmenammapride.logic.InstarEngine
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

            if (batches.isEmpty()) {
                val empty = TextView(this).apply {
                    text = "ಯಾವುದೇ ಬ್ಯಾಚ್ ಇಲ್ಲ\nNo batches found"
                    textSize = 16f
                    setTextColor(Color.parseColor("#888888"))
                    gravity = Gravity.CENTER
                    setPadding(0, 60, 0, 0)
                }
                binding.container.addView(empty)
                return@observe
            }

            batches.forEach { batch ->
                val daysPassed = InstarEngine.getDaysPassed(batch.startDate)
                val daysRemaining = (28 - daysPassed).coerceAtLeast(0)

                // ── Outer card ──────────────────────────────
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(16, 16, 16, 16)
                    val margin = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { setMargins(0, 0, 0, 12) }
                    layoutParams = margin
                    setBackgroundColor(Color.WHITE)
                    // Left border color based on status
                    val borderColor = when {
                        batch.isArchived -> Color.parseColor("#888888")
                        daysRemaining == 0 -> Color.parseColor("#22C55E")
                        daysRemaining <= 5 -> Color.parseColor("#F97316")
                        else -> Color.parseColor("#1D9E75")
                    }
                    background = android.graphics.drawable.GradientDrawable().apply {
                        setColor(Color.WHITE)
                        cornerRadius = 12f
                    }
                    elevation = 2f
                }

                // ── Breed + Instar ──────────────────────────
                val tvBreed = TextView(this).apply {
                    text = buildString {
                        append(if (batch.isArchived) "📦" else "🌱")
                        append(" ${batch.breed} — Instar ${batch.currentInstar}")
                        append(if (batch.isArchived) " — Archived" else " — Active")
                    }
                    textSize = 14f
                    setTextColor(Color.parseColor("#1D3A2A"))
                    setTypeface(null, android.graphics.Typeface.BOLD)
                }
                card.addView(tvBreed)

                // ── Start date + day passed ──────────────────
                val tvDate = TextView(this).apply {
                    text = "Started: ${fmt.format(Date(batch.startDate))} · Day $daysPassed of 30"
                    textSize = 12f
                    setTextColor(Color.parseColor("#888888"))
                    setPadding(0, 4, 0, 8)
                }
                card.addView(tvDate)

                if (!batch.isArchived) {
                    // ── Days remaining text ──────────────────
                    val tvRemaining = TextView(this).apply {
                        text = when {
                            daysRemaining == 0 ->
                                "🎉 ಕೊಯ್ಲು ಸಮಯ! Harvest Time!"
                            daysRemaining <= 5 ->
                                "⚠ Only $daysRemaining days to harvest!"
                            else ->
                                "$daysRemaining days to harvest"
                        }
                        textSize = 13f
                        setTextColor(when {
                            daysRemaining == 0 -> Color.parseColor("#0F6E56")
                            daysRemaining <= 5 -> Color.parseColor("#EF4444")
                            else -> Color.parseColor("#B45309")
                        })
                        setTypeface(null, android.graphics.Typeface.BOLD)
                        setPadding(0, 0, 0, 6)
                    }
                    card.addView(tvRemaining)

                    // ── Progress bar ─────────────────────────
                    val progressBar = ProgressBar(
                        this, null,
                        android.R.attr.progressBarStyleHorizontal
                    ).apply {
                        max = 28
                        progress = daysPassed.coerceAtMost(28)
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, 20
                        )
                        progressTintList = android.content.res.ColorStateList.valueOf(
                            when {
                                daysRemaining == 0 -> Color.parseColor("#22C55E")
                                daysRemaining <= 5 -> Color.parseColor("#F97316")
                                else -> Color.parseColor("#1D9E75")
                            }
                        )
                    }
                    card.addView(progressBar)

                } else {
                    // Archived batch
                    val tvDone = TextView(this).apply {
                        text = "✓ Batch completed · Yield: ${batch.yieldKg} kg"
                        textSize = 12f
                        setTextColor(Color.parseColor("#888888"))
                    }
                    card.addView(tvDone)
                }

                binding.container.addView(card)
            }
        }
    }
}