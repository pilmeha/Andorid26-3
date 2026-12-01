package com.example.andorid26_3.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.andorid26_3.data.model.Product
import coil3.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    viewModel: DetailsViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.product?.title ?: "Загрузка...") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(
                    Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
            }
            uiState.errorMessage != null -> {
                Column(
                    Modifier.fillMaxSize().padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(uiState.errorMessage!!, modifier = Modifier.padding(16.dp))
                    Button(onClick = viewModel::retry) { Text("Повторить") }
                }
            }
            uiState.product != null -> {
                ProductDetailsContent(
                    product = uiState.product!!,
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
private fun ProductDetailsContent(product: Product, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        // --- Галерея изображений ---
        if (product.images.isNotEmpty()) {
            val pagerState = rememberPagerState(pageCount = { product.images.size })
            Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    AsyncImage(
                        model = product.images[page],
                        contentDescription = "Изображение ${page + 1}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            // Индикатор страниц
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(product.images.size) { index ->
                    Box(
                        Modifier
                            .padding(horizontal = 4.dp)
                            .clip(CircleShape)
                            .background(
                                if (pagerState.currentPage == index) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                            )
                            .size(8.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))


        // ui/details/DetailsScreen.kt
        // Замени ConstraintLayout на этот Row:
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$${product.price}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.weight(1f)) // Распирает элементы по краям
            Text(
                text = "★ ${product.rating}",
                style = MaterialTheme.typography.titleMedium
            )
        }
//        ConstraintLayout(modifier = Modifier.fillMaxWidth()) {
//            val (titleRef, brandRef, priceRef, ratingRef, stockRef, dividerRef) = createRefs()
//
//            Text(
//                text = product.title,
//                style = MaterialTheme.typography.headlineSmall,
//                modifier = Modifier.constrainAs(titleRef) {
//                    top.linkTo(parent.top)
//                    start.linkTo(parent.start)
//                    end.linkTo(parent.end)
//                    width = Dimension.fillToConstraints
//                }
//            )
//
//            if (!product.brand.isNullOrBlank()) {
//                Text(
//                    text = product.brand,
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = MaterialTheme.colorScheme.onSurfaceVariant,
//                    modifier = Modifier.constrainAs(brandRef) {
//                        top.linkTo(titleRef.bottom, margin = 4.dp)
//                        start.linkTo(parent.start)
//                    }
//                )
//            }
//
//            Text(
//                text = "$${product.price}",
//                style = MaterialTheme.typography.titleLarge,
//                color = MaterialTheme.colorScheme.primary,
//                modifier = Modifier.constrainAs(priceRef) {
//                    top.linkTo(brandRef.bottom, margin = 8.dp)
//                    start.linkTo(parent.start)
//                }
//            )
//
//            Text(
//                text = "★ ${product.rating}",
//                style = MaterialTheme.typography.titleMedium,
//                modifier = Modifier.constrainAs(ratingRef) {
//                    baseline.linkTo(priceRef.baseline)
//                    start.linkTo(priceRef.end, margin = 16.dp)
//                }
//            )
//
//            if (!product.availabilityStatus.isNullOrBlank()) {
//                Text(
//                    text = product.availabilityStatus,
//                    style = MaterialTheme.typography.labelMedium,
//                    modifier = Modifier.constrainAs(stockRef) {
//                        baseline.linkTo(priceRef.baseline)
//                        end.linkTo(parent.end)
//                    }
//                )
//            }
//
//            HorizontalDivider(
//                modifier = Modifier.constrainAs(dividerRef) {
//                    top.linkTo(priceRef.bottom, margin = 12.dp)
//                    start.linkTo(parent.start)
//                    end.linkTo(parent.end)
//                }
//            )
//        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = product.description,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.height(16.dp))
        Text("Характеристики", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        product.category?.let { InfoRow("Категория", it) }
        product.warrantyInformation?.let { InfoRow("Гарантия", it) }
        product.shippingInformation?.let { InfoRow("Доставка", it) }
        product.returnPolicy?.let { InfoRow("Возврат", it) }
        InfoRow("На складе", "${product.stock} шт.")

        if (product.images.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text("Галерея", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(product.images) { imageUrl ->
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        if (product.reviews.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text("Отзывы (${product.reviews.size})", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            product.reviews.forEach { review ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            text = "${review.reviewerName} — ${review.rating}★",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(review.comment, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}