package com.example.andorid26_3.data.repository

import com.example.andorid26_3.data.model.Product
import com.example.andorid26_3.data.model.Review
import com.example.andorid26_3.data.network.ProductApi
import com.example.andorid26_3.data.network.RetrofitClient
import kotlinx.coroutines.delay

class ProductRepository(
    private val api: ProductApi = RetrofitClient.api
) {
    suspend fun getProducts(query: String = ""): List<Product> {
        return if (query.isBlank()) api.getProducts().products
        else api.searchProducts(query).products
    }

    suspend fun getProductById(id: Int): Product {
        return api.getProductById(id)
    }
}