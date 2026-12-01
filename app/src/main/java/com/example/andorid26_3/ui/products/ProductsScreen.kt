// ui/products/ProductsScreen.kt
package com.example.andorid26_3.ui.products

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.andorid26_3.data.repository.FavoritesRepository
import com.example.andorid26_3.ui.components.ProductItem

@Composable
fun ProductsScreen(
    viewModel: ProductsViewModel,
    scrollToTopEvent: Int,
    onProductClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favorites by FavoritesRepository.favorites.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    // Скролл вверх при событии (клик на вкладку "Товары" когда уже на ней)
    LaunchedEffect(scrollToTopEvent) {
        if (scrollToTopEvent > 0) {
            listState.animateScrollToItem(0)
        }
    }

    // Скролл вверх при смене страницы
    LaunchedEffect(uiState.currentPage) {
        listState.animateScrollToItem(0)
    }

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = viewModel::onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text("Поиск товаров...") },
            singleLine = true
        )

        when {
            uiState.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            uiState.errorMessage != null -> {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(uiState.errorMessage!!, modifier = Modifier.padding(16.dp))
                    Button(onClick = viewModel::retry) { Text("Повторить") }
                }
            }
            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.products, key = { it.id }) { product ->
                        ProductItem(
                            product = product,
                            isLiked = product.id in favorites,
                            onLikeClick = { viewModel.toggleLike(product) },
                            onClick = { onProductClick(product.id) }
                        )
                    }
                }

                PaginationBar(
                    currentPage = uiState.currentPage,
                    totalPages = uiState.totalPages,
                    onPageSelected = viewModel::loadPage
                )
            }
        }
    }
}

@Composable
private fun PaginationBar(
    currentPage: Int,
    totalPages: Int,
    onPageSelected: (Int) -> Unit
) {
    if (totalPages <= 1) return

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(totalPages) { index ->
            val page = index + 1
            val isCurrent = page == currentPage
            TextButton(
                onClick = { if (!isCurrent) onPageSelected(page) },
                enabled = !isCurrent
            ) {
                Text(
                    text = page.toString(),
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    color = if (isCurrent) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}