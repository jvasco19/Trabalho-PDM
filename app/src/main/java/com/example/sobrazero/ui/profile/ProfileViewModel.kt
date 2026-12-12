package com.example.sobrazero.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sobrazero.data.model.User
import com.example.sobrazero.data.repository.AuthRepository
import com.example.sobrazero.data.repository.AuthStatus
import com.example.sobrazero.data.repository.RecipeRepository
import kotlinx.coroutines.launch

/** Lógica do ecrã Perfil */
class ProfileViewModel : ViewModel() {

    private val repository = AuthRepository()
    private val recipeRepository = RecipeRepository()

    private val _user = MutableLiveData<User?>(repository.currentUser())
    val user: LiveData<User?> = _user

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _nameResult = MutableLiveData<AuthStatus?>(null)
    val nameResult: LiveData<AuthStatus?> = _nameResult

    private val _passwordResult = MutableLiveData<AuthStatus?>(null)
    val passwordResult: LiveData<AuthStatus?> = _passwordResult

    fun logout() {
        repository.logout()
    }

    fun isValidName(name: String): Boolean {
        return name.isNotBlank()
    }

    fun changeName(name: String) {
        if (!isValidName(name) || _isLoading.value == true)
            return

        _isLoading.value = true
        viewModelScope.launch {
            val status = repository.changeName(name)
            if (status == AuthStatus.SUCCESS) {
                _user.value = repository.currentUser()
            }
            _nameResult.value = status
            _isLoading.value = false
        }
    }

    fun clearNameResult() {
        _nameResult.value = null
    }

    fun hasMinLength(password: String): Boolean {
        return password.length >= 8
    }

    fun passwordsMatch(password: String, confirm: String): Boolean {
        return password == confirm
    }

    fun changePassword(currentPassword: String, newPassword: String, confirm: String) {
        if (currentPassword.isEmpty())
            return
        if (!hasMinLength(newPassword) || !passwordsMatch(newPassword, confirm))
            return
        if (_isLoading.value == true)
            return

        _isLoading.value = true
        viewModelScope.launch {
            _passwordResult.value = repository.changePassword(currentPassword, newPassword)
            _isLoading.value = false
        }
    }

    fun clearPasswordResult(){
        _passwordResult.value = null
    }

    fun setRecipesShared(shared: Boolean) {
        viewModelScope.launch {
            recipeRepository.setMyRecipesShared(shared)
        }
    }
}