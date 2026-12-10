package com.example.sobrazero.data.model

data class Recipe(
    val id: Long,
    val name: String,
    val minutes: Int,
    val ingredients: List<String>,
    val steps: List<String>
)