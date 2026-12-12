package com.example.sobrazero.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sobrazero.data.repository.AuthRepository
import com.example.sobrazero.data.repository.AuthStatus
import kotlinx.coroutines.launch

/** Lógica dos ecrãs Entrar e Criar conta */
class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // resultado do ultimo pedido (null antes do primeiro)
    private val _status = MutableLiveData<AuthStatus?>(null)
    val status: LiveData<AuthStatus?> = _status

    private val _resetStatus = MutableLiveData<AuthStatus?>(null)
    val resetStatus: LiveData<AuthStatus?> = _resetStatus

    fun login(email: String, password: String) {
        if (_isLoading.value == true) return

        _isLoading.value = true
        viewModelScope.launch {
            _status.value = repository.login(email, password)
            _isLoading.value = false
        }
    }

    fun register(name: String, email: String, password: String) {
        if (_isLoading.value == true) return

        _isLoading.value = true
        viewModelScope.launch {
            _status.value = repository.register(name, email, password)
            _isLoading.value = false
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank() || _isLoading.value == true) return

        _isLoading.value = true
        viewModelScope.launch {
            _resetStatus.value = repository.sendPasswordReset(email)
            _isLoading.value = false
        }
    }

    fun clearResetStatus() {
        _resetStatus.value = null
    }

    // Regras da palavra-passe
    fun hasMinLength(password: String): Boolean {
        return password.length >= 8
    }

    fun passwordsMatch(password: String, confirm: String): Boolean {
        return password.isNotEmpty() && password == confirm
    }

    fun canRegister(name: String, email: String, password: String, confirm: String): Boolean {
        return name.isNotBlank() &&
                email.isNotBlank() &&
                hasMinLength(password) &&
                passwordsMatch(password, confirm)
    }
}