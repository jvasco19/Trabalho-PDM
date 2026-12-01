package com.example.sobrazero.ui.auth

import android.os.Bundle
import android.view.View
import android.view.animation.PathInterpolator
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.R
import com.example.sobrazero.databinding.FragmentWelcomeBinding

class WelcomeFragment : Fragment(R.layout.fragment_welcome) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentWelcomeBinding.bind(view)

        // animacao de entrada
        fadeIn(binding.ivHero)
        slideUp(binding.tvBrand, 100)
        slideUp(binding.tvTitle, 100)
        slideUp(binding.btnCreateAccount, 200)
        slideUp(binding.btnLogin, 200)

        binding.btnCreateAccount.setOnClickListener {
            findNavController().navigate(R.id.action_welcome_to_register)
        }

        binding.btnLogin.setOnClickListener {
            findNavController().navigate(R.id.action_welcome_to_login)
        }
    }

    private fun fadeIn(view: View) {
        view.alpha = 0f
        view.animate()
            .alpha(1f)
            .setDuration(250)
    }

    // sobe 16dp enquanto aparece
    private fun slideUp(view: View, delay: Long) {
        view.alpha = 0f
        view.translationY = 16 * resources.displayMetrics.density
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(delay)
            .setDuration(550)
            .setInterpolator(PathInterpolator(0.2f, 0.8f, 0.2f, 1f))
    }
}
