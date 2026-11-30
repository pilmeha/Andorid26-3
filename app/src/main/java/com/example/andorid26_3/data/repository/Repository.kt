package com.example.andorid26_3.data.repository

import com.example.andorid26_3.data.model.Product
import com.example.andorid26_3.data.model.Review
import kotlinx.coroutines.delay

class ProductRepository {

    // Моковые данные
    private val mockProducts = List(30) { index ->
        val id = index + 1
        Product(
            id = id,
            title = "Product #$id",
            description = "Это подробное описание продукта номер $id. Оно достаточно длинное, чтобы проверить скроллинг на экране деталей.",
            price = (10..200).random().toDouble(),
            rating = (30..50).random() / 10.0,
            brand = if (id % 2 == 0) "Brand ${'A' + (id % 5)}" else null,
            thumbnail = "https://dummyjson.com/image/$id", // Заглушка
            images = List(3) { "https://dummyjson.com/image/${id}_${it}" },
            warrantyInformation = if (id % 3 == 0) "1 year warranty" else null,
            shippingInformation = "Ships in 1-2 days",
            availabilityStatus = if (id % 4 == 0) "Low Stock" else "In Stock",
            reviews = List(2) { reviewIndex ->
                Review(
                    rating = (3..5).random(),
                    comment = "Отзыв #${reviewIndex + 1} на товар $id. Всё супер!",
                    reviewerName = "User ${id * 10 + reviewIndex}"
                )
            }
        )
    }

    suspend fun getProducts(query: String = ""): List<Product> {
        delay(500) // Имитация загрузки
        return if (query.isBlank()) mockProducts
        else mockProducts.filter { it.title.contains(query, ignoreCase = true) }
    }

    suspend fun getProductById(id: Int): Product? {
        delay(300)
        return mockProducts.find { it.id == id }
    }
}