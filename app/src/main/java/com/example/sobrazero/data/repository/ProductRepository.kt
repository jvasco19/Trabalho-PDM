package com.example.sobrazero.data.repository

import com.example.sobrazero.data.model.Product

interface ProductRepository {
    suspend fun findByBarcode(barcode: String): ProductResult
}

/** O que aconteceu na pesquisa */
enum class ProductStatus {
    FOUND, // econtrado
    NOT_FOUND, // a Open Food Facts não conhece o codigo
    TOO_MANY_REQUESTS, // o limite de pedidos foi ultrapassado
    NO_CONNECTION, // sem internet
    ERROR // qualquer outro problema
}

/** Resultado da pesquisa (o estado e se foi encontrado o produto) */
data class ProductResult(
    val status: ProductStatus,
    val product: Product? = null // so é preenchido quando status == FOUND
)