package com.example.sobrazero.ui.product

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.sobrazero.data.local.PantryItem
import com.example.sobrazero.data.model.IngredientList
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

    private val _itemToFill = MutableLiveData<PantryItem?>(null)
    val itemToFill: LiveData<PantryItem?> = _itemToFill

    private val _saved = MutableLiveData(false)
    val saved: LiveData<Boolean> = _saved

    private val _deleted = MutableLiveData(false)
    val deleted: LiveData<Boolean> = _deleted

    private val _isLocked = MutableLiveData(false)
    val isLocked: LiveData<Boolean> = _isLocked

    // Ingrediente do ultimo produto encontrado
    private var foundIngredientKey: String? = null
    private var foundName = ""

    private var editingItem: PantryItem? = null

    // id do produto ja carregado
    private var loadedId = 0L

    private var scannedBarcode = ""

    private var lockWhenFound = false

    fun load(id: Long){
        if(loadedId == id)
            return

        loadedId = id
        viewModelScope.launch {
            val item = pantryRepository.getById(id)
            if (item != null){
                editingItem = item
                foundIngredientKey = item.ingredientKey
                foundName = item.name
                _expiryDate.value = item.expiryDate
                _itemToFill.value = item
            }
        }
    }

    fun clearItemToFill(){
        _itemToFill.value = null
    }

    // pesquisa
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
                foundName = result.product.name
                if (lockWhenFound) {
                    _isLocked.value = true
                }
            }
            lockWhenFound = false
            _searchResult.value = result
            _isLoading.value = false
        }
    }

    // pesquisa automática do código lido pela câmara, só uma vez
    fun searchScanned(barcode: String){
        if (scannedBarcode == barcode)
            return

        scannedBarcode = barcode
        lockWhenFound = true
        search(barcode)
    }

    fun clearSearchResult(){
        _searchResult.value = null
    }

    fun unlock(){
        _isLocked.value = false
    }

    // validade
    fun setExpiryDate(date: LocalDate){
        _expiryDate.value = date.toEpochDay()
    }

    // guardar
    // só se pode guardar o produto com os campos do nome e validade preenchidos
    fun canSave(name: String): Boolean {
        return name.isNotBlank() && _expiryDate.value != null && _isLoading.value != true
    }

    fun save(name: String, brand: String, quantity: String, category: String, barcode: String) {
        val expiry = _expiryDate.value
        if (expiry == null || name.isBlank())
            return

        val editing = editingItem
        val ingredientKey = ingredientKeyFor(name)
        _isLoading.value = true
        viewModelScope.launch {
            if (editing == null) {
                // produto novo
                val item = PantryItem(
                    userId = "",
                    name = name.trim(),
                    brand = textOrNull(brand),
                    quantity = textOrNull(quantity),
                    category = textOrNull(category),
                    barcode = textOrNull(barcode),
                    ingredientKey = ingredientKey,
                    expiryDate = expiry
                )
                pantryRepository.add(item)
            } else {
                val changed = editing.copy(
                    name = name.trim(),
                    brand = textOrNull(brand),
                    quantity = textOrNull(quantity),
                    category = textOrNull(category),
                    barcode = textOrNull(barcode),
                    ingredientKey = ingredientKey,
                    expiryDate = expiry
                )
                pantryRepository.update(changed)
            }
            _isLoading.value = false
            _saved.value = true
        }
    }

    private fun ingredientKeyFor(name: String): String? {
        val key = foundIngredientKey
        if (key != null && name.trim() == foundName)
            return key

        return IngredientList.suggestKey(emptyList(), name)
    }

    // eliminar
    fun delete() {
        val editing = editingItem
        if (editing == null)
            return

        _isLoading.value = true
        viewModelScope.launch {
            pantryRepository.delete(editing)
            _isLoading.value = false
            _deleted.value = true
        }
    }

    private fun textOrNull(text: String): String? {
        val trimmed = text.trim()
        if (trimmed.isEmpty())
            return null

        return trimmed
    }

}