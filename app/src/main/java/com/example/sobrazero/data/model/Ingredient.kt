package com.example.sobrazero.data.model

/**
 * Um ingrediente da lista pré-definida da aplicação
 */

data class Ingredient(
    val key: String,
    val nameRes: Int,
    val synonyms: List<String>,
    val categories: List<String>
)
