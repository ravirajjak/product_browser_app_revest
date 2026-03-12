package com.jetbrains.kmpapp.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jetbrains.kmpapp.domain.model.Product
import com.jetbrains.kmpapp.domain.repository.ProductRepository
import com.jetbrains.kmpapp.domain.usecase.GetProductsUseCase
import com.jetbrains.kmpapp.domain.usecase.SearchProductsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class SortOption {
    DEFAULT, PRICE_LOW_HIGH, PRICE_HIGH_LOW, RATING_HIGH_LOW
}

sealed interface ProductListUiState {
    data object Loading : ProductListUiState
    data class Success(
        val products: List<Product>,
        val categories: List<String> = emptyList(),
        val selectedCategory: String? = null,
        val sortOption: SortOption = SortOption.DEFAULT
    ) : ProductListUiState
    data class Error(val message: String) : ProductListUiState
}

class ProductListViewModel(
    private val repository: ProductRepository,
    private val getProductsUseCase: GetProductsUseCase,
    private val searchProductsUseCase: SearchProductsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductListUiState>(ProductListUiState.Loading)
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    private var allCategories = emptyList<String>()
    private var originalProducts = emptyList<Product>()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.value = ProductListUiState.Loading
            try {
                originalProducts = getProductsUseCase()
                allCategories = repository.getCategories()
                _uiState.value = ProductListUiState.Success(originalProducts, allCategories)
            } catch (e: Exception) {
                _uiState.value = ProductListUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun searchProducts(query: String) {
        if (query.isBlank()) {
            loadInitialData()
            return
        }
        viewModelScope.launch {
            _uiState.value = ProductListUiState.Loading
            try {
                originalProducts = searchProductsUseCase(query)
                _uiState.value = ProductListUiState.Success(originalProducts, allCategories)
            } catch (e: Exception) {
                _uiState.value = ProductListUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun filterByCategory(category: String?) {
        viewModelScope.launch {
            _uiState.value = ProductListUiState.Loading
            try {
                originalProducts = if (category == null) {
                    getProductsUseCase()
                } else {
                    repository.getProductsByCategory(category)
                }
                _uiState.value = ProductListUiState.Success(originalProducts, allCategories, category)
            } catch (e: Exception) {
                _uiState.value = ProductListUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun sortProducts(option: SortOption) {
        val currentState = _uiState.value
        if (currentState is ProductListUiState.Success) {
            val sortedList = when (option) {
                SortOption.DEFAULT -> originalProducts
                SortOption.PRICE_LOW_HIGH -> currentState.products.sortedBy { it.price }
                SortOption.PRICE_HIGH_LOW -> currentState.products.sortedByDescending { it.price }
                SortOption.RATING_HIGH_LOW -> currentState.products.sortedByDescending { it.rating }
            }
            _uiState.value = currentState.copy(products = sortedList, sortOption = option)
        }
    }
}
