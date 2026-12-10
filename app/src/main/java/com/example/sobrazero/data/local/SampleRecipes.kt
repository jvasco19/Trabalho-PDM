package com.example.sobrazero.data.local

import com.example.sobrazero.data.model.Recipe
import com.example.sobrazero.data.model.RecipeIngredient

object SampleRecipes {

    val list = listOf(
        Recipe(
            id = "1",
            title = "Omelete de legumes",
            timeMinutes = 15,
            ingredients = listOf(
                RecipeIngredient("ovos", "3"),
                RecipeIngredient("cebola", "1"),
                RecipeIngredient("pimento", "1/2"),
                RecipeIngredient("queijo", "50 g")
            ),
            steps = listOf("Bater os ovos", "Saltear os legumes", "Juntar tudo e cozinhar")
        ),
        Recipe(
            id = "2",
            title = "Arroz de atum",
            timeMinutes = 25,
            ingredients = listOf(
                RecipeIngredient("arroz", "200 g"),
                RecipeIngredient("atum", "1 lata"),
                RecipeIngredient("cebola", "1"),
                RecipeIngredient("tomate", "2")
            ),
            steps = listOf("Refogar a cebola e o tomate", "Juntar o arroz e a água", "Juntar o atum no fim")
        ),
        Recipe(
            id = "3",
            title = "Sopa de legumes",
            timeMinutes = 40,
            ingredients = listOf(
                RecipeIngredient("batata", "3"),
                RecipeIngredient("cenoura", "2"),
                RecipeIngredient("cebola", "1"),
                RecipeIngredient("abóbora", "300 g")
            ),
            steps = listOf("Cozer os legumes", "Triturar", "Temperar")
        )
    )

    fun findById(id: String): Recipe? {
        for (recipe in list) {
            if (recipe.id == id) {
                return recipe
            }
        }
        return null
    }
}