package com.example.andorid26_3.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object ProductsGraph

@Serializable
object ProductsRoute

@Serializable
data class ProductDetailsRoute(val productId: Int)

@Serializable
object FavoritesGraph

@Serializable
object FavoritesRoute