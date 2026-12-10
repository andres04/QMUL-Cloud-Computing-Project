package qmul.marketplace.domain.model

/**
 * Domain model representing comprehensive details of a completed customer order.
 */
data class OrderDetail(
    val orderId: String,
    val date: String,
    val status: String = "Completed",
    val items: List<OrderItem> = emptyList(),
    val subtotal: Double = 0.0,
    val deliveryFee: Double = 0.0,
    val estimatedTax: Double = 0.0,
    val total: Double = 0.0,
    val shippingAddress: ShippingAddress = ShippingAddress(),
    val paymentMethod: String = "Credit Card (•••• 1121)",
    val buyerUsername: String = "Customer"
)
