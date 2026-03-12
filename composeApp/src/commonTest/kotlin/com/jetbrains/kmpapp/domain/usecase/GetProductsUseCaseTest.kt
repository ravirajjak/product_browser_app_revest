package com.jetbrains.kmpapp.domain.usecase

import com.jetbrains.kmpapp.domain.model.Product
import com.jetbrains.kmpapp.domain.repository.ProductRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GetProductsUseCaseTest {

    private class FakeProductRepository : ProductRepository {
        override suspend fun getProducts(): List<Product> = listOf(
            Product(1, "Product 1", "Desc 1", "Brand 1", 10.0, 4.5, "", "Cat 1", emptyList())
        )
        override suspend fun searchProducts(query: String): List<Product> = emptyList()
        override suspend fun getProductById(id: Int): Product? = null
        override suspend fun getCategories(): List<String> = emptyList()
        override suspend fun getProductsByCategory(category: String): List<Product> = emptyList()
    }

    @Test
    fun `invoke should return products from repository`() = runTest {
        val repository = FakeProductRepository()
        val useCase = GetProductsUseCase(repository)

        val result = useCase()

        assertEquals(1, result.size)
        assertEquals("Product 1", result[0].title)
    }
}
