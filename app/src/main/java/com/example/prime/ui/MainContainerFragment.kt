package com.example.prime.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.prime.R
import com.example.prime.databinding.FragmentMainContainerBinding

class MainContainerFragment : Fragment() {

    private var _binding: FragmentMainContainerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainContainerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = MainPagerAdapter(requireActivity())
        binding.viewPager.adapter = adapter

        // Link ViewPager with Bottom Navigation
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                binding.bottomNavigation.menu.getItem(position).isChecked = true
            }
        })

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.homeFragment -> binding.viewPager.currentItem = 0
                R.id.writeFragment -> binding.viewPager.currentItem = 1
                R.id.moodFragment -> binding.viewPager.currentItem = 2
                R.id.calendarFragment -> binding.viewPager.currentItem = 3
                R.id.settingsFragment -> binding.viewPager.currentItem = 4
            }
            true
        }

        // Restore ViewPager position after theme change
        if (savedInstanceState != null) {
            val lastPage = savedInstanceState.getInt("last_page", 0)
            binding.viewPager.post {
                binding.viewPager.setCurrentItem(lastPage, false)
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (_binding != null) {
            outState.putInt("last_page", binding.viewPager.currentItem)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
