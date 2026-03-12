package com.jetbrains.kmpapp.domain.usecase

import com.jetbrains.kmpapp.domain.model.Product
import com.jetbrains.kmpapp.domain.repository.ProductRepository

class GetProductByIdUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(id: Int): Product? = repository.getProductById(id)
}
