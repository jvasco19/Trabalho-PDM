package com.example.sobrazero.data.remote

import com.google.gson.annotations.SerializedName

/** Classes que recebem o JSON da Open Food Facts */
data class ProductResponseDto(
    val status: Int = 0,
    val code: String? = null,
    val product: ProductDto? = null
)

data class ProductDto(
    @SerializedName("product_name") val productName: String? = null,
    @SerializedName("product_name_pt") val productNamePt: String? = null,
    @SerializedName("product_name_en") val productNameEn: String? = null,
    @SerializedName("generic_name") val genericName: String? = null,
    @SerializedName("generic_name_pt") val genericNamePt: String? = null,
    val brands: String? = null,
    val quantity: String? = null,
    val lang: String? = null,
    @SerializedName("categories_tags") val categoriesTags: List<String>? = null
)
