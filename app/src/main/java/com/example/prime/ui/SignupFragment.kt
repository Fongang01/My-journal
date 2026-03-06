package com.example.prime.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.prime.R
import com.example.prime.databinding.FragmentSignupBinding

class SignupFragment : Fragment() {

    private var _binding: FragmentSignupBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSignup.setOnClickListener {
            val name = binding.etFullName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (name.isNotEmpty() && email.isNotEmpty() && password.length >= 4) {
                if (!password.all { it.isLetterOrDigit() }) {
                    Toast.makeText(requireContext(), "Password must be alphanumeric", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Save user info and credentials
                val sharedPref = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                with(sharedPref.edit()) {
                    putString("user_name", name)
                    putString("user_email", email)
                    // In a real app, never store passwords in plain text!
                    putString("password_$email", password) 
                    apply()
                }

                Toast.makeText(requireContext(), "Account created successfully", Toast.LENGTH_SHORT).show()
                // Auto login after signup
                with(sharedPref.edit()) {
                    putString("current_user_email", email)
                    putBoolean("is_logged_in", true)
                    apply()
                }
                findNavController().navigate(R.id.action_signupFragment_to_mainContainer)
            } else {
                Toast.makeText(requireContext(), "Please fill all fields (Password min 4 chars)", Toast.LENGTH_SHORT).show()
            }
        }

        binding.tvLogin.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
