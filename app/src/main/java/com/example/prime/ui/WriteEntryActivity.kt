package com.example.prime.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.prime.data.DiaryEntry
import com.example.prime.databinding.ActivityWriteEntryBinding
import kotlinx.coroutines.launch
import java.util.*

class WriteEntryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWriteEntryBinding
    private val viewModel: DiaryViewModel by viewModels()
    private var entryId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWriteEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        entryId = intent.getIntExtra("entryId", -1)

        if (entryId != -1) {
            binding.toolbar.title = "Edit Entry"
            lifecycleScope.launch {
                viewModel.getEntryById(entryId)?.let { entry ->
                    binding.etTitle.setText(entry.title)
                    binding.etContent.setText(entry.content)
                }
            }
        }

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnSave.setOnClickListener {
            saveEntry()
        }
    }

    private fun saveEntry() {
        val title = binding.etTitle.text.toString()
        val content = binding.etContent.text.toString()

        if (title.isNotEmpty() && content.isNotEmpty()) {
            val entry = DiaryEntry(
                id = if (entryId != -1) entryId else 0,
                title = title,
                content = content,
                timestamp = System.currentTimeMillis()
            )

            lifecycleScope.launch {
                viewModel.insert(entry)
                Toast.makeText(this@WriteEntryActivity, "Entry Saved!", Toast.LENGTH_SHORT).show()
                // Do not finish() or exit, instead just return to previous screen if it was a sub-activity
                // However, since we want to stay in the app, let's just finish the current activity
                // and return to the main one.
                finish()
            }
        } else {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
        }
    }
}
