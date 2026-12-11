package com.example.sobrazero.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.MainActivity
import com.example.sobrazero.R
import com.example.sobrazero.data.local.ThemeSettings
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
            binding.tvAvatar.text = initials(user.name)
        }

        showThemeChoice(binding, ThemeSettings.load(requireContext()))

        binding.optionLight.setOnClickListener {
            chooseTheme(binding, AppCompatDelegate.MODE_NIGHT_NO)
        }

        binding.optionDark.setOnClickListener {
            chooseTheme(binding, AppCompatDelegate.MODE_NIGHT_YES)
        }

        binding.optionSystem.setOnClickListener {
            chooseTheme(binding, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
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

    private fun chooseTheme(binding: FragmentProfileBinding, mode: Int) {
        ThemeSettings.save(requireContext(), mode)
        showThemeChoice(binding, mode)
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    private fun showThemeChoice(binding: FragmentProfileBinding, mode: Int) {
        val isLight = mode == AppCompatDelegate.MODE_NIGHT_NO
        val isDark = mode == AppCompatDelegate.MODE_NIGHT_YES
        val isSystem = mode == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM

        binding.optionLight.isSelected = isLight
        binding.radioLight.isChecked = isLight

        binding.optionDark.isSelected = isDark
        binding.radioDark.isChecked = isDark

        binding.optionSystem.isSelected = isSystem
        binding.radioSystem.isChecked = isSystem
    }

    private fun initials(name: String): String {
        val words = name.trim().split(" ")
        val firstName = words[0]

        var initials = ""
        if (firstName.isNotEmpty()) {
            initials += firstName[0]
        }
        if (words.size > 1) {
            initials += words[words.size - 1][0]
        }
        return initials.uppercase()
    }

    private fun restartApp() {
        val intent = Intent(requireContext(), MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}