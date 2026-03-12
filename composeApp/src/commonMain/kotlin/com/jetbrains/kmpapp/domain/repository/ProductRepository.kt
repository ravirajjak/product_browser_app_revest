package com.jetbrains.kmpapp.domain.repository

import com.jetbrains.kmpapp.domain.model.Product

interface ProductRepository {
    suspend fun getProducts(): List<Product>
    suspend fun searchProducts(query: String): List<Product>
    suspend fun getProductById(id: Int): Product?
    suspend fun getCategories(): List<String>
    suspend fun getProductsByCategory(category: String): List<Product>
}
