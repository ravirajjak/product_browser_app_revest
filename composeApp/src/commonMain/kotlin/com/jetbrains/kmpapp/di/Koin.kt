package com.jetbrains.kmpapp.di

import com.jetbrains.kmpapp.data.KtorProductApi
import com.jetbrains.kmpapp.data.ProductApi
import com.jetbrains.kmpapp.data.ProductRepositoryImpl
import com.jetbrains.kmpapp.domain.repository.ProductRepository
import com.jetbrains.kmpapp.domain.usecase.GetProductByIdUseCase
import com.jetbrains.kmpapp.domain.usecase.GetProductsUseCase
import com.jetbrains.kmpapp.domain.usecase.SearchProductsUseCase
import com.jetbrains.kmpapp.screens.detail.ProductDetailViewModel
import com.jetbrains.kmpapp.screens.list.ProductListViewModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val dataModule = module {
    single {
        val json = Json { 
            ignoreUnknownKeys = true 
            coerceInputValues = true
        }
        HttpClient {
            install(ContentNegotiation) {
                json(json, contentType = ContentType.Application.Json)
                json(json, contentType = ContentType.Any)
            }
        }
    }

    single<ProductApi> { KtorProductApi(get()) }
    single<ProductRepository> { ProductRepositoryImpl(get()) }
}

val useCaseModule = module {
    factoryOf(::GetProductsUseCase)
    factoryOf(::SearchProductsUseCase)
    factoryOf(::GetProductByIdUseCase)
}

val viewModelModule = module {
    factory { ProductListViewModel(get(), get(), get()) }
    factory { ProductDetailViewModel(get()) }
}

fun initKoin() {
    startKoin {
        modules(
            dataModule,
            useCaseModule,
            viewModelModule,
        )
    }
}

// For iOS
fun doInitKoin() = initKoin()
