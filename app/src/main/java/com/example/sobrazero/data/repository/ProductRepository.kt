package com.example.sobrazero.data.repository

import com.example.sobrazero.data.model.Product
import com.example.sobrazero.data.remote.ApiClient
import com.example.sobrazero.data.remote.ProductMapper
import kotlinx.coroutines.CancellationException
import java.io.IOException

/** Vai buscar os produtos à Open Food Facts */
class ProductRepository {

    private val api = ApiClient.api

    suspend fun findByBarcode(barcode: String): ProductResult {
        try {
            val response = api.getProduct(barcode)
            val code = response.code()

            if (code == 404) {
                return ProductResult(ProductStatus.NOT_FOUND)
            }
            if (code == 429 || code == 503) {
                return ProductResult(ProductStatus.TOO_MANY_REQUESTS)
            }
            if (!response.isSuccessful) {
                return ProductResult(ProductStatus.ERROR)
            }

            val body = response.body()
            if (body == null || body.product == null) {
                return ProductResult(ProductStatus.NOT_FOUND)
            }

            // converter para Product
            val product = ProductMapper.toProduct(barcode, body.product)
            return ProductResult(ProductStatus.FOUND, product)

        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            return ProductResult(ProductStatus.NO_CONNECTION)
        } catch (e: Exception) {
            return ProductResult(ProductStatus.ERROR)
        }
    }
}

/** O que aconteceu na pesquisa */
enum class ProductStatus {
    FOUND,
    NOT_FOUND,
    TOO_MANY_REQUESTS,
    NO_CONNECTION,
    ERROR
}

/** Resultado da pesquisa */
data class ProductResult(
    val status: ProductStatus,
    val product: Product? = null // só preenchido quando status == FOUND
)