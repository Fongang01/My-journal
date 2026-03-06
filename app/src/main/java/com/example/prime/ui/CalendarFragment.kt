package com.example.prime.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.prime.R
import com.example.prime.databinding.FragmentCalendarBinding
import java.text.SimpleDateFormat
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
        
        binding.rvDateEntries.apply {
            this.adapter = adapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val calendar = Calendar.getInstance()
            calendar.set(year, month, dayOfMonth, 0, 0, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val timestamp = calendar.timeInMillis
            
            updateEntriesForDate(timestamp, adapter)
        }

        // Initialize with today's entries
        val today = Calendar.getInstance()
        today.set(Calendar.HOUR_OF_DAY, 0)
        today.set(Calendar.MINUTE, 0)
        today.set(Calendar.SECOND, 0)
        today.set(Calendar.MILLISECOND, 0)
        
        updateEntriesForDate(today.timeInMillis, adapter)
        binding.calendarView.date = today.timeInMillis
    }

    private fun updateEntriesForDate(timestamp: Long, adapter: EntryAdapter) {
        val dateFormat = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
        binding.tvDateSelected.text = "Entries for ${dateFormat.format(Date(timestamp))}"
        
        // Remove previous observers to prevent duplicate updates
        viewModel.getEntriesForDate(timestamp).removeObservers(viewLifecycleOwner)
        
        viewModel.getEntriesForDate(timestamp).observe(viewLifecycleOwner) { entries ->
            adapter.submitList(entries)
            if (entries.isNullOrEmpty()) {
                binding.tvNoEntries.visibility = View.VISIBLE
                binding.rvDateEntries.visibility = View.GONE
            } else {
                binding.tvNoEntries.visibility = View.GONE
                binding.rvDateEntries.visibility = View.VISIBLE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
