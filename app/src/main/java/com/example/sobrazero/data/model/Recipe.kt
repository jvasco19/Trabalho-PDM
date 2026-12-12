package com.example.sobrazero.data.model

import com.google.firebase.firestore.DocumentId
import java.util.Date

data class RecipeIngredient(
    val key: String = "",
    val amount: String = ""
)

data class Recipe(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val timeMinutes: Int = 0,
    val servings: Int = 0,
    val ingredients: List<RecipeIngredient> = emptyList(),
    val ingredientKeys: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val authorId: String = "",
    val authorName: String = "",
    val createdAt: Date? = null,
    val shared: Boolean = true,
    val image: String = "",
    val likedBy: List<String> = emptyList()
)
