package qmul.marketplace.domain.model

/**
 * Domain model representing a purchase transaction record for a specific product by a customer.
 */
data class ProductSaleItem(
    val orderId: String,
    val buyerUsername: String,
    val date: String,
    val quantity: Int,
    val priceAtPurchase: Double,
    val subtotal: Double,
    val shippingAddress: String,
    val status: String
)
