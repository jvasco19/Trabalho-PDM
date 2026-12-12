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
import java.time.LocalDate
import kotlin.random.Random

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

    fun suggestions(recipes: List<Recipe>, items: List<PantryItem>): List<Recipe> {
        val pantryKeys = RecipeMatcher.pantryKeys(items)

        val withPantry = mutableListOf<Recipe>()
        val others = mutableListOf<Recipe>()
        for (recipe in recipes) {
            if (RecipeMatcher.countHave(recipe, pantryKeys) > 0) {
                withPantry.add(recipe)
            } else {
                others.add(recipe)
            }
        }

        val sorted = withPantry.sortedWith(
            compareByDescending<Recipe> { RecipeMatcher.countExpiring(it, items) }
                .thenByDescending { haveShare(it, pantryKeys) }
                .thenBy { it.timeMinutes }
        )

        val shuffled = others.shuffled(Random(LocalDate.now().toEpochDay()))

        return sorted + shuffled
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

    private fun haveShare(recipe: Recipe, pantryKeys: Set<String>): Double {
        val total = RecipeMatcher.countKnown(recipe)
        if (total == 0) {
            return 0.0
        }
        return RecipeMatcher.countHave(recipe, pantryKeys).toDouble() / total
    }
}
