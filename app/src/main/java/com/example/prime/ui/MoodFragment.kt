package com.example.prime.ui

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.prime.databinding.FragmentMoodBinding
import java.util.Locale

class MoodFragment : Fragment(), TextToSpeech.OnInitListener {

    private var _binding: FragmentMoodBinding? = null
    private val binding get() = _binding!!
    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodBinding.inflate(inflater, container, false)
        tts = TextToSpeech(requireContext(), this)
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

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "The Language expressed is not supported!")
            } else {
                isTtsInitialized = true
            }
        } else {
            Log.e("TTS", "Initialization failed!")
        }
    }

    private fun showMoodEncouragement(mood: String, message: String) {
        Toast.makeText(requireContext(), "$mood: $message", Toast.LENGTH_LONG).show()
        if (isTtsInitialized) {
            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (tts != null) {
            tts?.stop()
            tts?.shutdown()
        }
        _binding = null
    }
}
