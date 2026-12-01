package com.example.andorid26_3.ui.details

import com.example.andorid26_3.data.model.Product

data class DetailsUiState(
    val product: Product? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)