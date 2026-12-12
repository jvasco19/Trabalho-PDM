package com.example.sobrazero.data.repository

import com.example.sobrazero.data.model.Recipe
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.toObjects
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
            val sharedResult = recipes.whereEqualTo("shared", true).get().await()
            val mineResult = recipes.whereEqualTo("authorId", currentUserId()).get().await()

            val all = mutableListOf<Recipe>()
            val ids = mutableListOf<String>()

            // primeiro as publicas
            for (recipe in sharedResult.toObjects(Recipe::class.java)){
                ids.add(recipe.id)
                all.add(recipe)
            }

            //depois as privadas
            for (recipe in mineResult.toObjects(Recipe::class.java)) {
                if (!ids.contains(recipe.id)){
                    all.add(recipe)
                }
            }

            // das mais recentes para as mais antigas
            return all.sortedByDescending { it.createdAt }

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

    fun isLiked(recipe: Recipe): Boolean {
        return recipe.likedBy.contains(currentUserId())
    }

    fun toggleLike(recipe: Recipe): Recipe {
        val userId = currentUserId()
        val document = recipes.document(recipe.id)
        if (isLiked(recipe)) {
            document.update("likedBy", FieldValue.arrayRemove(userId))
            return recipe.copy(likedBy = recipe.likedBy - userId)
        }
        document.update("likedBy", FieldValue.arrayUnion(userId))
        return recipe.copy(likedBy = recipe.likedBy + userId)
    }

    suspend fun setMyRecipesShared(shared: Boolean) {
        try {
            val mine = recipes.whereEqualTo("authorId", currentUserId()).get().await()
            for (document in mine.documents) {
                document.reference.update("shared", shared)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // sem ligação
        }
    }

    private fun keysOf(recipe: Recipe): List<String> {
        val keys = mutableListOf<String>()
        for (ingredient in recipe.ingredients) {
            keys.add(ingredient.key)
        }
        return keys
    }
}