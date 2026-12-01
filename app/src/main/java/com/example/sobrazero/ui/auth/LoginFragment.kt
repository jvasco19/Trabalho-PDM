package com.example.sobrazero.ui.auth

import android.os.Bundle
import android.view.View
import android.view.animation.PathInterpolator
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.R
import com.example.sobrazero.data.repository.AuthStatus
import com.example.sobrazero.databinding.FragmentLoginBinding

/** Ecrã Entrar */
class LoginFragment : Fragment(R.layout.fragment_login) {

    private val viewModel: AuthViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentLoginBinding.bind(view)

        // primeiro o título 50ms depois os campos e o link
        slideUp(binding.tvTitle, 0)
        slideUp(binding.formCard, 50)
        slideUp(binding.tvForgotPassword, 50)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.tvGoRegister.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }

        // sempre que um campo muda, vê se o botão pode ficar ativo
        binding.etEmail.doAfterTextChanged {
            updateButton(binding)
        }

        binding.etPassword.doAfterTextChanged {
            updateButton(binding)
        }

        binding.btnLogin.setOnClickListener {
            binding.tvError.isVisible = false
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            viewModel.login(email, password)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progress.isVisible = loading
            updateButton(binding)
        }

        viewModel.status.observe(viewLifecycleOwner) { status ->
            if (status == AuthStatus.SUCCESS) {
                goToHome()
            } else if (status != null) {
                binding.tvError.text = getString(authErrorMessage(status))
                binding.tvError.isVisible = true
            }
        }
    }

    // o botão só fica ativo com os dois campos preenchidos
    private fun updateButton(binding: FragmentLoginBinding) {
        val email = binding.etEmail.text.toString()
        val password = binding.etPassword.text.toString()
        val loading = viewModel.isLoading.value == true
        binding.btnLogin.isEnabled = email.isNotBlank() && password.isNotEmpty() && !loading
    }

    // a view começa invisível e sobe até ao sítio enquanto aparece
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

    private fun goToHome() {
        val options = NavOptions.Builder()
            .setPopUpTo(R.id.nav_graph, true)
            .build()
        findNavController().navigate(R.id.homeFragment, null, options)
    }
}