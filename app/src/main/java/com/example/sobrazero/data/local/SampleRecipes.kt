package com.example.sobrazero.data.local

import com.example.sobrazero.data.model.Recipe

object SampleRecipes {

    val list = listOf(
        Recipe(
            id = 1,
            name = "Omelete de legumes",
            minutes = 15,
            ingredients = listOf("ovos", "cebola", "pimento", "queijo"),
            steps = listOf("Bater os ovos", "Saltear os legumes", "Juntar tudo e cozinhar")
        ),
        Recipe(
            id = 2,
            name = "Arroz de atum",
            minutes = 25,
            ingredients = listOf("arroz", "atum", "cebola", "tomate"),
            steps = listOf("Refogar a cebola e o tomate", "Juntar o arroz e a água", "Juntar o atum no fim")
        ),
        Recipe(
            id = 3,
            name = "Sopa de legumes",
            minutes = 40,
            ingredients = listOf("batata", "cenoura", "cebola", "abóbora"),
            steps = listOf("Cozer os legumes", "Triturar", "Temperar")
        )
    )

    fun findById(id: Long): Recipe? {
        for (recipe in list) {
            if (recipe.id == id) {
                return recipe
            }
        }
        return null
    }
}