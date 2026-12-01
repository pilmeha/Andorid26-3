package com.example.andorid26_3.ui.products

import com.example.andorid26_3.data.model.Product

data class ProductsUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false, // Для индикатора подгрузки
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val likedProductIds: Set<Int> = emptySet(), // Храним ID лайкнутых товаров
    val endReached: Boolean = false, // Достигнут ли конец списка
    val totalProducts: Int = 0
)