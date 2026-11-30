package com.example.sobrazero.ui.profile

import androidx.lifecycle.ViewModel
import com.example.sobrazero.data.model.User
import com.example.sobrazero.data.repository.AuthRepository

/** Lógica do ecrã Perfil */
class ProfileViewModel : ViewModel() {

    private val repository = AuthRepository()

    // quem tem sessão iniciada (ou null)
    fun currentUser(): User? {
        return repository.currentUser()
    }

    fun logout() {
        repository.logout()
    }
}