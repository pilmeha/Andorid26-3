// ui/favorites/FavoritesScreen.kt
package com.example.andorid26_3.ui.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.andorid26_3.data.repository.FavoritesRepository
import com.example.andorid26_3.ui.components.ProductItem

@Composable
fun FavoritesScreen(
    onProductClick: (Int) -> Unit = {}
) {
    val viewModel: FavoritesViewModel = viewModel()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    if (favorites.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Нет избранных товаров", style = MaterialTheme.typography.bodyLarge)
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(favorites, key = { it.id }) { product ->
                ProductItem(
                    product = product,
                    isLiked = true,
                    onLikeClick = { FavoritesRepository.toggle(product) },
                    onClick = { onProductClick(product.id) }
                )
            }
        }
    }
}