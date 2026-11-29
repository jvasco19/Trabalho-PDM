package com.example.sobrazero.data.remote

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Pedidos à Open Food Facts (rotas e tipo de resposta) */
interface ProductApi {
    @GET("api/v2/product/{ean}")
    suspend fun getProduct(
        @Path("ean") ean: String,
        @Query("fields") fields: String = FIELDS
    ): Response<ProductResponseDto>

    companion object {
        const val FIELDS =
            "product_name,product_name_pt,product_name_en,generic_name,generic_name_pt," +
                    "brands,quantity,lang,categories_tags"
    }
}