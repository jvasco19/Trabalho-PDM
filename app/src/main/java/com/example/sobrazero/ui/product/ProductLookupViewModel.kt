package com.example.sobrazero.ui.product

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sobrazero.data.repository.ProductRepository
import com.example.sobrazero.data.repository.ProductResult
import kotlinx.coroutines.launch

/** Lógica da pesquisa de produtos por código de barras */
class ProductLookupViewModel : ViewModel() {

    private val repository = ProductRepository()


    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // ultimo resultado da pesquisa (null antes da primeira pesquisa)
    private val _result = MutableLiveData<ProductResult?>(null)
    val result: LiveData<ProductResult?> = _result

    // um codigo de barras tem entre 8 e 14 dígitos
    fun isValidBarcode(text: String): Boolean {
        val code = text.trim()
        if (code.length < 8 || code.length > 14) return false
        for (c in code) {
            if (!c.isDigit()) return false
        }
        return true
    }

    fun search(barcode: String) {
        if (_isLoading.value == true) return

        _isLoading.value = true
        viewModelScope.launch {
            _result.value = repository.findByBarcode(barcode.trim())
            _isLoading.value = false
        }
    }
}