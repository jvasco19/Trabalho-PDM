package com.example.sobrazero.ui.recipes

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

class RecipesViewModel(application: Application) : AndroidViewModel(application) {
    private val recipeRepository = RecipeRepository()
    private val pantryRepository = PantryRepository(application)
    private val officialAuthorId = "sobrazero"

    val pantryItems: LiveData<List<PantryItem>> = pantryRepository.getAll()

    private val _recipes = MutableLiveData<List<Recipe>>(emptyList())
    val recipes: LiveData<List<Recipe>> = _recipes

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _hasError = MutableLiveData(false)
    val hasError: LiveData<Boolean> = _hasError

    fun load() {
        if(_isLoading.value == true)
            return

        _isLoading.value = true
        viewModelScope.launch {
            val result = recipeRepository.getAll()
            if (result == null) {
                _hasError.value = true
            } else {
                _hasError.value = false
                _recipes.value = result
            }
            _isLoading.value = false
        }
    }

    fun delete(recipe: Recipe) {
        recipeRepository.delete(recipe.id)

        val current = _recipes.value ?: emptyList()
        val newList = mutableListOf<Recipe>()
        for (item in current) {
            if (item.id != recipe.id) {
                newList.add(item)
            }
        }
        _recipes.value = newList
    }

    fun official(recipes: List<Recipe>): List<Recipe> {
        val result = mutableListOf<Recipe>()
        for (recipe in recipes) {
            if (recipe.authorId == officialAuthorId) {
                result.add(recipe)
            }
        }
        return result
    }

    fun community(recipes: List<Recipe>): List<Recipe> {
        val userId = recipeRepository.currentUserId()
        val result = mutableListOf<Recipe>()
        for (recipe in recipes) {
            if (recipe.authorId != officialAuthorId && recipe.authorId != userId) {
                result.add(recipe)
            }
        }
        return result
    }

    fun mine(recipes: List<Recipe>): List<Recipe> {
        val userId = recipeRepository.currentUserId()
        val result = mutableListOf<Recipe>()
        for (recipe in recipes) {
            if (recipe.authorId == userId) {
                result.add(recipe)
            }
        }
        return result
    }

    fun isLiked(recipe: Recipe): Boolean {
        return recipe.likedBy.contains(recipeRepository.currentUserId())
    }

    fun toggleLike(recipe: Recipe) {
        val userId = recipeRepository.currentUserId()

        val newLikes = mutableListOf<String>()
        for (id in recipe.likedBy) {
            if (id != userId) {
                newLikes.add(id)
            }
        }
        if (!isLiked(recipe)) {
            newLikes.add(userId)
        }
        recipeRepository.setLikes(recipe.id, newLikes)

        val newList = mutableListOf<Recipe>()
        for (item in _recipes.value ?: emptyList()) {
            if (item.id == recipe.id) {
                newList.add(item.copy(likedBy = newLikes))
            } else {
                newList.add(item)
            }
        }
        _recipes.value = newList
    }
}
