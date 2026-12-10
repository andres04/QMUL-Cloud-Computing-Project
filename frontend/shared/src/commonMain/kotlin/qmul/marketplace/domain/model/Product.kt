package qmul.marketplace.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: String,
    val title: String,
    val price: Double,
    val rating: Double,
    val imageUrl: String,
    val category: String,
    val merchantName: String = "Cartera Merchant",
    val stock: Int = 10
)
