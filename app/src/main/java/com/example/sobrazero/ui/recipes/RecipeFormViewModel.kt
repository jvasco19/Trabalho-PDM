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

    private val _time = MutableLiveData(30)
    val time: LiveData<Int> = _time

    private val _servings = MutableLiveData(4)
    val servings: LiveData<Int> = _servings

    private val _recipeToFill = MutableLiveData<Recipe?>(null)
    val recipeToFill: LiveData<Recipe?> = _recipeToFill

    private val _saved = MutableLiveData(false)
    val saved: LiveData<Boolean> = _saved

    private var editingRecipe: Recipe? = null

    var publishedShown = false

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
                _image.value = recipe.image
                _time.value = recipe.timeMinutes
                _servings.value = recipe.servings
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

    fun changeTime(change: Int) {
        var minutes = (_time.value ?: 30) + change
        if (minutes < 5)
            minutes = 5
        if (minutes > 240)
            minutes = 240
        _time.value = minutes
    }

    fun changeServings(change: Int) {
        var number = (_servings.value ?: 4) + change
        if (number < 1)
            number = 1
        if (number > 20)
            number = 20
        _servings.value = number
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

    fun save(title: String, description: String) {
        if (!canSave(title))
            return

        val ingredients = _ingredients.value ?: emptyList()
        val steps = _steps.value ?: emptyList()
        val image = _image.value ?: ""
        val time = _time.value ?: 30
        val servings = _servings.value ?: 4

        val editing = editingRecipe
        if (editing == null) {
            val recipe = Recipe(
                title = title.trim(),
                description = description.trim(),
                timeMinutes = time,
                servings = servings,
                ingredients = ingredients,
                steps = steps,
                shared = RecipeSettings.isShared(getApplication()),
                image = image
            )
            val added = repository.add(recipe)
            if (!added)
                return
        } else {
            val changed = editing.copy(
                title = title.trim(),
                description = description.trim(),
                timeMinutes = time,
                servings = servings,
                ingredients = ingredients,
                steps = steps,
                image = image
            )
            repository.update(changed)
        }
        _saved.value = true
    }
}