package com.example.sobrazero.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.MainActivity
import com.example.sobrazero.R
import com.example.sobrazero.data.local.NotificationSettings
import com.example.sobrazero.data.local.RecipeSettings
import com.example.sobrazero.data.local.ThemeSettings
import com.example.sobrazero.data.repository.AuthStatus
import com.example.sobrazero.databinding.DialogChangeNameBinding
import com.example.sobrazero.databinding.DialogChangePasswordBinding
import com.example.sobrazero.databinding.FragmentProfileBinding
import com.example.sobrazero.notifications.ExpiryNotifications
import com.example.sobrazero.ui.auth.authErrorMessage
import com.example.sobrazero.ui.initials
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Conta do utilizador */
class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private val viewModel: ProfileViewModel by viewModels()

    // Dialogos abertos para mostrar erros e fechar no fim
    private var nameDialog: BottomSheetDialog? = null
    private var nameBinding: DialogChangeNameBinding? = null
    private var passwordDialog: BottomSheetDialog? = null
    private var passwordBinding: DialogChangePasswordBinding? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentProfileBinding.bind(view)

        viewModel.user.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                binding.tvName.text = user.name
                binding.tvEmail.text = user.email
                binding.tvAvatar.text = initials(user.name)
            }
        }

        showThemeChoice(binding, ThemeSettings.load(requireContext()))

        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.optionLight.setOnClickListener {
            chooseTheme(binding, AppCompatDelegate.MODE_NIGHT_NO)
        }

        binding.optionDark.setOnClickListener {
            chooseTheme(binding, AppCompatDelegate.MODE_NIGHT_YES)
        }

        binding.optionSystem.setOnClickListener {
            chooseTheme(binding, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }

        binding.switchNotify.isChecked = NotificationSettings.isEnabled(requireContext())
        binding.switchNotify.setOnCheckedChangeListener { _, checked ->
            NotificationSettings.setEnabled(requireContext(), checked)
            if (checked) {
                ExpiryNotifications.schedule(requireContext())
            } else {
                ExpiryNotifications.cancel(requireContext())
            }
        }

        showDays(binding)
        binding.btnDaysMinus.setOnClickListener {
            changeDays(binding, -1)
        }
        binding.btnDaysPlus.setOnClickListener {
            changeDays(binding, 1)
        }

        // Visibilidade das receitas
        showVisibility(binding)
        binding.rowVisibility.setOnClickListener {
            showVisibilityDialog(binding)
        }

        binding.btnChangeName.setOnClickListener {
            showChangeNameDialog()
        }

        binding.btnChangePassword.setOnClickListener {
            showChangePasswordDialog()
        }

        // terminar sessão
        binding.btnLogout.setOnClickListener {
            viewModel.logout()
            restartApp()
        }

        viewModel.nameResult.observe(viewLifecycleOwner) { status ->
            if (status != null) {
                if (status == AuthStatus.SUCCESS) {
                    Toast.makeText(requireContext(), R.string.msg_name_changed, Toast.LENGTH_SHORT).show()
                    val dialog = nameDialog
                    if (dialog != null) {
                        dialog.dismiss()
                    }
                } else {
                    val dialogBinding = nameBinding
                    if (dialogBinding != null) {
                        dialogBinding.layoutNewName.error = getString(authErrorMessage(status))
                    }
                }
                viewModel.clearNameResult()
            }
        }

        viewModel.passwordResult.observe(viewLifecycleOwner) { status ->
            if (status != null) {
                if (status == AuthStatus.SUCCESS) {
                    Toast.makeText(requireContext(), R.string.msg_password_changed, Toast.LENGTH_SHORT).show()
                    val dialog = passwordDialog
                    if (dialog != null) {
                        dialog.dismiss()
                    }
                } else {
                    val dialogBinding = passwordBinding
                    if (dialogBinding != null) {
                        if (status == AuthStatus.WRONG_CREDENTIALS) {
                            dialogBinding.layoutCurrentPassword.error = getString(R.string.msg_wrong_current_password)
                        } else if (status == AuthStatus.WEAK_PASSWORD) {
                            dialogBinding.layoutNewPassword.error = getString(authErrorMessage(status))
                        } else {
                            dialogBinding.layoutCurrentPassword.error = getString(authErrorMessage(status))
                        }
                    }
                }
                viewModel.clearPasswordResult()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            val binding1 = nameBinding
            if (binding1 != null) {
                binding1.btnSave.isEnabled = !loading
            }
            val binding2 = passwordBinding
            if (binding2 != null) {
                binding2.btnSave.isEnabled = !loading
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        val dialog1 = nameDialog
        if (dialog1 != null)
            dialog1.dismiss()

        val dialog2 = passwordDialog
        if (dialog2 != null)
            dialog2.dismiss()
    }

    // Avisos

    private fun changeDays(binding: FragmentProfileBinding, change: Int) {
        var days = NotificationSettings.getDays(requireContext()) + change
        if (days < NotificationSettings.MIN_DAYS)
            days = NotificationSettings.MIN_DAYS
        if (days > NotificationSettings.MAX_DAYS)
            days = NotificationSettings.MAX_DAYS

        NotificationSettings.setDays(requireContext(), days)
        showDays(binding)
    }

    private fun showDays(binding: FragmentProfileBinding) {
        val days = NotificationSettings.getDays(requireContext())
        if (days == 1) {
            binding.tvDays.text = getString(R.string.notify_one_day)
        } else {
            binding.tvDays.text = getString(R.string.days_left, days)
        }
    }

    // Receitas

    private fun showVisibility(binding: FragmentProfileBinding) {
        if (RecipeSettings.isShared(requireContext())) {
            binding.tvVisibility.text = getString(R.string.visibility_public)
        } else {
            binding.tvVisibility.text = getString(R.string.visibility_private)
        }
    }

    // escolher entre publicas e privadas
    private fun showVisibilityDialog(binding: FragmentProfileBinding) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.settings_visibility)
            .setMessage(getString(R.string.visibility_current, binding.tvVisibility.text))
            .setPositiveButton(R.string.visibility_public) { _, _ ->
                chooseVisibility(binding, true)
            }
            .setNegativeButton(R.string.visibility_private) { _, _ ->
                chooseVisibility(binding, false)
            }
            .show()
    }

    // guarda a escolha e muda tambem as receitas ja publicadas
    private fun chooseVisibility(binding: FragmentProfileBinding, shared: Boolean) {
        RecipeSettings.setShared(requireContext(), shared)
        viewModel.setRecipesShared(shared)
        showVisibility(binding)
        if (shared) {
            Toast.makeText(requireContext(), R.string.msg_recipes_now_public, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), R.string.msg_recipes_now_private, Toast.LENGTH_SHORT).show()
        }
    }

    // Conta
    private fun showChangeNameDialog() {
        val dialogBinding = DialogChangeNameBinding.inflate(layoutInflater)
        val user = viewModel.user.value
        if (user != null) {
            dialogBinding.etNewName.setText(user.name)
        }

        // O erro desaparece apos voltar a escrever
        dialogBinding.etNewName.doAfterTextChanged {
            dialogBinding.layoutNewName.error = null
        }

        val dialog = BottomSheetDialog(requireContext(), R.style.ThemeOverlay_SobraZero_Sheet)
        dialog.setContentView(dialogBinding.root)

        dialogBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSave.setOnClickListener {
            val name = dialogBinding.etNewName.text.toString()
            if (viewModel.isValidName(name)) {
                viewModel.changeName(name)
            } else {
                dialogBinding.layoutNewName.error = getString(R.string.msg_name_empty)
            }
        }

        // Quando a janela fecha, esquece-a
        dialog.setOnDismissListener {
            nameDialog = null
            nameBinding = null
        }

        dialog.show()
        nameDialog = dialog
        nameBinding = dialogBinding
    }

    private fun showChangePasswordDialog() {
        val dialogBinding = DialogChangePasswordBinding.inflate(layoutInflater)

        // Cada erro desaparece quando se volta a escrever nesse campo
        dialogBinding.etCurrentPassword.doAfterTextChanged {
            dialogBinding.layoutCurrentPassword.error = null
        }
        dialogBinding.etNewPassword.doAfterTextChanged {
            dialogBinding.layoutNewPassword.error = null
        }
        dialogBinding.etConfirmPassword.doAfterTextChanged {
            dialogBinding.layoutConfirmPassword.error = null
        }

        val dialog = BottomSheetDialog(requireContext(), R.style.ThemeOverlay_SobraZero_Sheet)
        dialog.setContentView(dialogBinding.root)

        dialogBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSave.setOnClickListener {
            val current = dialogBinding.etCurrentPassword.text.toString()
            val newPassword = dialogBinding.etNewPassword.text.toString()
            val confirm = dialogBinding.etConfirmPassword.text.toString()

            // Verifica todos os campos, para mostrar todos os erros de uma vez
            var valid = true
            if (current.isEmpty()) {
                dialogBinding.layoutCurrentPassword.error = getString(R.string.msg_current_password_empty)
                valid = false
            }
            if (!viewModel.hasMinLength(newPassword)) {
                dialogBinding.layoutNewPassword.error = getString(R.string.msg_password_short)
                valid = false
            }
            if (!viewModel.passwordsMatch(newPassword, confirm)) {
                dialogBinding.layoutConfirmPassword.error = getString(R.string.msg_password_mismatch)
                valid = false
            }

            if (valid) {
                viewModel.changePassword(current, newPassword, confirm)
            }
        }

        dialog.setOnDismissListener {
            passwordDialog = null
            passwordBinding = null
        }

        dialog.show()
        passwordDialog = dialog
        passwordBinding = dialogBinding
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

    private fun restartApp() {
        val intent = Intent(requireContext(), MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}