package com.example.andorid26_3.data.repository

import com.example.andorid26_3.data.model.Product
import com.example.andorid26_3.data.model.Review
import com.example.andorid26_3.data.network.ProductApi
import com.example.andorid26_3.data.network.ProductsResponse
import com.example.andorid26_3.data.network.RetrofitClient
import kotlinx.coroutines.delay

class ProductRepository(
    private val api: ProductApi = RetrofitClient.api
) {
    // data/repository/ProductRepository.kt
    suspend fun getProducts(query: String = "", limit: Int = 30, skip: Int = 0): ProductsResponse {
        return if (query.isBlank()) {
            api.getProducts(limit = limit, skip = skip)
        } else {
            api.searchProducts(query = query, limit = limit, skip = skip)
        }
    }

    suspend fun getProductById(id: Int): Product {
        return api.getProductById(id)
    }
}