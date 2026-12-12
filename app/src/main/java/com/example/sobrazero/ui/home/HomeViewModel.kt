package com.example.sobrazero.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.sobrazero.data.local.PantryItem
import com.example.sobrazero.data.repository.PantryRepository
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PantryRepository(application)

    val items: LiveData<List<PantryItem>> = repository.getAll()

    // Ao abrir o Inicio
    init {
        viewModelScope.launch {
            repository.syncWithCloud()
        }
    }

    fun expiringSoon(items: List<PantryItem>): List<PantryItem> {
        val result = mutableListOf<PantryItem>()
        for (item in items) {
            val days = item.daysLeft()
            if (days >= 0 && days <= 7) {
                result.add(item)
            }
        }
        return result
    }
}