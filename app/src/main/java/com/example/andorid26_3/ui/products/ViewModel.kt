// ui/products/ProductsViewModel.kt
package com.example.andorid26_3.ui.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.andorid26_3.data.model.Product
import com.example.andorid26_3.data.repository.ProductRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductsViewModel(
    private val repository: ProductRepository = ProductRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState: StateFlow<ProductsUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private val pageSize = 15 // Размер страницы

    init {
        loadProducts(isNewSearch = true)
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query, errorMessage = null) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400) // Debounce
            loadProducts(isNewSearch = true, query = query)
        }
    }

    fun loadMore() {
        val state = _uiState.value
        // Не грузим, если уже грузимся, достигли конца или это поиск
        if (state.isLoading || state.isLoadingMore || state.endReached) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            try {
                val skip = state.products.size
                val response = repository.getProducts(
                    query = state.searchQuery,
                    limit = pageSize,
                    skip = skip
                )
                _uiState.update {
                    it.copy(
                        products = it.products + response.products,
                        isLoadingMore = false,
                        endReached = (it.products.size + response.products.size) >= response.total,
                        totalProducts = response.total
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingMore = false, errorMessage = "Ошибка загрузки") }
            }
        }
    }

    fun toggleLike(productId: Int) {
        _uiState.update { state ->
            val newLikedIds = if (productId in state.likedProductIds) {
                state.likedProductIds - productId
            } else {
                state.likedProductIds + productId
            }
            state.copy(likedProductIds = newLikedIds)
        }
    }

    fun retry() {
        loadProducts(isNewSearch = true, query = _uiState.value.searchQuery)
    }

    private fun loadProducts(isNewSearch: Boolean, query: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                // При новом поиске сбрасываем список и загружаем первую страницу
                val response = repository.getProducts(query = query, limit = pageSize, skip = 0)
                _uiState.update {
                    it.copy(
                        products = response.products,
                        isLoading = false,
                        endReached = response.products.size >= response.total,
                        totalProducts = response.total,
                        likedProductIds = it.likedProductIds // сохраняем лайки
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Не удалось загрузить товары.")
                }
            }
        }
    }
}