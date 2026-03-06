package com.example.prime.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.prime.R
import com.example.prime.databinding.FragmentCalendarBinding
import java.util.*

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DiaryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = EntryAdapter { entry ->
            val bundle = Bundle().apply { putInt("entryId", entry.id) }
            findNavController().navigate(R.id.action_mainContainer_to_writeEntryFragment, bundle)
        }
        binding.rvDateEntries.adapter = adapter

        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val calendar = Calendar.getInstance()
            calendar.set(year, month, dayOfMonth)
            val timestamp = calendar.timeInMillis
            
            viewModel.getEntriesForDate(timestamp).observe(viewLifecycleOwner) { entries ->
                adapter.submitList(entries)
            }
        }

        // Initialize with today's entries
        val today = System.currentTimeMillis()
        viewModel.getEntriesForDate(today).observe(viewLifecycleOwner) { entries ->
            adapter.submitList(entries)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
