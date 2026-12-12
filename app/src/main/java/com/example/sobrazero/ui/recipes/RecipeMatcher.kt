package com.example.sobrazero.ui.recipes

import com.example.sobrazero.data.local.PantryItem
import com.example.sobrazero.data.model.IngredientList
import com.example.sobrazero.data.model.Recipe
import java.time.LocalDate
import kotlin.random.Random

object RecipeMatcher {
    // Dias que contam como produtos cujo prazo está quase a expirar
    private const val EXPIRING_DAYS = 7

    // Obtem as keys dos produtos da despensa
    fun pantryKeys(items: List<PantryItem>): Set<String> {
        val keys = mutableSetOf<String>()
        for (item in items){
            val key = item.ingredientKey
            if (key != null && item.daysLeft() >= 0)
                keys.add(key)
        }
        return keys
    }

    // Quantos ingredientes de uma receita são reconhecidos pela app
    fun countKnown(recipe: Recipe): Int {
        var count = 0
        for (key in recipe.ingredientKeys) {
            if(IngredientList.findByKey(key) != null)
                count++
        }
        return count
    }

    // Quantos ingredientes da receita estão na despensa
    fun countHave(recipe: Recipe, pantryKeys: Set<String>): Int {
        var count = 0
        for (key in recipe.ingredientKeys) {
            if (IngredientList.findByKey(key) != null && pantryKeys.contains(key))
                count++
        }
        return count
    }

    // Quantos ingredientes da receita estão na despensa e quase a expirar
    fun countExpiring(recipe: Recipe, items: List<PantryItem>): Int {
        var count = 0
        for (key in recipe.ingredientKeys) {
            for (item in items) {
                val days = item.daysLeft()
                if (item.ingredientKey == key && days >= 0 && days <= EXPIRING_DAYS) {
                    count++
                    break
                }
            }
        }
        return count
    }

    fun isExpiring(key: String, items: List<PantryItem>): Boolean {
        for (item in items) {
            val days = item.daysLeft()
            if (item.ingredientKey == key && days >= 0 && days <= EXPIRING_DAYS)
                return true
        }
        return false
    }

    fun suggestions(recipes: List<Recipe>, items: List<PantryItem>): List<Recipe> {
        val pantryKeys = pantryKeys(items)

        val withPantry = mutableListOf<Recipe>()
        val others = mutableListOf<Recipe>()
        for (recipe in recipes) {
            if (countHave(recipe, pantryKeys) > 0) {
                withPantry.add(recipe)
            } else {
                others.add(recipe)
            }
        }

        val sorted = withPantry.sortedWith(
            compareByDescending<Recipe> { countExpiring(it, items) }
                .thenByDescending { haveShare(it, pantryKeys) }
                .thenBy { it.timeMinutes }
        )

        val shuffled = others.shuffled(Random(LocalDate.now().toEpochDay()))

        return sorted + shuffled
    }

    private fun haveShare(recipe: Recipe, pantryKeys: Set<String>): Double {
        val total = countKnown(recipe)
        if (total == 0) {
            return 0.0
        }
        return countHave(recipe, pantryKeys).toDouble() / total
    }
}
