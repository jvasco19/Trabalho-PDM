package com.example.sobrazero.data.model

import com.example.sobrazero.R

object IngredientList {
    val all: List<Ingredient> = listOf(
        // Laticinios e ovos
        Ingredient("leite", R.string.ingredient_leite, listOf("leite", "milk"), listOf("en:milks")),
        Ingredient("ovos", R.string.ingredient_ovos, listOf("ovos", "ovo", "eggs"), listOf("en:eggs", "en:chicken-eggs")),
        Ingredient("manteiga", R.string.ingredient_manteiga, listOf("manteiga", "butter"), listOf("en:butters")),
        Ingredient("natas", R.string.ingredient_natas, listOf("natas", "nata"), listOf("en:creams")),
        Ingredient("queijo", R.string.ingredient_queijo, listOf("queijo", "cheese"), listOf("en:cheeses")),
        Ingredient("iogurte", R.string.ingredient_iogurte, listOf("iogurte", "iogurtes", "yogurt"), listOf("en:yogurts")),

        // Mercearia
        Ingredient("farinha", R.string.ingredient_farinha, listOf("farinha", "flour"), listOf("en:flours", "en:wheat-flours")),
        Ingredient("acucar", R.string.ingredient_acucar, listOf("acucar", "sugar"), listOf("en:sugars")),
        Ingredient("sal", R.string.ingredient_sal, listOf("sal", "salt"), listOf("en:salts")),
        Ingredient("azeite", R.string.ingredient_azeite, listOf("azeite"), listOf("en:olive-oils", "en:extra-virgin-olive-oils")),
        Ingredient("oleo", R.string.ingredient_oleo, listOf("oleo"), listOf("en:vegetable-oils", "en:sunflower-oils")),
        Ingredient("arroz", R.string.ingredient_arroz, listOf("arroz", "rice"), listOf("en:rices")),
        Ingredient("massa", R.string.ingredient_massa, listOf("massa", "esparguete", "spaghetti", "penne", "fusilli", "macarrao"), listOf("en:pastas")),
        Ingredient("feijao", R.string.ingredient_feijao, listOf("feijao"), listOf("en:beans")),
        Ingredient("grao", R.string.ingredient_grao, listOf("grao"), listOf("en:chickpeas")),
        Ingredient("chocolate", R.string.ingredient_chocolate, listOf("chocolate"), listOf("en:chocolates")),
        Ingredient("pao", R.string.ingredient_pao, listOf("pao", "bread"), listOf("en:breads")),

        // Legumes e fruta
        Ingredient("batata", R.string.ingredient_batata, listOf("batata", "batatas"), listOf("en:potatoes")),
        Ingredient("cebola", R.string.ingredient_cebola, listOf("cebola", "cebolas"), listOf("en:onions")),
        Ingredient("alho", R.string.ingredient_alho, listOf("alho"), listOf("en:garlic")),
        Ingredient("tomate", R.string.ingredient_tomate, listOf("tomate", "tomates"), listOf("en:tomatoes", "en:canned-tomatoes")),
        Ingredient("cenoura", R.string.ingredient_cenoura, listOf("cenoura", "cenouras"), listOf("en:carrots")),
        Ingredient("cogumelos", R.string.ingredient_cogumelos, listOf("cogumelos", "cogumelo"), listOf("en:mushrooms")),
        Ingredient("limao", R.string.ingredient_limao, listOf("limao", "limoes"), listOf("en:lemons")),
        Ingredient("maca", R.string.ingredient_maca, listOf("maca", "macas"), listOf("en:apples")),
        Ingredient("banana", R.string.ingredient_banana, listOf("banana", "bananas"), listOf("en:bananas")),

        // Carne e peixe
        Ingredient("frango", R.string.ingredient_frango, listOf("frango", "chicken"), listOf("en:chickens")),
        Ingredient("carne_vaca", R.string.ingredient_carne_vaca, listOf("vaca", "novilho", "beef"), listOf("en:beef")),
        Ingredient("porco", R.string.ingredient_porco, listOf("porco", "pork"), listOf("en:pork")),
        Ingredient("fiambre", R.string.ingredient_fiambre, listOf("fiambre"), listOf("en:hams")),
        Ingredient("atum", R.string.ingredient_atum, listOf("atum", "tuna"), listOf("en:tunas")),
        Ingredient("bacalhau", R.string.ingredient_bacalhau, listOf("bacalhau"), listOf("en:cods"))
    )

    fun findByKey(key: String?): Ingredient? {
        if (key == null)
            return null

        for (ingredient in all){
            if (ingredient.key == key)
                return ingredient
        }
        return null
    }

    // Atribuir ingredientKey atraves de correpondência entre tags ou nome
    fun suggestKey(categoryTags: List<String>, name: String): String? {
        val fromCategories = keyFromCategories(categoryTags)
        if (fromCategories != null)
            return fromCategories

        return keyFromName(name)
    }

    private fun keyFromCategories(tags: List<String>): String? {
        /*
        A API fornece as categorias da mais geral para a mais especifica,
        começa-se pelas mais especificas primeiro
        */
        for (i in tags.indices.reversed()) {
            val tag = tags[i]
            for (ingredient in all){
                if (ingredient.categories.contains(tag))
                    return ingredient.key
            }
        }
        return null
    }

    private fun keyFromName(name: String): String? {
        // Adicionar espaços em cada lado para procurar palavras inteiras
        val text = " " + simplify(name) + " "
        if (text.isBlank())
            return null

        for (ingredient in all) {
            for (synonym in ingredient.synonyms) {
                if (text.contains(" " + simplify(synonym) + " "))
                    return ingredient.key
            }
        }
        return null
    }

    // Passa a minúsculas, tira acentos e troca pontuação por espaços
    private fun simplify(text: String): String {
        val result = StringBuilder()
        for (c in text.lowercase()) {
            when (c) {
                'á', 'à', 'â', 'ã' -> result.append('a')
                'ó', 'ô', 'õ' -> result.append('o')
                'é', 'ê' -> result.append('e')
                'í' -> result.append('i')
                'ú' -> result.append('u')
                'ç' -> result.append('c')
                else -> {
                    if (c.isLetterOrDigit())
                        result.append(c)
                    else
                        result.append(' ')
                }
            }
        }
        return result.toString()
    }
}