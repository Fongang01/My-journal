package com.example.prime

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.navigation.fragment.NavHostFragment
import com.example.prime.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Ensure theme is set correctly if not already handled by DiaryApplication
        if (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_UNSPECIFIED) {
            val sharedPref = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            val isDarkMode = sharedPref.getBoolean("is_dark_mode", false)
            val mode = if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            AppCompatDelegate.setDefaultNightMode(mode)
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Check login status and adjust start destination dynamically
        val sharedPref = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val isLoggedIn = sharedPref.getBoolean("is_logged_in", false)

        val navGraph = navController.navInflater.inflate(R.navigation.nav_graph)
        if (isLoggedIn) {
            navGraph.setStartDestination(R.id.mainContainerFragment)
        } else {
            navGraph.setStartDestination(R.id.loginFragment)
        }

        // IMPORTANT: Only set the graph if it's the first time onCreate is called.
        // If savedInstanceState is not null, the NavController will restore its own state
        // (including the current fragment and the ViewPager's page), preventing
        // the app from resetting to the Home screen on theme change.
        if (savedInstanceState == null) {
            navController.graph = navGraph
        }
    }
}
