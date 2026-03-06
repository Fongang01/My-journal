package com.example.prime.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.prime.databinding.ActivityMoodTrackerBinding

class MoodTrackerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMoodTrackerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMoodTrackerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnHappy.setOnClickListener { onMoodSelected("Happy 😊") }
        binding.btnSad.setOnClickListener { onMoodSelected("Sad 😢") }
        binding.btnAngry.setOnClickListener { onMoodSelected("Angry 😠") }
        binding.btnTired.setOnClickListener { onMoodSelected("Tired 😴") }
        binding.btnExcited.setOnClickListener { onMoodSelected("Excited 🤩") }
    }

    private fun onMoodSelected(mood: String) {
        Toast.makeText(this, "Feeling $mood today!", Toast.LENGTH_SHORT).show()
        // In a real app, you might save this or pass it back to WriteEntryActivity
        finish()
    }
}
