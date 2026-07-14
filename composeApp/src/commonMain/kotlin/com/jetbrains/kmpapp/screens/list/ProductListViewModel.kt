package com.jetbrains.kmpapp.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jetbrains.kmpapp.domain.model.Product
import com.jetbrains.kmpapp.domain.repository.ProductRepository
import com.jetbrains.kmpapp.domain.usecase.GetProductsUseCase
import com.jetbrains.kmpapp.domain.usecase.SearchProductsUseCase
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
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
        val sortOption: SortOption = SortOption.DEFAULT,
        val isRefreshing: Boolean = false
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

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<String?>(null)
    private val _sortOption = MutableStateFlow(SortOption.DEFAULT)
    
    private var allCategories = emptyList<String>()

    init {
        viewModelScope.launch {
            try {
                allCategories = repository.getCategories()
            } catch (e: Exception) {
                // Silently fail category loading, UI will show empty list
            }
            observeFilters()
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeFilters() {
        combine(
            _searchQuery.debounce(300),
            _selectedCategory,
            _sortOption
        ) { query, category, sort ->
            Triple(query, category, sort)
        }.onEach { (query, category, sort) ->
            loadProducts(query, category, sort)
        }.launchIn(viewModelScope)
    }

    private suspend fun loadProducts(query: String, category: String?, sort: SortOption) {
        val currentState = _uiState.value
        if (currentState is ProductListUiState.Success) {
            _uiState.value = currentState.copy(isRefreshing = true)
        } else {
            _uiState.value = ProductListUiState.Loading
        }

        try {
            val products = when {
                query.isNotBlank() -> searchProductsUseCase(query)
                category != null -> repository.getProductsByCategory(category)
                else -> getProductsUseCase()
            }
            
            val sortedList = when (sort) {
                SortOption.DEFAULT -> products
                SortOption.PRICE_LOW_HIGH -> products.sortedBy { it.price }
                SortOption.PRICE_HIGH_LOW -> products.sortedByDescending { it.price }
                SortOption.RATING_HIGH_LOW -> products.sortedByDescending { it.rating }
            }

            _uiState.value = ProductListUiState.Success(
                products = sortedList,
                categories = allCategories,
                selectedCategory = category,
                sortOption = sort,
                isRefreshing = false
            )
        } catch (e: Exception) {
            _uiState.value = ProductListUiState.Error(e.message ?: "Unknown error occurred")
        }
    }

    fun searchProducts(query: String) {
        _searchQuery.value = query
        if (query.isNotBlank()) {
            _selectedCategory.value = null
        }
    }

    fun filterByCategory(category: String?) {
        _selectedCategory.value = category
        if (category != null) {
            _searchQuery.value = ""
        }
    }

    fun sortProducts(option: SortOption) {
        _sortOption.value = option
    }

    fun refresh() {
        viewModelScope.launch {
            loadProducts(_searchQuery.value, _selectedCategory.value, _sortOption.value)
        }
    }
}
