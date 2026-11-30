package com.example.sobrazero.ui.profile

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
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
            val options = NavOptions.Builder()
                .setPopUpTo(R.id.nav_graph, true)
                .build()
            findNavController().navigate(R.id.welcomeFragment, null, options)
        }
    }
}