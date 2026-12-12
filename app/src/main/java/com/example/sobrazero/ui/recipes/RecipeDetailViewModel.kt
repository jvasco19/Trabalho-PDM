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

class RecipeDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val recipeRepository = RecipeRepository()
    private val pantryRepository = PantryRepository(application)

    val pantryItems: LiveData<List<PantryItem>> = pantryRepository.getAll()

    private val _recipe = MutableLiveData<Recipe?>(null)
    val recipe: LiveData<Recipe?> = _recipe

    private val _notFound = MutableLiveData(false)
    val notFound: LiveData<Boolean> = _notFound

    private var loadedId = ""

    fun load(id: String) {
        if (loadedId == id)
            return
        loadedId = id

        viewModelScope.launch {
            val result = recipeRepository.getById(id)
            if (result == null) {
                _notFound.value = true
            } else {
                _recipe.value = result
            }
        }
    }

    // true se quem tem a sessão iniciada já gostou da receita
    fun isLiked(recipe: Recipe): Boolean {
        return recipe.likedBy.contains(recipeRepository.currentUserId())
    }

    fun toggleLike() {
        val recipe = _recipe.value
        if (recipe == null)
            return

        val userId = recipeRepository.currentUserId()

        val newList = mutableListOf<String>()
        for (id in recipe.likedBy) {
            if (id != userId) {
                newList.add(id)
            }
        }

        if (!isLiked(recipe)) {
            newList.add(userId)
        }

        _recipe.value = recipe.copy(likedBy = newList)
        recipeRepository.setLikes(recipe.id, newList)
    }
}