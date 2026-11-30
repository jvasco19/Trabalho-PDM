package com.example.sobrazero.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.MainActivity
import com.example.sobrazero.R
import com.example.sobrazero.databinding.FragmentProfileBinding

/** Conta do utilizador */
class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private val viewModel: ProfileViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentProfileBinding.bind(view)

        // nome e email de quem tem sessão
        val user = viewModel.currentUser()
        if (user != null) {
            binding.tvName.text = user.name
            binding.tvEmail.text = user.email
        }

        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }

        // terminar sessão
        binding.btnLogout.setOnClickListener {
            viewModel.logout()
            restartApp()
        }
    }

    private fun restartApp() {
        val intent = Intent(requireContext(), MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}