// data/repository/FavoritesRepository.kt
package com.example.andorid26_3.data.repository

import com.example.andorid26_3.data.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object FavoritesRepository {
    private val _favorites = MutableStateFlow<Map<Int, Product>>(emptyMap())
    val favorites: StateFlow<Map<Int, Product>> = _favorites.asStateFlow()

    fun toggle(product: Product) {
        _favorites.update { map ->
            if (product.id in map) map - product.id else map + (product.id to product)
        }
    }
}