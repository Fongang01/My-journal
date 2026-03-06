package com.example.prime.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.prime.databinding.FragmentMoodTrackerBinding

class MoodTrackerFragment : Fragment() {

    private var _binding: FragmentMoodTrackerBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DiaryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodTrackerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.allEntries.observe(viewLifecycleOwner) { entries ->
            val total = entries.size
            if (total == 0) {
                binding.tvMoodStats.text = "No entries yet. Start writing to track your mood!"
                return@observe
            }

            val happyCount = entries.count { it.mood == "😊" }
            val neutralCount = entries.count { it.mood == "😐" }
            val sadCount = entries.count { it.mood == "😢" }

            binding.pbHappy.progress = (happyCount * 100) / total
            binding.pbNeutral.progress = (neutralCount * 100) / total
            binding.pbSad.progress = (sadCount * 100) / total

            binding.tvMoodStats.text = "Based on $total entries, you've been mostly ${
                when {
                    happyCount >= neutralCount && happyCount >= sadCount -> "Happy! 😊"
                    neutralCount >= happyCount && neutralCount >= sadCount -> "Neutral. 😐"
                    else -> "Sad. 😢"
                }
            }"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
