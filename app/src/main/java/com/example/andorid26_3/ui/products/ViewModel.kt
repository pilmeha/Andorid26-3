// ui/products/ProductsViewModel.kt
package com.example.andorid26_3.ui.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.andorid26_3.data.model.Product
import com.example.andorid26_3.data.repository.FavoritesRepository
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
        loadPage(1)
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query, errorMessage = null) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400) // Debounce
            loadPage(1)
        }
    }

    fun loadPage(page: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val skip = (page -1) * pageSize
                val response = repository.getProducts(
                    query = _uiState.value.searchQuery,
                    limit = pageSize,
                    skip = skip
                )

                val pages = maxOf(1, (response.total + pageSize - 1) / pageSize)
                _uiState.update {
                    it.copy(
                        products = response.products,
                        isLoading = false,
                        currentPage = page,
                        totalPages = pages,
                        totalProducts = response.total
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Не удалось загрузить товары")
                }
            }
        }
    }

    fun toggleLike(product: Product) {
        FavoritesRepository.toggle(product)
    }

    fun retry() {
        loadPage(_uiState.value.currentPage)
    }

}