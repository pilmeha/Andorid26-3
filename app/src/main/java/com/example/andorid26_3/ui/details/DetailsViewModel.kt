// ui/details/DetailsViewModel.kt
package com.example.andorid26_3.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.andorid26_3.data.repository.FavoritesRepository
import com.example.andorid26_3.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailsViewModel(
    private val productId: Int,
    private val repository: ProductRepository = ProductRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailsUiState(isLoading = true))
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    init {
        loadProduct()
    }

    fun retry() {
        loadProduct()
    }

    private fun loadProduct() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val product = repository.getProductById(productId)
                _uiState.update { it.copy(product = product, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Не удалось загрузить детали товара."
                    )
                }
            }
        }
    }

    companion object {
        fun factory(productId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer { DetailsViewModel(productId = productId) }
        }
    }

    // ui/details/DetailsViewModel.kt — добавь метод
    fun toggleLike() {
        _uiState.value.product?.let { FavoritesRepository.toggle(it) }
    }
}