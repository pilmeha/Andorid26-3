// data/model/Product.kt
package com.example.andorid26_3.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val category: String?,
    val price: Double,
    val discountPercentage: Double = 0.0,
    val rating: Double,
    val stock: Int = 0,
    val tags: List<String> = emptyList(),
    val brand: String? = null,
    val sku: String? = null,
    val weight: Int? = null,
    val warrantyInformation: String? = null,
    val shippingInformation: String? = null,
    val availabilityStatus: String? = null,
    val returnPolicy: String? = null,
    val minimumOrderQuantity: Int? = null,
    val thumbnail: String,
    val images: List<String> = emptyList(),
    val reviews: List<Review> = emptyList()
)

@Serializable
data class Review(
    val rating: Int,
    val comment: String,
    val date: String? = null,
    val reviewerName: String,
    val reviewerEmail: String? = null
)