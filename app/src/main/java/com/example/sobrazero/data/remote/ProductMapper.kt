package com.example.sobrazero.data.remote

import com.example.sobrazero.data.model.IngredientList
import com.example.sobrazero.data.model.Product

/** Converte o produto da Open Food Facts no Product da app */
object ProductMapper {

    fun toProduct(code: String, dto: ProductDto): Product {
        val name = pickName(dto)
        return Product(
            code = code,
            name = name,
            brand = pickFirstBrand(dto.brands),
            quantity = cleanQuantity(dto.quantity),
            ingredientKey = pickIngredientKey(dto, name)
        )
    }

    private fun pickIngredientKey(dto: ProductDto, name: String): String? {
        var tags = dto.categoriesTags
        if (tags == null)
            tags = emptyList()

        return IngredientList.suggestKey(tags, name)
    }

    // devolve o primeiro nome que existir por ordem de preferencia
    private fun pickName(dto: ProductDto): String {
        val options = listOf(
            dto.productNamePt,
            dto.productName,
            dto.genericNamePt,
            dto.genericName,
            dto.productNameEn
        )
        for (option in options) {
            if (option != null && option.isNotBlank()) {
                return removeExtraSpaces(option)
            }
        }
        return ""
    }

    // as marcas vêm separadas por virgulas, fica só a primeira
    private fun pickFirstBrand(brands: String?): String? {
        if (brands == null) return null
        for (brand in brands.split(",")) {
            val cleaned = removeExtraSpaces(brand)
            if (cleaned.isNotEmpty()) {
                return cleaned
            }
        }
        return null
    }

    // limpa a quantidade e devolve null se ficar vazia
    private fun cleanQuantity(quantity: String?): String? {
        if (quantity == null) return null
        val cleaned = removeExtraSpaces(quantity)
        if (cleaned.isEmpty()) return null
        return cleaned
    }

    // tira espacos a mais no inicio, no fim e entre palavras
    private fun removeExtraSpaces(text: String): String {
        val words = text.split(' ', '\t', '\n')
        val result = mutableListOf<String>()
        for (word in words) {
            if (word.isNotBlank()) {
                result.add(word)
            }
        }
        return result.joinToString(" ")
    }
}