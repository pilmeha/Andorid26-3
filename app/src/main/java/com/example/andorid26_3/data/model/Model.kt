package com.example.andorid26_3.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val price: Double,
    val rating: Double,
    val brand: String? = null,
    val thumbnail: String,
    val images: List<String> = emptyList(),
    val warrantyInformation: String? = null,
    val shippingInformation: String? = null,
    val availabilityStatus: String? = null,
    val reviews: List<Review> = emptyList()
)

@Serializable
data class Review(
    val rating: Int,
    val comment: String,
    val reviewerName: String
)