package com.jetbrains.kmpapp.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

interface ProductApi {
    suspend fun getProducts(): ProductResponse
    suspend fun searchProducts(query: String): ProductResponse
    suspend fun getCategories(): List<String>
    suspend fun getProductsByCategory(category: String): ProductResponse
}

class KtorProductApi(private val client: HttpClient) : ProductApi {
    companion object {
        private const val BASE_URL = "https://dummyjson.com/products"
    }

    override suspend fun getProducts(): ProductResponse {
        return client.get(BASE_URL).body()
    }

    override suspend fun searchProducts(query: String): ProductResponse {
        return client.get("$BASE_URL/search") {
            parameter("q", query)
        }.body()
    }

    override suspend fun getCategories(): List<String> {
        return client.get("$BASE_URL/category-list").body()
    }

    override suspend fun getProductsByCategory(category: String): ProductResponse {
        return client.get("$BASE_URL/category/$category").body()
    }
}
