package com.example.prime.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.prime.databinding.ActivityEntryListBinding

class EntryListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEntryListBinding
    private val viewModel: DiaryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEntryListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = DiaryAdapter { entry ->
            val intent = Intent(this, WriteEntryActivity::class.java).apply {
                putExtra("entryId", entry.id)
            }
            startActivity(intent)
        }

        binding.rvEntries.apply {
            this.adapter = adapter
            layoutManager = LinearLayoutManager(this@EntryListActivity)
        }

        viewModel.allEntries.observe(this) { entries ->
            adapter.submitList(entries)
        }

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, WriteEntryActivity::class.java))
        }

        binding.toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                // You could add a settings icon to toolbar menu if desired
                else -> false
            }
        }
    }
}
