package com.example.sobrazero.ui.recipes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.sobrazero.R
import com.example.sobrazero.data.local.RecipeSettings
import com.example.sobrazero.data.model.IngredientList
import com.example.sobrazero.data.model.Recipe
import com.example.sobrazero.data.model.RecipeIngredient
import com.example.sobrazero.data.repository.RecipeRepository
import kotlinx.coroutines.launch

data class IngredientRow(
    val name: String = "",
    val amount: String = ""
)

class RecipeFormViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RecipeRepository()

    private val _ingredients = MutableLiveData(listOf(IngredientRow()))
    val ingredients: LiveData<List<IngredientRow>> = _ingredients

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
                val rows = mutableListOf<IngredientRow>()
                for (ingredient in recipe.ingredients) {
                    rows.add(IngredientRow(nameOf(ingredient.key), ingredient.amount))
                }
                _ingredients.value = rows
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

    fun addIngredient() {
        val newList = (_ingredients.value ?: emptyList()).toMutableList()
        newList.add(IngredientRow())
        _ingredients.value = newList
    }

    fun changeName(position: Int, name: String) {
        val newList = (_ingredients.value ?: emptyList()).toMutableList()
        if (position < 0 || position >= newList.size)
            return

        newList[position] = newList[position].copy(name = name)
        _ingredients.value = newList
    }

    fun changeAmount(position: Int, amount: String) {
        val newList = (_ingredients.value ?: emptyList()).toMutableList()
        if (position < 0 || position >= newList.size)
            return

        newList[position] = newList[position].copy(amount = amount)
        _ingredients.value = newList
    }

    fun removeIngredient(position: Int) {
        val newList = (_ingredients.value ?: emptyList()).toMutableList()
        if (position < 0 || position >= newList.size)
            return

        newList.removeAt(position)
        _ingredients.value = newList
    }

    fun ingredientsError(): Int? {
        val keys = mutableListOf<String>()
        for (row in _ingredients.value ?: emptyList()) {
            if (row.name.isBlank())
                continue

            val key = keyOf(row.name)
            if (key.isEmpty())
                return R.string.msg_ingredient_unknown
            if (keys.contains(key))
                return R.string.msg_ingredient_repeated
            keys.add(key)
        }
        return null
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
        val ingredients = recipeIngredients()
        val steps = _steps.value ?: emptyList()
        return title.isNotBlank() && ingredients.isNotEmpty() && steps.isNotEmpty()
    }

    fun save(title: String, description: String) {
        if (!canSave(title) || ingredientsError() != null)
            return

        val ingredients = recipeIngredients()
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

    private fun recipeIngredients(): List<RecipeIngredient> {
        val result = mutableListOf<RecipeIngredient>()
        for (row in _ingredients.value ?: emptyList()) {
            if (row.name.isNotBlank())
                result.add(RecipeIngredient(keyOf(row.name), row.amount.trim()))
        }
        return result
    }

    private fun keyOf(name: String): String {
        for (ingredient in IngredientList.all) {
            if (getApplication<Application>().getString(ingredient.nameRes).equals(name.trim(), ignoreCase = true))
                return ingredient.key
        }
        return ""
    }

    private fun nameOf(key: String): String {
        val ingredient = IngredientList.findByKey(key)
        if (ingredient == null)
            return ""
        return getApplication<Application>().getString(ingredient.nameRes)
    }
}