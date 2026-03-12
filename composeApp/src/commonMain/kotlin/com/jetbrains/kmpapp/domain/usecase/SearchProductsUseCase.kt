package com.jetbrains.kmpapp.domain.usecase

import com.jetbrains.kmpapp.domain.model.Product
import com.jetbrains.kmpapp.domain.repository.ProductRepository

class SearchProductsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(query: String): List<Product> = repository.searchProducts(query)
}
