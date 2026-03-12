package com.jetbrains.kmpapp.domain.usecase

import com.jetbrains.kmpapp.domain.model.Product
import com.jetbrains.kmpapp.domain.repository.ProductRepository

class GetProductsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(): List<Product> = repository.getProducts()
}
