package com.example.sobrazero.ui.recipes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.sobrazero.data.local.RecipeSettings
import com.example.sobrazero.data.model.IngredientList
import com.example.sobrazero.data.model.Recipe
import com.example.sobrazero.data.model.RecipeIngredient
import com.example.sobrazero.data.repository.RecipeRepository
import kotlinx.coroutines.launch

class RecipeFormViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RecipeRepository()

    private val _ingredients = MutableLiveData<List<RecipeIngredient>>(emptyList())
    val ingredients: LiveData<List<RecipeIngredient>> = _ingredients

    private val _steps = MutableLiveData<List<String>>(emptyList())
    val steps: LiveData<List<String>> = _steps

    private val _image = MutableLiveData("")
    val image: LiveData<String> = _image

    private val _recipeToFill = MutableLiveData<Recipe?>(null)
    val recipeToFill: LiveData<Recipe?> = _recipeToFill

    private val _saved = MutableLiveData(false)
    val saved: LiveData<Boolean> = _saved

    private var editingRecipe: Recipe? = null

    private var loadedId = ""

    fun load(id: String) {
        if(loadedId == id)
            return
        loadedId = id

        viewModelScope.launch {
            val recipe = repository.getById(id)
            if (recipe != null) {
                editingRecipe = recipe
                _ingredients.value = recipe.ingredients
                _steps.value = recipe.steps
                _recipeToFill.value = recipe
            }
        }
    }

    fun clearRecipeToFill(){
        _recipeToFill.value = null
    }

    fun setImage(text: String) {
        _image.value = text
    }

    fun removeImage() {
        _image.value = ""
    }

    fun addIngredient(key: String, amount: String): Boolean {
        if (IngredientList.findByKey(key) == null)
            return false

        val current = _ingredients.value ?: emptyList()
        for (ingredient in current) {
            if (ingredient.key == key)
                return false
        }

        val newList = current.toMutableList()
        newList.add(RecipeIngredient(key, amount.trim()))
        _ingredients.value = newList
        return true
    }

    fun removeIngredient(key: String){
        val current = _ingredients.value ?: emptyList()
        val newList = mutableListOf<RecipeIngredient>()
        for (ingredient in current) {
            if (ingredient.key != key)
                newList.add(ingredient)
        }
        _ingredients.value = newList
    }

    fun addStep(text: String): Boolean {
        if (text.isBlank())
            return false

        val current = _steps.value ?: emptyList()
        val newList = current.toMutableList()
        newList.add(text.trim())
        _steps.value = newList
        return true
    }

    fun removeStep(position: Int) {
        val current = _steps.value ?: emptyList()
        if (position < 0 || position >= current.size)
            return

        val newList = current.toMutableList()
        newList.removeAt(position)
        _steps.value = newList
    }

    fun canSave(title: String): Boolean {
        val ingredients = _ingredients.value ?: emptyList()
        val steps = _steps.value ?: emptyList()
        return title.isNotBlank() && ingredients.isNotEmpty() && steps.isNotEmpty()
    }

    fun save(title: String, description: String, timeText: String, servingsText: String) {
        if (!canSave(title))
            return

        val ingredients = _ingredients.value ?: emptyList()
        val steps = _steps.value ?: emptyList()

        val editing = editingRecipe
        if (editing == null) {
            val recipe = Recipe(
                title = title.trim(),
                description = description.trim(),
                timeMinutes = toNumber(timeText),
                servings = toNumber(servingsText),
                ingredients = ingredients,
                steps = steps,
                shared = RecipeSettings.isShared(getApplication())
            )
            val added = repository.add(recipe)
            if (!added)
                return
        } else {
            val changed = editing.copy(
                title = title.trim(),
                description = description.trim(),
                timeMinutes = toNumber(timeText),
                servings = toNumber(servingsText),
                ingredients = ingredients,
                steps = steps
            )
            repository.update(changed)
        }
        _saved.value = true
    }

    private fun toNumber(text: String): Int {
        val number = text.trim().toIntOrNull()
        if (number == null)
            return 0

        return number
    }
}