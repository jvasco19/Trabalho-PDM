package com.example.sobrazero.ui.auth

import android.os.Bundle
import android.view.View
import android.view.animation.PathInterpolator
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.R
import com.example.sobrazero.data.repository.AuthStatus
import com.example.sobrazero.databinding.FragmentLoginBinding
import com.example.sobrazero.databinding.SheetResetPasswordBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

/** Ecrã Entrar */
class LoginFragment : Fragment(R.layout.fragment_login) {

    private val viewModel: AuthViewModel by viewModels()

    private var resetSheet: BottomSheetDialog? = null
    private var resetBinding: SheetResetPasswordBinding? = null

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

        binding.tvForgotPassword.setOnClickListener {
            showResetSheet(binding.etEmail.text.toString())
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

            val sheetBinding = resetBinding
            if (sheetBinding != null)
                sheetBinding.btnSend.isEnabled = !loading
        }

        viewModel.status.observe(viewLifecycleOwner) { status ->
            if (status == AuthStatus.SUCCESS) {
                goToHome()
            } else if (status != null) {
                binding.tvError.text = getString(authErrorMessage(status))
                binding.tvError.isVisible = true
            }
        }

        viewModel.resetStatus.observe(viewLifecycleOwner) { status ->
            if (status != null) {
                if (status == AuthStatus.SUCCESS) {
                    Toast.makeText(requireContext(), R.string.msg_reset_sent, Toast.LENGTH_LONG).show()
                    val sheet = resetSheet
                    if (sheet != null) {
                        sheet.dismiss()
                    }
                } else {
                    val sheetBinding = resetBinding
                    if (sheetBinding != null) {
                        sheetBinding.layoutResetEmail.error = getString(authErrorMessage(status))
                    }
                }
                viewModel.clearResetStatus()
            }
        }
    }

    // ao sair do ecrã (ou rodar)
    override fun onDestroyView() {
        super.onDestroyView()
        val sheet = resetSheet
        if (sheet != null) {
            sheet.dismiss()
        }
    }

    private fun showResetSheet(email: String) {
        val sheetBinding = SheetResetPasswordBinding.inflate(layoutInflater)
        sheetBinding.etResetEmail.setText(email)

        // O erro desaparece quando se volta a escrever
        sheetBinding.etResetEmail.doAfterTextChanged {
            sheetBinding.layoutResetEmail.error = null
        }

        val sheet = BottomSheetDialog(requireContext(), R.style.ThemeOverlay_SobraZero_Sheet)
        sheet.setContentView(sheetBinding.root)

        sheetBinding.btnCancel.setOnClickListener {
            sheet.dismiss()
        }

        sheetBinding.btnSend.setOnClickListener {
            val typed = sheetBinding.etResetEmail.text.toString()
            if (typed.isBlank()) {
                sheetBinding.layoutResetEmail.error = getString(R.string.msg_email_empty)
            } else {
                viewModel.sendPasswordReset(typed)
            }
        }

        sheet.setOnDismissListener {
            resetSheet = null
            resetBinding = null
        }

        sheet.show()
        resetSheet = sheet
        resetBinding = sheetBinding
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