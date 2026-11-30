package qmul.marketplace.domain.model

/**
 * Domain model representing a successfully processed order transaction result.
 */
data class OrderResult(
    val orderId: String,
    val totalAmount: Double,
    val date: String,
    val itemCount: Int
)
