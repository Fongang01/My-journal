package com.example.prime.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.prime.databinding.FragmentMoodBinding

class MoodFragment : Fragment() {

    private var _binding: FragmentMoodBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnHappy.setOnClickListener { showMoodEncouragement("Happy 😊", "That's wonderful! Keep spreading that joy!") }
        binding.btnSad.setOnClickListener { showMoodEncouragement("Sad 😢", "It's all right, it will be okay. Sending you a big hug.") }
        binding.btnAngry.setOnClickListener { showMoodEncouragement("Angry 😠", "Take a deep breath. This feeling will pass.") }
        binding.btnTired.setOnClickListener { showMoodEncouragement("Tired 😴", "You've worked hard. Time for some well-deserved rest.") }
        binding.btnExcited.setOnClickListener { showMoodEncouragement("Excited 🤩", "Awesome! Channel that energy into something great!") }
    }

    private fun showMoodEncouragement(mood: String, message: String) {
        Toast.makeText(requireContext(), "$mood: $message", Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
