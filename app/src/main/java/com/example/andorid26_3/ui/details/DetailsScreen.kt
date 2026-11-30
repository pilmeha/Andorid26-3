package com.example.andorid26_3.ui.details

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    viewModel: DetailsViewModel,
    productId: Int // нужен только для отображения, если данные ещё грузятся
) {
    val product by viewModel.product.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(product?.title ?: "Загрузка...") })
        }
    ) { padding ->
        product?.let { prod ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Пример ConstraintLayout для верхней части
                ConstraintLayout(modifier = Modifier.fillMaxWidth()) {
                    val (titleRef, priceRef, ratingRef, dividerRef) = createRefs()

                    Text(
                        text = prod.title,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.constrainAs(titleRef) {
                            top.linkTo(parent.top)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            width = Dimension.fillToConstraints
                        }
                    )

                    Text(
                        text = "$${prod.price}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.constrainAs(priceRef) {
                            top.linkTo(titleRef.bottom, margin = 8.dp)
                            start.linkTo(parent.start)
                        }
                    )

                    Text(
                        text = "★ ${prod.rating}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.constrainAs(ratingRef) {
                            baseline.linkTo(priceRef.baseline)
                            start.linkTo(priceRef.end, margin = 16.dp)
                        }
                    )

                    HorizontalDivider(
                        modifier = Modifier.constrainAs(dividerRef) {
                            top.linkTo(priceRef.bottom, margin = 12.dp)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                        }
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = prod.description,
                    style = MaterialTheme.typography.bodyLarge
                )

                if (prod.warrantyInformation != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Гарантия: ${prod.warrantyInformation}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (prod.shippingInformation != null) {
                    Text(
                        text = "Доставка: ${prod.shippingInformation}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                if (prod.reviews.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text("Отзывы", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    prod.reviews.forEach { review ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(Modifier.padding(8.dp)) {
                                Text(
                                    text = "${review.reviewerName} — ${review.rating}★",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(review.comment, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        } ?: Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}