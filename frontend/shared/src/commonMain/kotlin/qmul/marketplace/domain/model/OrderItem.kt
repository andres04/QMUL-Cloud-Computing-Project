package qmul.marketplace.domain.model

/**
 * Domain model representing an item within a purchased order.
 */
data class OrderItem(
    val productId: String,
    val title: String,
    val quantity: Int,
    val price: Double,
    val imageUrl: String
)
