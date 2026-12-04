package com.example.sobrazero.ui.auth

import android.os.Bundle
import android.view.View
import android.view.animation.PathInterpolator
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.R
import com.example.sobrazero.data.repository.AuthStatus
import com.example.sobrazero.databinding.FragmentRegisterBinding

/** Ecrã Criar conta */
class RegisterFragment : Fragment(R.layout.fragment_register) {

    private val viewModel: AuthViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentRegisterBinding.bind(view)

        slideUp(binding.tvTitle, 0)
        slideUp(binding.formCard, 50)
        slideUp(binding.rowBars, 50)
        slideUp(binding.rowRules, 50)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.tvGoLogin.setOnClickListener {
            findNavController().navigate(R.id.action_register_to_login)
        }

        // sempre que um campo muda, atualiza as regras e o botão
        binding.etName.doAfterTextChanged { updateForm(binding) }
        binding.etEmail.doAfterTextChanged { updateForm(binding) }
        binding.etPassword.doAfterTextChanged { updateForm(binding) }
        binding.etConfirm.doAfterTextChanged { updateForm(binding) }

        binding.btnRegister.setOnClickListener {
            binding.tvError.isVisible = false
            val name = binding.etName.text.toString()
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            viewModel.register(name, email, password)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progress.isVisible = loading
            updateForm(binding)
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

    // ativa o botão quando estiver tudo certo e vai mostrando as regras cumpridas
    private fun updateForm(binding: FragmentRegisterBinding) {
        val name = binding.etName.text.toString()
        val email = binding.etEmail.text.toString()
        val password = binding.etPassword.text.toString()
        val confirm = binding.etConfirm.text.toString()

        showRule(binding.tvRuleLength, binding.segLength, viewModel.hasMinLength(password))
        showRule(binding.tvRuleMatch, binding.segMatch, viewModel.passwordsMatch(password, confirm))

        val loading = viewModel.isLoading.value == true
        binding.btnRegister.isEnabled = viewModel.canRegister(name, email, password, confirm) && !loading
    }

    private fun showRule(view: TextView, bar: View, ok: Boolean) {
        if (ok) {
            view.setTextColor(requireContext().getColor(R.color.sz_green_dark))
            view.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_rule_done, 0, 0, 0)
            bar.setBackgroundColor(requireContext().getColor(R.color.sz_green_dark))
        } else {
            view.setTextColor(requireContext().getColor(R.color.sz_text_secondary))
            view.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_rule_pending, 0, 0, 0)
            bar.setBackgroundColor(requireContext().getColor(R.color.sz_track))
        }
    }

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