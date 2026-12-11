package com.example.sobrazero.data.repository

import com.example.sobrazero.data.model.Recipe
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.Date

class RecipeRepository {
    private val recipes = FirebaseFirestore.getInstance().collection("recipes")
    private val authRepository = AuthRepository()

    fun currentUserId(): String {
        val user = authRepository.currentUser()
        if (user == null)
            return ""
        return user.id
    }

    suspend fun getAll(): List<Recipe>? {
        try {
            val result = recipes
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            return result.toObjects(Recipe::class.java)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return null
        }
    }

    suspend fun getById(id: String): Recipe? {
        try {
            val document = recipes.document(id).get().await()
            return document.toObject(Recipe::class.java)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return null
        }
    }

    // Publica uma receita em nome de quem tem a sessão iniciada
    fun add(recipe: Recipe): Boolean {
        val user = authRepository.currentUser()
        if (user == null)
            return false

        val toSave = recipe.copy(
            ingredientKeys = keysOf(recipe),
            authorId = user.id,
            authorName = user.name,
            createdAt = Date()
        )

        recipes.add(toSave)
        return true
    }

    fun update(recipe: Recipe) {
        val toSave = recipe.copy(ingredientKeys = keysOf(recipe))
        recipes.document(recipe.id).set(toSave)
    }

    fun delete(id: String){
        recipes.document(id).delete()
    }

    private fun keysOf(recipe: Recipe): List<String> {
        val keys = mutableListOf<String>()
        for (ingredient in recipe.ingredients) {
            keys.add(ingredient.key)
        }
        return keys
    }
}