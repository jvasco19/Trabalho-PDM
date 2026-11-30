package com.example.sobrazero.ui.product

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.sobrazero.data.local.PantryItem
import com.example.sobrazero.data.repository.PantryRepository
import com.example.sobrazero.data.repository.ProductRepository
import com.example.sobrazero.data.repository.ProductResult
import kotlinx.coroutines.launch
import java.time.LocalDate

class AddProductViewModel(application: Application) : AndroidViewModel(application) {

    private val productRepository = ProductRepository()
    private val pantryRepository = PantryRepository(application)

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _searchResult = MutableLiveData<ProductResult?>(null)
    val searchResult: LiveData<ProductResult?> = _searchResult

    private val _expiryDate = MutableLiveData<Long?>(null)
    val expiryDate: LiveData<Long?> = _expiryDate

    private val _saved = MutableLiveData(false)
    val saved: LiveData<Boolean> = _saved

    // Ingrediente do ultimo produto encontrado
    private var foundIngredientKey: String? = null

    fun isValidBarcode(text: String): Boolean {
        val code = text.trim()
        if (code.length < 8 || code.length > 14)
            return false
        for (c in code) {
            if (!c.isDigit())
                return false
        }
        return true
    }

    fun search(barcode: String){
        if(_isLoading.value == true)
            return

        _isLoading.value = true
        viewModelScope.launch {
            val result = productRepository.findByBarcode(barcode.trim())
            if (result.product != null) {
                foundIngredientKey = result.product.ingredientKey
            }
            _searchResult.value = result
            _isLoading.value = false
        }
    }

    fun clearSearchResult(){
        _searchResult.value = null
    }

    fun setExpiryDate(date: LocalDate){
        _expiryDate.value = date.toEpochDay()
    }

    // só se pode guardar o produto com os campos do nome e validade preenchidos
    fun canSave(name: String): Boolean {
        return name.isNotBlank() && _expiryDate.value != null && _isLoading.value != true
    }

    fun save(name: String, brand: String, quantity: String, category: String, barcode: String) {
        val expiry = _expiryDate.value
        if (expiry == null || name.isBlank())
            return

        val item = PantryItem(
            userId = "",
            name = name.trim(),
            brand = textOrNull(brand),
            quantity = textOrNull(quantity),
            category = textOrNull(category),
            barcode = textOrNull(barcode),
            ingredientKey = foundIngredientKey,
            expiryDate = expiry
        )

        _isLoading.value = true
        viewModelScope.launch {
            pantryRepository.add(item)
            _isLoading.value = false
            _saved.value = true
        }
    }

    private fun textOrNull(text: String): String? {
        val trimmed = text.trim()
        if (trimmed.isEmpty())
            return null

        return trimmed
    }

}