package com.sericulture.reshmenammapride.ui.batch

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.sericulture.reshmenammapride.data.Repository
import com.sericulture.reshmenammapride.data.model.Batch
import com.sericulture.reshmenammapride.databinding.ActivityCreateBatchBinding
import kotlinx.coroutines.launch

class CreateBatchActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreateBatchBinding
    private lateinit var repo: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateBatchBinding.inflate(layoutInflater)
        setContentView(binding.root)
        repo = Repository(this)

        binding.btnSave.setOnClickListener {
            val breed = if (binding.rbBivoltine.isChecked) "Bivoltine" else "Multivoltine"
            val instar = binding.spinnerInstar.selectedItemPosition + 1
            lifecycleScope.launch {
                repo.insertBatch(Batch(breed = breed, currentInstar = instar))
                Toast.makeText(this@CreateBatchActivity, "Batch created!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}