package com.example.prime.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.example.prime.R
import com.example.prime.data.DiaryEntry
import com.example.prime.databinding.FragmentWriteBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WriteFragment : Fragment() {

    private var _binding: FragmentWriteBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DiaryViewModel by viewModels()
    private var currentEntryId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentEntryId = arguments?.getInt("entryId", -1) ?: -1

        if (currentEntryId != -1) {
            viewLifecycleOwner.lifecycleScope.launch {
                val entry = withContext(Dispatchers.IO) {
                    viewModel.getEntryById(currentEntryId)
                }
                entry?.let {
                    binding.etTitle.setText(it.title)
                    binding.etContent.setText(it.content)
                    when (it.mood) {
                        "😊" -> binding.rbHappy.isChecked = true
                        "😢" -> binding.rbSad.isChecked = true
                        "😠" -> binding.rbAngry.isChecked = true
                        "😴" -> binding.rbTired.isChecked = true
                        "🤩" -> binding.rbExcited.isChecked = true
                    }
                }
            }
        }

        // Floating animation for selected mood
        binding.rgMood.setOnCheckedChangeListener { group, checkedId ->
            val radioButton = group.findViewById<RadioButton>(checkedId)
            if (radioButton != null && radioButton.isPressed) {
                val emoji = radioButton.text.toString()
                showFloatingEmoji(emoji, radioButton)
            }
        }

        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString()
            val content = binding.etContent.text.toString()
            val mood = when (binding.rgMood.checkedRadioButtonId) {
                R.id.rbHappy -> "😊"
                R.id.rbSad -> "😢"
                R.id.rbAngry -> "😠"
                R.id.rbTired -> "😴"
                R.id.rbExcited -> "🤩"
                else -> null
            }

            if (title.isBlank() || content.isBlank()) {
                Toast.makeText(requireContext(), "Please enter title and content", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val entry = DiaryEntry(
                id = if (currentEntryId == -1) 0 else currentEntryId,
                title = title,
                content = content,
                timestamp = System.currentTimeMillis(),
                mood = mood
            )

            if (currentEntryId == -1) {
                viewModel.insert(entry)
            } else {
                viewModel.update(entry)
            }

            Toast.makeText(requireContext(), "Entry saved", Toast.LENGTH_SHORT).show()
            
            binding.etTitle.text?.clear()
            binding.etContent.text?.clear()
            binding.rgMood.clearCheck()
            
            requireActivity().findViewById<ViewPager2>(R.id.viewPager)?.currentItem = 0
        }
    }

    private fun showFloatingEmoji(emoji: String, anchorView: View) {
        val floatingEmoji = TextView(requireContext()).apply {
            text = emoji
            textSize = 40f
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val root = binding.writeRoot
        root.addView(floatingEmoji)

        // Get location of the clicked radio button
        val location = IntArray(2)
        anchorView.getLocationOnScreen(location)
        
        // Convert screen coordinates to root view coordinates
        val rootLocation = IntArray(2)
        root.getLocationOnScreen(rootLocation)
        
        val x = location[0] - rootLocation[0] + (anchorView.width / 4).toFloat()
        val y = location[1] - rootLocation[1].toFloat()

        floatingEmoji.x = x
        floatingEmoji.y = y

        // Animate floating up and fading out
        floatingEmoji.animate()
            .translationY(y - 300f)
            .alpha(0f)
            .setDuration(1000)
            .setInterpolator(AccelerateInterpolator())
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    root.removeView(floatingEmoji)
                }
            })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
