package com.example.sobrazero.data.model

data class Product(
    val code: String,
    val name: String,
    val brand: String? = null,
    val quantity: String? = null,
    val ingredientKey: String? = null
)
