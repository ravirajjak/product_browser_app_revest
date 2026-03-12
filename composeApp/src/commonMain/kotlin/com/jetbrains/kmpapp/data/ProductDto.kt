package com.jetbrains.kmpapp.data

import kotlinx.serialization.Serializable

@Serializable
data class ProductResponse(
    val products: List<ProductDto>,
    val total: Int,
    val skip: Int,
    val limit: Int
)

@Serializable
data class ProductDto(
    val id: Int,
    val title: String,
    val description: String,
    val brand: String? = null,
    val price: Double,
    val rating: Double,
    val thumbnail: String,
    val category: String,
    val images: List<String>
)
