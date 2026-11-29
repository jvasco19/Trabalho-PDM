package com.example.sobrazero.ui.product

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sobrazero.data.repository.ProductRepository
import com.example.sobrazero.data.repository.ProductResult
import com.example.sobrazero.data.repository.RemoteProductRepository
import kotlinx.coroutines.launch

class ProductLookupViewModel(
    private val repository: ProductRepository = RemoteProductRepository()
) : ViewModel() {

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _result = MutableLiveData<ProductResult?>(null)
    val result: LiveData<ProductResult?> = _result

    fun isValidBarcode(text: String): Boolean {
        val code = text.trim()
        if (code.length < 8 || code.length > 14) return false
        for (c in code) {
            if (!c.isDigit()) return false
        }
        return true
    }

    fun search(barcode: String) {
        if(isLoading.value == true) return

        _isLoading.value = true
        viewModelScope.launch {
            _result.value = repository.findByBarcode(barcode.trim())
            _isLoading.value = false
        }
    }
}