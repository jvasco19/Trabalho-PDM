package com.example.sobrazero.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.sobrazero.data.local.PantryItem
import com.example.sobrazero.data.model.Recipe
import com.example.sobrazero.data.repository.PantryRepository
import com.example.sobrazero.data.repository.RecipeRepository
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PantryRepository(application)

    private val recipeRepository = RecipeRepository()

    val items: LiveData<List<PantryItem>> = repository.getAll()

    private val _recipes = MutableLiveData<List<Recipe>>(emptyList())
    val recipes: LiveData<List<Recipe>> = _recipes

    // Ao abrir o Inicio
    init {
        viewModelScope.launch {
            repository.syncWithCloud()
        }
    }

    fun loadRecipes() {
        viewModelScope.launch {
            val result = recipeRepository.getAll()
            if (result != null) {
                _recipes.value = result
            }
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

    fun isLiked(recipe: Recipe): Boolean {
        return recipeRepository.isLiked(recipe)
    }

    fun toggleLike(recipe: Recipe) {
        val changed = recipeRepository.toggleLike(recipe)

        val newList = mutableListOf<Recipe>()
        for (item in _recipes.value ?: emptyList()) {
            if (item.id == recipe.id) {
                newList.add(changed)
            } else {
                newList.add(item)
            }
        }
        _recipes.value = newList
    }
}
