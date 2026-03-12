package com.jetbrains.kmpapp.data

import com.jetbrains.kmpapp.domain.model.Product
import com.jetbrains.kmpapp.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProductRepositoryImpl(private val api: ProductApi) : ProductRepository {
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    
    override suspend fun getProducts(): List<Product> {
        val response = api.getProducts()
        val products = response.products.map { it.toDomain() }
        _products.value = products
        return products
    }

    override suspend fun searchProducts(query: String): List<Product> {
        return api.searchProducts(query).products.map { it.toDomain() }
    }

    override suspend fun getProductById(id: Int): Product? {
        // In a real app, we might fetch from API if not in cache
        return _products.value.find { it.id == id }
    }

    override suspend fun getCategories(): List<String> {
        return api.getCategories()
    }

    override suspend fun getProductsByCategory(category: String): List<Product> {
        return api.getProductsByCategory(category).products.map { it.toDomain() }
    }
}

fun ProductDto.toDomain(): Product = Product(
    id = id,
    title = title,
    description = description,
    brand = brand,
    price = price,
    rating = rating,
    thumbnail = thumbnail,
    category = category,
    images = images
)
