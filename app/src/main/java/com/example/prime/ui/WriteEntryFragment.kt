package com.example.prime.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.prime.R
import com.example.prime.data.DiaryEntry
import com.example.prime.databinding.FragmentWriteEntryBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WriteEntryFragment : Fragment() {

    private var _binding: FragmentWriteEntryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DiaryViewModel by viewModels()
    private var currentEntryId: Int = -1
    private var currentEntry: DiaryEntry? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWriteEntryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentEntryId = arguments?.getInt("entryId", -1) ?: -1

        if (currentEntryId != -1) {
            binding.tvWriteTitle.text = "Edit Entry"
            binding.btnDelete.visibility = View.VISIBLE
            viewLifecycleOwner.lifecycleScope.launch {
                currentEntry = withContext(Dispatchers.IO) {
                    viewModel.getEntryById(currentEntryId)
                }
                currentEntry?.let {
                    binding.etTitle.setText(it.title)
                    binding.etContent.setText(it.content)
                    when (it.mood) {
                        "😊" -> binding.rbHappy.isChecked = true
                        "😐" -> binding.rbNeutral.isChecked = true
                        "😢" -> binding.rbSad.isChecked = true
                        "😠" -> binding.rbAngry.isChecked = true
                        "😴" -> binding.rbTired.isChecked = true
                        "🤩" -> binding.rbExcited.isChecked = true
                    }
                }
            }
        } else {
            binding.tvWriteTitle.text = "New Entry"
            binding.btnDelete.visibility = View.GONE
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }

        // Auto-add emoji to title when selected
        binding.rgMood.setOnCheckedChangeListener { _, checkedId ->
            val emoji = when (checkedId) {
                R.id.rbHappy -> "😊"
                R.id.rbNeutral -> "😐"
                R.id.rbSad -> "😢"
                R.id.rbAngry -> "😠"
                R.id.rbTired -> "😴"
                R.id.rbExcited -> "🤩"
                else -> ""
            }
            if (emoji.isNotEmpty()) {
                val currentTitle = binding.etTitle.text.toString().trim()
                // Avoid adding the same emoji multiple times if user clicks repeatedly
                if (!currentTitle.endsWith(emoji)) {
                    binding.etTitle.setText("$currentTitle $emoji".trim())
                    // Move cursor to end
                    binding.etTitle.setSelection(binding.etTitle.text?.length ?: 0)
                }
            }
        }

        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString()
            val content = binding.etContent.text.toString()
            val mood = when (binding.rgMood.checkedRadioButtonId) {
                R.id.rbHappy -> "😊"
                R.id.rbNeutral -> "😐"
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
            findNavController().popBackStack()
        }
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Entry")
            .setMessage("Are you sure you want to delete this diary entry?")
            .setPositiveButton("Delete") { _, _ ->
                currentEntry?.let {
                    viewModel.delete(it)
                    Toast.makeText(requireContext(), "Entry deleted", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
